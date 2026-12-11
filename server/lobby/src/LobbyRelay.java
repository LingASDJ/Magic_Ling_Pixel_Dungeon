import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Date;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Properties;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.logging.ConsoleHandler;
import java.util.logging.Formatter;
import java.util.logging.Handler;
import java.util.logging.Level;
import java.util.logging.LogRecord;
import java.util.logging.Logger;

/**
 * 魔棱地牢联机版 —— 大厅 / 转发服务器（A 模式）。
 *
 * <p>只做房间配对与双向字节转发，不解析游戏帧、不保存玩家存档、不记录聊天内容。
 * 房主仍然是游戏世界的权威端，现有联机协议（STATE/POS/CHAT 等）完全不变。</p>
 *
 * <p>生活周期：{@link #start()} 绑定并启动监听；{@link #stop()} 关闭所有房间与监听。
 * 部署时作为独立进程运行（Windows 计划任务 / systemd 均可）。</p>
 */
public final class LobbyRelay {

    /** 配置缺失时的默认大厅端口。 */
    private static final int DEFAULT_LOBBY_PORT = 28771;
    /** 配置缺失时的默认数据端口。 */
    private static final int DEFAULT_DATA_PORT = 28772;
    /** 文本握手单行最大长度。 */
    private static final int MAX_LINE = 512;
    /** 默认最大房间数。 */
    private static final int DEFAULT_MAX_ROOMS = 200;
    /** 默认每个房间的总人数（含房主）。 */
    private static final int DEFAULT_MAX_PLAYERS = 4;
    /** 默认房间最长存活时间（分钟）。 */
    private static final int DEFAULT_ROOM_IDLE_MINUTES = 720;
    /** 默认文本握手超时（秒）。 */
    private static final int DEFAULT_HANDSHAKE_TIMEOUT_SECONDS = 10;
    /** 默认控制心跳间隔（秒，服务器仅记录，客户端负责发送）。 */
    private static final int DEFAULT_CONTROL_HEARTBEAT_SECONDS = 15;
    /** 默认控制连接空闲超时（秒）。 */
    private static final int DEFAULT_CONTROL_TIMEOUT_SECONDS = 45;
    /** 默认房主控制连接断开后的宽限时间（秒），期间可用 RESUME 恢复房间。 */
    private static final int DEFAULT_HOST_GRACE_SECONDS = 90;
    /** 默认数据连接空闲超时（分钟）。 */
    private static final int DEFAULT_DATA_IDLE_MINUTES = 10;
    /** 默认访客等待房主建立数据连接的超时（秒）。 */
    private static final int DEFAULT_GUEST_WAIT_SECONDS = 30;
    /** 默认每 IP 每分钟 CREATE/JOIN 次数上限。 */
    private static final int DEFAULT_RATE_LIMIT_PER_MINUTE = 10;
    /** 默认每 IP 每分钟 LIST 次数上限（客户端约每 2 秒轮询一次）。 */
    private static final int DEFAULT_LIST_RATE_LIMIT_PER_MINUTE = 120;

    private final Map<String, Room> rooms = new ConcurrentHashMap<>();
    private final SecureRandom random = new SecureRandom();
    private final ExecutorService pool = Executors.newCachedThreadPool(runnable -> {
        Thread thread = new Thread(runnable, "mlpd-worker");
        thread.setDaemon(true);
        return thread;
    });
    private final Object stopLock = new Object();
    private final RateLimiter rateLimiter = new RateLimiter();
    private final RateLimiter listLimiter = new RateLimiter();
    private final Properties config = new Properties();

    private int lobbyPort = DEFAULT_LOBBY_PORT;
    private int dataPort = DEFAULT_DATA_PORT;
    private int maxRooms = DEFAULT_MAX_ROOMS;
    private int maxPlayers = DEFAULT_MAX_PLAYERS;
    private int roomIdleMinutes = DEFAULT_ROOM_IDLE_MINUTES;
    private int handshakeTimeoutSeconds = DEFAULT_HANDSHAKE_TIMEOUT_SECONDS;
    private int controlHeartbeatSeconds = DEFAULT_CONTROL_HEARTBEAT_SECONDS;
    private int controlTimeoutSeconds = DEFAULT_CONTROL_TIMEOUT_SECONDS;
    private int hostGraceSeconds = DEFAULT_HOST_GRACE_SECONDS;
    private int dataIdleMinutes = DEFAULT_DATA_IDLE_MINUTES;
    private int guestWaitSeconds = DEFAULT_GUEST_WAIT_SECONDS;
    private int rateLimitPerMinute = DEFAULT_RATE_LIMIT_PER_MINUTE;
    private int listRateLimitPerMinute = DEFAULT_LIST_RATE_LIMIT_PER_MINUTE;

    private ServerSocket lobbyServer;
    private ServerSocket dataServer;
    private volatile boolean running = false;
    private Logger log = Logger.getLogger("LobbyRelay");

    /**
     * 程序入口。
     *
     * @param args 支持 {@code --config <path>}。
     */
    public static void main(String[] args) {
        LobbyRelay relay = new LobbyRelay();
        try {
            relay.loadConfig(args);
            relay.start();
        } catch (Throwable t) {
            System.err.println("LobbyRelay failed to start: " + t);
            t.printStackTrace();
            System.exit(1);
            return;
        }
        Runtime.getRuntime().addShutdownHook(new Thread(relay::stop, "mlpd-shutdown"));
        relay.await();
    }

    /**
     * 读取配置并初始化日志。未提供配置文件时使用内置默认值。
     *
     * @param args 命令行参数（{@code --config path}）。
     * @throws IOException 配置文件读取失败。
     */
    public void loadConfig(String[] args) throws IOException {
        String path = "config.properties";
        if (args != null) {
            for (int i = 0; i < args.length; i++) {
                if ("--config".equals(args[i]) && i + 1 < args.length) {
                    path = args[i + 1];
                }
            }
        }
        File file = new File(path);
        if (file.isFile()) {
            try (InputStream in = new FileInputStream(file)) {
                config.load(new InputStreamReader(in, StandardCharsets.UTF_8));
            }
        }
        lobbyPort = intProp("lobby_port", DEFAULT_LOBBY_PORT);
        dataPort = intProp("data_port", DEFAULT_DATA_PORT);
        maxRooms = intProp("max_rooms", DEFAULT_MAX_ROOMS);
        maxPlayers = intProp("max_players_per_room", DEFAULT_MAX_PLAYERS);
        roomIdleMinutes = intProp("room_idle_minutes", DEFAULT_ROOM_IDLE_MINUTES);
        handshakeTimeoutSeconds = intProp("handshake_timeout_seconds", DEFAULT_HANDSHAKE_TIMEOUT_SECONDS);
        controlHeartbeatSeconds = intProp("control_heartbeat_seconds", DEFAULT_CONTROL_HEARTBEAT_SECONDS);
        controlTimeoutSeconds = intProp("control_timeout_seconds", DEFAULT_CONTROL_TIMEOUT_SECONDS);
        hostGraceSeconds = intProp("host_grace_seconds", DEFAULT_HOST_GRACE_SECONDS);
        if (hostGraceSeconds < 0) hostGraceSeconds = 0;
        dataIdleMinutes = intProp("data_idle_minutes", DEFAULT_DATA_IDLE_MINUTES);
        guestWaitSeconds = intProp("guest_wait_seconds", DEFAULT_GUEST_WAIT_SECONDS);
        rateLimitPerMinute = intProp("rate_limit_per_minute", DEFAULT_RATE_LIMIT_PER_MINUTE);
        listRateLimitPerMinute = intProp("list_rate_limit_per_minute", DEFAULT_LIST_RATE_LIMIT_PER_MINUTE);
        if (maxPlayers < 2) maxPlayers = 2;
        if (maxRooms < 1) maxRooms = 1;
        setupLogging(config.getProperty("log_level", "INFO"));
    }

    /**
     * 绑定端口并启动三个后台线程：大厅接入、数据接入、房间清理。
     *
     * @throws IOException 端口绑定失败。
     */
    public void start() throws IOException {
        if (running) return;
        ServerSocket lobby = new ServerSocket();
        lobby.setReuseAddress(true);
        lobby.bind(new InetSocketAddress(lobbyPort), 64);
        ServerSocket data = new ServerSocket();
        try {
            data.setReuseAddress(true);
            data.bind(new InetSocketAddress(dataPort), 64);
        } catch (IOException e) {
            closeQuietly(lobby);
            throw e;
        }
        lobbyServer = lobby;
        dataServer = data;
        running = true;
        log.info("LobbyRelay started: lobby=" + lobby.getLocalPort()
                + " data=" + data.getLocalPort()
                + " maxRooms=" + maxRooms + " maxPlayers=" + maxPlayers
                + " heartbeat=" + controlHeartbeatSeconds + "s");
        Thread lobbyThread = new Thread(this::acceptLobby, "lobby-accept");
        lobbyThread.setDaemon(true);
        lobbyThread.start();
        Thread dataThread = new Thread(this::acceptData, "data-accept");
        dataThread.setDaemon(true);
        dataThread.start();
        Thread sweepThread = new Thread(this::sweepLoop, "room-sweeper");
        sweepThread.setDaemon(true);
        sweepThread.start();
    }

    /**
     * 阻塞当前线程直到 {@link #stop()} 被调用。
     */
    public void await() {
        synchronized (stopLock) {
            while (running) {
                try {
                    stopLock.wait();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return;
                }
            }
        }
    }

    /**
     * 停止服务：关闭所有房间、监听与线程池。
     */
    public void stop() {
        synchronized (stopLock) {
            if (!running && lobbyServer == null && dataServer == null) return;
            running = false;
            stopLock.notifyAll();
        }
        closeQuietly(lobbyServer);
        closeQuietly(dataServer);
        lobbyServer = null;
        dataServer = null;
        for (Room room : new ArrayList<>(rooms.values())) {
            closeRoom(room, "server stopping");
        }
        pool.shutdownNow();
        log.info("LobbyRelay stopped");
    }

    /**
     * 实际监听的大厅端口（配置为 0 时为系统分配的端口）。
     *
     * @return 端口。
     */
    public int lobbyPort() {
        return lobbyServer == null ? lobbyPort : lobbyServer.getLocalPort();
    }

    /**
     * 实际监听的数据端口（配置为 0 时为系统分配的端口）。
     *
     * @return 端口。
     */
    public int dataPort() {
        return dataServer == null ? dataPort : dataServer.getLocalPort();
    }

    // ------------------------------------------------------------------ 接入

    private void acceptLobby() {
        while (running) {
            try {
                Socket socket = lobbyServer.accept();
                socket.setTcpNoDelay(true);
                submit(() -> handleLobbyConnection(socket));
            } catch (IOException e) {
                if (running) log.warning("lobby accept: " + e.getMessage());
            }
        }
    }

    private void acceptData() {
        while (running) {
            try {
                Socket socket = dataServer.accept();
                socket.setTcpNoDelay(true);
                submit(() -> handleDataConnection(socket));
            } catch (IOException e) {
                if (running) log.warning("data accept: " + e.getMessage());
            }
        }
    }

    private void submit(Runnable task) {
        try {
            pool.execute(task);
        } catch (RejectedExecutionException e) {
            log.warning("server is stopping, rejecting connection");
        }
    }

    private void handleLobbyConnection(Socket socket) {
        try {
            socket.setSoTimeout(handshakeTimeoutSeconds * 1000);
            String line = readLine(socket.getInputStream());
            if (line == null) {
                closeQuietly(socket);
                return;
            }
            if (line.startsWith("CREATE ")) {
                handleCreate(socket, line.substring("CREATE ".length()).trim());
            } else if (line.startsWith("RESUME ")) {
                handleResume(socket, line.substring("RESUME ".length()).trim());
            } else if (line.startsWith("JOIN ")) {
                handleJoin(socket, line.substring("JOIN ".length()).trim());
            } else if ("LIST".equals(line.trim())) {
                handleList(socket);
            } else {
                sendErrorAndClose(socket, "BAD_REQUEST");
            }
        } catch (SocketTimeoutException e) {
            closeQuietly(socket);
        } catch (Throwable t) {
            closeQuietly(socket);
        }
    }

    private void handleCreate(Socket socket, String hostName) {
        String ip = remoteIp(socket);
        if (!rateLimiter.allow(ip, rateLimitPerMinute)) {
            log.warning("CREATE rate limited from " + ip);
            sendErrorAndClose(socket, "RATE_LIMIT");
            return;
        }
        Room room;
        synchronized (rooms) {
            if (rooms.size() >= maxRooms) {
                sendErrorAndClose(socket, "BUSY");
                return;
            }
            String code = allocateRoomCode();
            if (code == null) {
                sendErrorAndClose(socket, "BUSY");
                return;
            }
            room = new Room(code, sanitizeName(hostName), socket, maxPlayers, newToken());
            rooms.put(code, room);
        }
        try {
            socket.setSoTimeout(controlTimeoutSeconds * 1000);
            writeLine(socket, "ROOM " + room.code + " " + dataServer.getLocalPort()
                    + " " + room.resumeToken);
        } catch (IOException e) {
            closeRoom(room, "cannot send ROOM");
            return;
        }
        log.info("room " + room.code + " created by " + ip + " (" + room.hostName + ")");
        runHostControl(room, socket);
    }

    /** 房主控制连接主循环；CREATE 与 RESUME 共用。 */
    private void runHostControl(Room room, Socket socket) {
        try {
            while (running && !room.closed) {
                String line = readLine(socket.getInputStream());
                if (line == null) break;
                room.lastSeen = System.currentTimeMillis();
                if ("PING".equals(line)) {
                    writeLine(socket, "PONG");
                } else if (line.startsWith("MAXPLAYERS")) {
                    String value = line.length() > "MAXPLAYERS".length()
                            ? line.substring("MAXPLAYERS".length()).trim() : "";
                    int requested;
                    try {
                        requested = Integer.parseInt(value);
                    } catch (NumberFormatException e) {
                        requested = -1;
                    }
                    if (requested < 2) {
                        writeLine(socket, "ERR BAD_REQUEST");
                    } else {
                        if (requested > maxPlayers) requested = maxPlayers;
                        synchronized (room) {
                            room.maxPlayers = requested;
                        }
                        writeLine(socket, "MAXPLAYERS_OK " + requested);
                        log.info("room " + room.code + " max players -> " + requested);
                    }
                } else if (line.startsWith("PASSWORD")) {
                    String pwd = line.length() > "PASSWORD".length()
                            ? line.substring("PASSWORD".length()).trim() : "";
                    room.password = sanitizePassword(pwd);
                    writeLine(socket, "PASSWORD_OK");
                    log.info("room " + room.code + " password "
                            + (room.password.isEmpty() ? "cleared" : "set"));
                } else if (line.startsWith("ROOMNAME")) {
                    String rn = line.length() > "ROOMNAME".length()
                            ? line.substring("ROOMNAME".length()).trim() : "";
                    room.roomName = sanitizeRoomName(rn);
                    writeLine(socket, "ROOMNAME_OK");
                    log.info("room " + room.code + " name -> " + room.roomName);
                } else if (!line.isEmpty()) {
                    log.fine("room " + room.code + " control: " + line);
                }
            }
        } catch (SocketTimeoutException e) {
            log.info("room " + room.code + " control timeout");
        } catch (IOException e) {
            log.info("room " + room.code + " control closed: " + e.getMessage());
        } finally {
            hostDetached(room, socket);
        }
    }

    /**
     * 房主控制连接断开：断开当前访客但保留房间，在宽限期内允许 RESUME。
     */
    private void hostDetached(Room room, Socket socket) {
        List<Guest> guests;
        synchronized (room) {
            if (room.closed || !room.hostOnline || room.control != socket) return;
            room.hostOnline = false;
            room.hostOfflineAt = System.currentTimeMillis();
            closeQuietly(room.control);
            room.control = null;
            guests = new ArrayList<>(room.guests.values());
            room.guests.clear();
            room.tokens.clear();
        }
        for (Guest guest : guests) {
            synchronized (guest) {
                guest.failed = true;
                guest.notifyAll();
            }
            closeQuietly(guest.socket);
            closeQuietly(guest.hostData);
        }
        log.info("room " + room.code + " host detached, grace " + hostGraceSeconds + "s");
    }

    /** 房主在宽限期内用 RESUME <code> <token> 恢复原房间。 */
    private void handleResume(Socket socket, String args) {
        String[] parts = args == null ? new String[0] : args.trim().split("\\s+");
        if (parts.length < 2) {
            sendErrorAndClose(socket, "NOT_FOUND");
            return;
        }
        String code = parts[0];
        String token = parts[1];
        Room room = rooms.get(code);
        if (room == null || room.closed || room.hostOnline
                || !room.resumeToken.equals(token)) {
            sendErrorAndClose(socket, "NOT_FOUND");
            return;
        }
        synchronized (room) {
            if (room.closed || room.hostOnline) {
                sendErrorAndClose(socket, "NOT_FOUND");
                return;
            }
            room.hostOnline = true;
            room.hostOfflineAt = 0L;
            room.lastSeen = System.currentTimeMillis();
            room.control = socket;
        }
        try {
            socket.setSoTimeout(controlTimeoutSeconds * 1000);
            writeLine(socket, "ROOM " + room.code + " " + dataServer.getLocalPort()
                    + " " + room.resumeToken);
        } catch (IOException e) {
            hostDetached(room, socket);
            return;
        }
        log.info("room " + room.code + " host resumed");
        runHostControl(room, socket);
    }

    private void handleJoin(Socket socket, String args) {
        String ip = remoteIp(socket);
        if (!rateLimiter.allow(ip, rateLimitPerMinute)) {
            log.warning("JOIN rate limited from " + ip);
            sendErrorAndClose(socket, "RATE_LIMIT");
            return;
        }
        String raw = args == null ? "" : args.trim();
        int space = raw.indexOf(' ');
        String code = space < 0 ? raw : raw.substring(0, space);
        String password = space < 0 ? "" : raw.substring(space + 1).trim();
        if (!code.matches("\\d{6}")) {
            sendErrorAndClose(socket, "NOT_FOUND");
            return;
        }
        Room room = rooms.get(code);
        if (room == null || room.closed) {
            sendErrorAndClose(socket, "NOT_FOUND");
            return;
        }
        if (!room.hostOnline) {
            sendErrorAndClose(socket, "ROOM_CLOSED");
            return;
        }
        if (!room.password.isEmpty() && !room.password.equals(password)) {
            sendErrorAndClose(socket, "PASSWORD");
            return;
        }
        Guest guest;
        synchronized (room) {
            if (room.closed) {
                sendErrorAndClose(socket, "NOT_FOUND");
                return;
            }
            int id = room.nextGuestId();
            if (id < 0) {
                sendErrorAndClose(socket, "FULL");
                return;
            }
            guest = new Guest(id, newToken(), socket);
            room.guests.put(id, guest);
            room.tokens.put(guest.token, guest);
        }
        try {
            writeLine(socket, "WAIT");
            room.sendControl("GUEST " + guest.id + " " + guest.token);
            log.info("guest " + guest.id + " (" + ip + ") waiting in room " + room.code);
        } catch (IOException e) {
            removeGuest(room, guest);
            closeQuietly(socket);
            return;
        }
        long deadline = System.currentTimeMillis() + guestWaitSeconds * 1000L;
        synchronized (guest) {
            while (!guest.paired && !guest.failed) {
                long left = deadline - System.currentTimeMillis();
                if (left <= 0) break;
                try {
                    guest.wait(left);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
            if (!guest.paired) {
                guest.failed = true;
                removeGuest(room, guest);
                try {
                    writeLine(socket, "ERR TIMEOUT");
                } catch (IOException ignored) {
                    // 访客已经断开，无需处理。
                }
                closeQuietly(socket);
                log.info("guest " + guest.id + " timed out in room " + room.code);
            }
        }
    }

    /**
     * 一次性房间列表查询：{@code LIST} → {@code ROOMS n} + 每行
     * {@code ROOM <code> <players> <max> <locked> n=<base64房间名> <hostName>}
     * + {@code END}。
     *
     * <p>房间名用 URL-safe Base64（无空格），旧客户端会把它当成房主名的一部分；
     * hostName 放在行末，允许包含空格。新客户端通过 {@code n=} 前缀识别房间名。
     * 写完即关闭连接。</p>
     *
     * @param socket 已建立的大厅连接。
     */
    private void handleList(Socket socket) {
        String ip = remoteIp(socket);
        if (!listLimiter.allow(ip, listRateLimitPerMinute)) {
            log.warning("LIST rate limited from " + ip);
            sendErrorAndClose(socket, "RATE_LIMIT");
            return;
        }
        List<String> rows = new ArrayList<>();
        for (Room room : new ArrayList<>(rooms.values())) {
            if (room.closed || !room.hostOnline) continue;
            int players;
            synchronized (room) {
                players = 1 + room.guests.size();
            }
            rows.add("ROOM " + room.code + " " + players + " " + room.maxPlayers
                    + " " + (room.password.isEmpty() ? "0" : "1")
                    + " n=" + encodeRoomName(room.roomName)
                    + " " + room.hostName);
        }
        try {
            writeLine(socket, "ROOMS " + rows.size());
            for (String row : rows) {
                writeLine(socket, row);
            }
            writeLine(socket, "END");
        } catch (IOException e) {
            // 客户端可能已经断开。
        } finally {
            closeQuietly(socket);
        }
    }

    // ------------------------------------------------------------------ 数据连接

    private void handleDataConnection(Socket socket) {
        try {
            socket.setSoTimeout(handshakeTimeoutSeconds * 1000);
            String line = readLine(socket.getInputStream());
            if (line == null) {
                closeQuietly(socket);
                return;
            }
            String[] parts = line.trim().split("\\s+");
            if (parts.length != 4 || !"DATA".equals(parts[0])) {
                writeLine(socket, "ERR BAD_REQUEST");
                closeQuietly(socket);
                return;
            }
            String code = parts[1];
            int id;
            try {
                id = Integer.parseInt(parts[2]);
            } catch (NumberFormatException e) {
                writeLine(socket, "ERR BAD_REQUEST");
                closeQuietly(socket);
                return;
            }
            String token = parts[3];
            Room room = rooms.get(code);
            if (room == null || room.closed) {
                writeLine(socket, "ERR NOT_FOUND");
                closeQuietly(socket);
                return;
            }
            Guest guest;
            synchronized (room) {
                guest = room.tokens.get(token);
                if (guest == null || guest.id != id) {
                    writeLine(socket, "ERR BAD_TOKEN");
                    closeQuietly(socket);
                    return;
                }
            }
            synchronized (guest) {
                if (guest.paired || guest.failed) {
                    writeLine(socket, "ERR ALREADY_PAIRED");
                    closeQuietly(socket);
                    return;
                }
                guest.hostData = socket;
                guest.paired = true;
                guest.notifyAll();
            }
            try {
                writeLine(socket, "OK");
                writeLine(guest.socket, "PAIRED");
            } catch (IOException e) {
                synchronized (guest) {
                    guest.paired = false;
                    guest.failed = true;
                    guest.notifyAll();
                }
                closeQuietly(socket);
                closeQuietly(guest.socket);
                removeGuest(room, guest);
                return;
            }
            synchronized (room) {
                room.tokens.remove(guest.token);
            }
            log.info("room " + room.code + " paired guest " + guest.id + " (" + remoteIp(guest.socket) + ")");
            startRelay(room, guest);
        } catch (SocketTimeoutException e) {
            closeQuietly(socket);
        } catch (Throwable t) {
            closeQuietly(socket);
        }
    }

    private void startRelay(Room room, Guest guest) {
        try {
            guest.hostData.setSoTimeout(dataIdleMinutes * 60 * 1000);
            guest.socket.setSoTimeout(dataIdleMinutes * 60 * 1000);
        } catch (IOException e) {
            finishGuest(room, guest);
            return;
        }
        Thread up = new Thread(() -> relay(room, guest, guest.socket, guest.hostData), "relay-guest-host");
        Thread down = new Thread(() -> relay(room, guest, guest.hostData, guest.socket), "relay-host-guest");
        up.setDaemon(true);
        down.setDaemon(true);
        up.start();
        down.start();
    }

    private void relay(Room room, Guest guest, Socket from, Socket to) {
        byte[] buffer = new byte[8192];
        try {
            InputStream in = from.getInputStream();
            OutputStream out = to.getOutputStream();
            int n;
            while ((n = in.read(buffer)) >= 0) {
                if (n > 0) {
                    out.write(buffer, 0, n);
                    out.flush();
                }
            }
        } catch (IOException ignored) {
            // 任一侧断开/超时：下面统一关闭双方。
        } finally {
            finishGuest(room, guest);
        }
    }

    private void finishGuest(Room room, Guest guest) {
        if (!guest.done.compareAndSet(false, true)) return;
        closeQuietly(guest.socket);
        closeQuietly(guest.hostData);
        synchronized (guest) {
            guest.failed = true;
            guest.notifyAll();
        }
        removeGuest(room, guest);
        log.info("room " + room.code + " guest " + guest.id + " relay closed");
    }

    private void removeGuest(Room room, Guest guest) {
        synchronized (room) {
            if (room.guests.get(guest.id) == guest) {
                room.guests.remove(guest.id);
            }
            room.tokens.remove(guest.token);
        }
    }

    // ------------------------------------------------------------------ 房间生命周期

    private void closeRoom(Room room, String reason) {
        if (room.closed) return;
        room.closed = true;
        rooms.remove(room.code, room);
        closeQuietly(room.control);
        List<Guest> guests;
        synchronized (room) {
            guests = new ArrayList<>(room.guests.values());
            room.guests.clear();
            room.tokens.clear();
        }
        for (Guest guest : guests) {
            synchronized (guest) {
                guest.failed = true;
                guest.notifyAll();
            }
            closeQuietly(guest.socket);
            closeQuietly(guest.hostData);
        }
        log.info("room " + room.code + " closed: " + reason);
    }

    private void sweepLoop() {
        long controlTimeoutMs = controlTimeoutSeconds * 1000L;
        long hostGraceMs = hostGraceSeconds * 1000L;
        long roomIdleMs = roomIdleMinutes * 60 * 1000L;
        while (running) {
            try {
                Thread.sleep(15_000L);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
            long now = System.currentTimeMillis();
            for (Room room : new ArrayList<>(rooms.values())) {
                if (!room.hostOnline) {
                    if (now - room.hostOfflineAt > hostGraceMs) {
                        closeRoom(room, "host grace expired");
                    }
                    continue;
                }
                if (now - room.lastSeen > controlTimeoutMs) {
                    hostDetached(room, room.control);
                } else if (now - room.createdAt > roomIdleMs) {
                    closeRoom(room, "room idle timeout");
                }
            }
            rateLimiter.cleanup(now);
            listLimiter.cleanup(now);
        }
    }

    private String allocateRoomCode() {
        for (int i = 0; i < 100; i++) {
            String code = String.format(Locale.ROOT, "%06d", random.nextInt(1_000_000));
            if (!rooms.containsKey(code)) return code;
        }
        return null;
    }

    private String newToken() {
        byte[] bytes = new byte[16];
        random.nextBytes(bytes);
        StringBuilder sb = new StringBuilder(32);
        for (byte b : bytes) {
            sb.append(String.format(Locale.ROOT, "%02x", b & 0xff));
        }
        return sb.toString();
    }

    private static String sanitizeName(String name) {
        if (name == null) return "host";
        String clean = name.replaceAll("[\\r\\n]", "").trim();
        if (clean.isEmpty()) return "host";
        return clean.length() > 32 ? clean.substring(0, 32) : clean;
    }

    private static String sanitizePassword(String password) {
        if (password == null) return "";
        String clean = password.replaceAll("[\\r\\n]", " ").trim();
        return clean.length() > 32 ? clean.substring(0, 32) : clean;
    }

    /** 房间名：去换行、去首尾空白、最长 32 字符；空串表示未设置。 */
    private static String sanitizeRoomName(String name) {
        if (name == null) return "";
        String clean = name.replaceAll("[\\r\\n]", " ").trim();
        return clean.length() > 32 ? clean.substring(0, 32) : clean;
    }

    /** 房间名 → LIST 行里无空格的 URL-safe Base64（空名编码为空串）。 */
    private static String encodeRoomName(String name) {
        String clean = name == null ? "" : name;
        return Base64.getUrlEncoder().withoutPadding()
                .encodeToString(clean.getBytes(StandardCharsets.UTF_8));
    }

    private static String remoteIp(Socket socket) {
        if (socket == null) return "?";
        InetAddress address = socket.getInetAddress();
        return address == null ? "?" : address.getHostAddress();
    }

    // ------------------------------------------------------------------ IO 工具

    private static String readLine(InputStream in) throws IOException {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream(64);
        while (true) {
            int b = in.read();
            if (b < 0) {
                if (buffer.size() == 0) return null;
                return buffer.toString(StandardCharsets.UTF_8);
            }
            if (b == '\n') {
                String line = buffer.toString(StandardCharsets.UTF_8);
                if (line.endsWith("\r")) line = line.substring(0, line.length() - 1);
                return line;
            }
            if (buffer.size() >= MAX_LINE) throw new IOException("line too long");
            buffer.write(b);
        }
    }

    private static void writeLine(Socket socket, String line) throws IOException {
        byte[] bytes = (line + "\n").getBytes(StandardCharsets.UTF_8);
        synchronized (socket) {
            OutputStream out = socket.getOutputStream();
            out.write(bytes);
            out.flush();
        }
    }

    private static void sendErrorAndClose(Socket socket, String code) {
        try {
            writeLine(socket, "ERR " + code);
        } catch (IOException ignored) {
            // 对端可能已经断开。
        }
        closeQuietly(socket);
    }

    private static void closeQuietly(Socket socket) {
        if (socket != null) {
            try {
                socket.close();
            } catch (IOException ignored) {
                // 忽略关闭错误。
            }
        }
    }

    private static void closeQuietly(ServerSocket socket) {
        if (socket != null) {
            try {
                socket.close();
            } catch (IOException ignored) {
                // 忽略关闭错误。
            }
        }
    }

    private int intProp(String key, int fallback) {
        try {
            String value = config.getProperty(key);
            return value == null ? fallback : Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    private void setupLogging(String levelName) {
        Level level;
        try {
            level = Level.parse(levelName.trim().toUpperCase());
        } catch (Throwable t) {
            level = Level.INFO;
        }
        if ("DEBUG".equalsIgnoreCase(levelName)) level = Level.FINE;
        log.setUseParentHandlers(false);
        for (Handler handler : log.getHandlers()) {
            log.removeHandler(handler);
        }
        ConsoleHandler handler = new ConsoleHandler();
        handler.setLevel(Level.ALL);
        handler.setFormatter(new Formatter() {
            @Override
            public String format(LogRecord record) {
                return String.format("[%1$tF %1$tT] [%2$s] %3$s%n",
                        new Date(record.getMillis()),
                        record.getLevel().getName(),
                        formatMessage(record));
            }
        });
        log.addHandler(handler);
        log.setLevel(level);
    }

    // ------------------------------------------------------------------ 数据结构

    private static final class Room {
        final String code;
        final String hostName;
        volatile Socket control;
        /** 房间人数上限；房主可通过 MAXPLAYERS 控制命令调整。 */
        volatile int maxPlayers;
        final long createdAt = System.currentTimeMillis();
        volatile long lastSeen = createdAt;
        volatile boolean closed = false;
        /** 房主控制连接是否在线；断线后保留房间 hostGraceSeconds 秒。 */
        volatile boolean hostOnline = true;
        /** 房主控制连接断开的时间（毫秒，0=在线）。 */
        volatile long hostOfflineAt = 0L;
        /** RESUME 用的随机令牌。 */
        final String resumeToken;
        /** 房间密码，空串=无密码；由房主 PASSWORD 控制命令更新。 */
        volatile String password = "";
        /** 房间名（显示在房间列表）；由房主 ROOMNAME 控制命令更新。 */
        volatile String roomName = "";
        final Map<Integer, Guest> guests = new HashMap<>();
        final Map<String, Guest> tokens = new HashMap<>();

        Room(String code, String hostName, Socket control, int maxPlayers, String resumeToken) {
            this.code = code;
            this.hostName = hostName;
            this.control = control;
            this.maxPlayers = maxPlayers;
            this.resumeToken = resumeToken;
        }

        void sendControl(String line) throws IOException {
            Socket out = control;
            if (out == null) throw new IOException("host offline");
            writeLine(out, line);
        }

        int nextGuestId() {
            for (int i = 1; i < maxPlayers; i++) {
                if (!guests.containsKey(i)) return i;
            }
            return -1;
        }
    }

    private static final class Guest {
        final int id;
        final String token;
        final Socket socket;
        volatile Socket hostData;
        volatile boolean paired = false;
        volatile boolean failed = false;
        final AtomicBoolean done = new AtomicBoolean(false);

        Guest(int id, String token, Socket socket) {
            this.id = id;
            this.token = token;
            this.socket = socket;
        }
    }

    private final class RateLimiter {
        private final Map<String, Deque<Long>> hits = new HashMap<>();

        synchronized boolean allow(String ip, int limitPerMinute) {
            long now = System.currentTimeMillis();
            Deque<Long> queue = hits.computeIfAbsent(ip, key -> new ArrayDeque<>());
            while (!queue.isEmpty() && now - queue.peekFirst() > 60_000L) {
                queue.pollFirst();
            }
            if (queue.size() >= limitPerMinute) return false;
            queue.addLast(now);
            return true;
        }

        synchronized void cleanup(long now) {
            hits.entrySet().removeIf(entry -> {
                Deque<Long> queue = entry.getValue();
                return queue.isEmpty() || now - queue.peekFirst() > 120_000L;
            });
        }
    }
}
