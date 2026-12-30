import java.io.ByteArrayInputStream;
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
import java.util.zip.GZIPInputStream;

/**
 * 魔棱地牢联机版 —— 大厅 / 转发服务器（A 模式）。
 *
 * <p>只做房间配对与双向字节转发，不保存玩家存档、不记录聊天内容。
 * 为关闭 1.0 测试内容，会只读镜像房主→访客的 VERSION / ROOM_STATE 帧，
 * 识别房主联机协议、客户端版本代码与房间模式；转发字节不做任何修改。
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
    /** 允许建房的最低联机协议版本；低于此值只开放各自为战。 */
    private static final int MIN_ALLOWED_PROTOCOL = 160;
    /** 发行失误的客户端版本代码；即使协议达标也只开放各自为战。 */
    private static final long BLOCKED_CLIENT_VERSION_CODE = 2026122700L;
    /** 测试内容关闭时反馈给房主的信息。 */
    private static final String TEST_CONTENT_CLOSED_MESSAGE =
            "1.0测试内容，由于先前错误发行才可游玩，目前已经关闭。";
    /** 默认拒绝后保留控制连接用于展示关闭提示的秒数（0=立即关闭）。 */
    private static final int DEFAULT_REJECT_NOTICE_SECONDS = 15;
    /** 游戏帧：房主 → 访客的版本握手（协议 + 客户端版本代码 + 版本名）。 */
    private static final int FRAME_VERSION = 25;
    /** 游戏帧：房主 → 访客的房间状态（含玩法模式；v5 起位于固定偏移）。 */
    private static final int FRAME_ROOM_STATE = 40;
    /** 游戏房主侧压缩标志位。 */
    private static final int FRAME_COMPRESSED_FLAG = 0x80;
    /** 游戏单帧最大长度（与客户端 MAX_FRAME 一致）。 */
    private static final int FRAME_MAX_LENGTH = 64 * 1024 * 1024;
    /** 只镜像不超过此长度的版本/房间状态帧，避免为业务大帧分配内存。 */
    private static final int FRAME_INSPECT_LIMIT = 1024 * 1024;
    /** 房间模式：各自为战（0），唯一对旧协议/问题版本代码放行的模式。 */
    private static final int MODE_SOLO = 0;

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
    private int rejectNoticeSeconds = DEFAULT_REJECT_NOTICE_SECONDS;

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
        rejectNoticeSeconds = intProp("reject_notice_seconds", DEFAULT_REJECT_NOTICE_SECONDS);
        if (rejectNoticeSeconds < 0) rejectNoticeSeconds = 0;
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
        if (room.closed) return;
        runHostControl(room, socket);
    }

    /**
     * 只读解析房主发给访客的 VERSION 游戏帧，记录房主的联机协议与客户端版本代码。
     *
     * @param room 所在房间。
     * @param payload 帧载荷：int 协议版本、int 客户端版本代码、后续版本名。
     */
    private void onHostVersionFrame(Room room, byte[] payload) {
        if (payload.length < 8) return;
        int protocol = readIntBigEndian(payload, 0);
        int versionCode = readIntBigEndian(payload, 4);
        boolean learned = false;
        synchronized (room) {
            if (!room.hostVersionKnown) {
                room.hostProtocol = protocol;
                room.hostVersionCode = versionCode;
                room.hostVersionKnown = true;
                learned = true;
            }
        }
        if (learned) {
            log.info("room " + room.code + " host handshake protocol=" + protocol
                    + " versionCode=" + versionCode);
        }
        checkModeRestriction(room);
    }

    /**
     * 只读解析房主发给访客的 ROOM_STATE 游戏帧，记录房间模式。
     * 模式字段自格式 v5 起存在，位于载荷偏移 28。
     *
     * @param room 所在房间。
     * @param payload 帧载荷：格式版本、存档信息、inGame、模式等。
     */
    private void onHostRoomStateFrame(Room room, byte[] payload) {
        if (payload.length < 4) return;
        int format = readIntBigEndian(payload, 0);
        int mode = MODE_SOLO;
        if (format >= 5) {
            if (payload.length < 32) return;
            mode = readIntBigEndian(payload, 28);
        }
        boolean changed;
        synchronized (room) {
            changed = !room.hostModeKnown || room.hostRoomMode != mode;
            room.hostModeKnown = true;
            room.hostRoomMode = mode;
        }
        if (changed) {
            log.info("room " + room.code + " host room mode=" + mode
                    + " (format " + format + ")");
        }
        checkModeRestriction(room);
    }

    /**
     * 版本限制检查：房主协议低于 160 或客户端版本代码为 2026122700 时，
     * 只开放各自为战（模式 0）；联合对抗（1）与异界同战（2）关闭。
     *
     * @param room 房间。
     */
    private void checkModeRestriction(Room room) {
        int protocol;
        int versionCode;
        int mode;
        synchronized (room) {
            if (!room.hostVersionKnown || !room.hostModeKnown) return;
            protocol = room.hostProtocol;
            versionCode = room.hostVersionCode;
            mode = room.hostRoomMode;
        }
        if (mode == MODE_SOLO) return;
        if (protocol >= MIN_ALLOWED_PROTOCOL && versionCode != BLOCKED_CLIENT_VERSION_CODE) {
            return;
        }
        rejectRoom(room, "host protocol=" + protocol + " versionCode=" + versionCode
                + " mode=" + mode + " (only SOLO allowed)");
    }

    /**
     * 关闭不符合要求的房间并反馈关闭信息。
     *
     * <p>先向房主写入关闭信息，再将房间移出房间列表并断开访客；控制连接按
     * {@code reject_notice_seconds} 短暂保留，让客户端有机会展示反馈信息。</p>
     *
     * @param room 需要关闭的房间。
     * @param reason 写入日志的原因。
     */
    private void rejectRoom(Room room, String reason) {
        Socket control;
        synchronized (room) {
            if (room.closed || room.rejected) return;
            room.rejected = true;
            control = room.control;
            room.control = null;
        }
        log.info("room " + room.code + " rejected: " + reason);
        if (control != null) {
            try {
                writeLine(control, "ERR " + TEST_CONTENT_CLOSED_MESSAGE);
            } catch (IOException ignored) {
                // 房主已断开也继续关闭房间。
            }
        }
        closeRoom(room, "rejected: " + reason);
        if (control != null) closeRejectedSocketLater(control);
    }

    /**
     * 拒绝后延迟关闭房主控制连接，让客户端有机会展示反馈信息。
     *
     * <p>不在这里读取控制连接，避免与房主控制线程同时读同一个 socket。</p>
     *
     * @param socket 已拒绝的房主控制连接。
     */
    private void closeRejectedSocketLater(final Socket socket) {
        if (rejectNoticeSeconds <= 0) {
            closeQuietly(socket);
            return;
        }
        Thread closer = new Thread(() -> {
            try {
                Thread.sleep(rejectNoticeSeconds * 1000L);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            closeQuietly(socket);
        }, "mlpd-reject-close");
        closer.setDaemon(true);
        closer.start();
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
        Thread up = new Thread(() -> relay(room, guest, guest.socket, guest.hostData, false),
                "relay-guest-host");
        Thread down = new Thread(() -> relay(room, guest, guest.hostData, guest.socket, true),
                "relay-host-guest");
        up.setDaemon(true);
        down.setDaemon(true);
        up.start();
        down.start();
    }

    /**
     * 原样转发数据；{@code inspectHostFrames} 为 true 时只读镜像房主→访客
     * 的游戏帧，用于识别协议/版本与房间模式，不修改转发内容。
     */
    private void relay(Room room, Guest guest, Socket from, Socket to, boolean inspectHostFrames) {
        byte[] buffer = new byte[8192];
        FrameSniffer sniffer = inspectHostFrames ? new FrameSniffer(room) : null;
        try {
            InputStream in = from.getInputStream();
            OutputStream out = to.getOutputStream();
            int n;
            while ((n = in.read(buffer)) >= 0) {
                if (n > 0) {
                    out.write(buffer, 0, n);
                    out.flush();
                    if (sniffer != null) sniffer.feed(buffer, 0, n);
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

    /** 大端读取 int（游戏帧载荷使用 DataOutputStream 大端编码）。 */
    private static int readIntBigEndian(byte[] data, int offset) {
        return ((data[offset] & 0xff) << 24)
                | ((data[offset + 1] & 0xff) << 16)
                | ((data[offset + 2] & 0xff) << 8)
                | (data[offset + 3] & 0xff);
    }

    /**
     * 解压压缩帧，限制解压后长度，避免异常帧占用过多内存。
     *
     * @param data 压缩数据。
     * @param limit 解压后最大字节数。
     * @return 解压后数据。
     * @throws IOException 数据损坏或超过上限。
     */
    private static byte[] gunzipLimited(byte[] data, int limit) throws IOException {
        try (GZIPInputStream gz = new GZIPInputStream(new ByteArrayInputStream(data));
             ByteArrayOutputStream out = new ByteArrayOutputStream(
                     Math.min(limit, Math.max(64, data.length * 2)))) {
            byte[] buf = new byte[4096];
            int n;
            while ((n = gz.read(buf)) > 0) {
                if (out.size() + n > limit) throw new IOException("frame too large");
                out.write(buf, 0, n);
            }
            return out.toByteArray();
        }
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

    /**
     * 只读游戏帧镜像解析器：按「4 字节大端长度 + 1 字节类型（最高位=压缩）+ 载荷」
     * 从转发字节中提取房主的 VERSION（25）与 ROOM_STATE（40）。
     * 只缓存需要识别的帧，其余帧直接跳过；解析失败时停止镜像，不影响原样转发。
     */
    private final class FrameSniffer {
        private final Room room;
        private final byte[] header = new byte[5];
        private int headerPos = 0;
        private int wireType = 0;
        private byte[] payload = null;
        private int payloadPos = 0;
        private int skip = 0;
        private boolean broken = false;

        FrameSniffer(Room room) {
            this.room = room;
        }

        void feed(byte[] data, int off, int len) {
            if (broken || len <= 0) return;
            int pos = off;
            int end = off + len;
            while (pos < end && !broken) {
                if (headerPos < header.length) {
                    int take = Math.min(header.length - headerPos, end - pos);
                    System.arraycopy(data, pos, header, headerPos, take);
                    headerPos += take;
                    pos += take;
                    if (headerPos == header.length) beginFrame();
                    continue;
                }
                if (payload != null) {
                    int take = Math.min(payload.length - payloadPos, end - pos);
                    System.arraycopy(data, pos, payload, payloadPos, take);
                    payloadPos += take;
                    pos += take;
                    if (payloadPos == payload.length) {
                        endFrame();
                        headerPos = 0;
                    }
                    continue;
                }
                if (skip > 0) {
                    int take = Math.min(skip, end - pos);
                    skip -= take;
                    pos += take;
                    if (skip == 0) headerPos = 0;
                    continue;
                }
                // 没有待处理数据时重新对齐到下一帧头。
                headerPos = 0;
            }
        }

        private void beginFrame() {
            int len = ((header[0] & 0xff) << 24)
                    | ((header[1] & 0xff) << 16)
                    | ((header[2] & 0xff) << 8)
                    | (header[3] & 0xff);
            wireType = header[4] & 0xff;
            if (len < 0 || len > FRAME_MAX_LENGTH) {
                broken = true;
                return;
            }
            int type = wireType & ~FRAME_COMPRESSED_FLAG;
            boolean inspect = (type == FRAME_VERSION || type == FRAME_ROOM_STATE)
                    && len <= FRAME_INSPECT_LIMIT;
            if (inspect) {
                payload = new byte[len];
                payloadPos = 0;
                skip = 0;
                if (len == 0) {
                    endFrame();
                    headerPos = 0;
                }
            } else {
                payload = null;
                payloadPos = 0;
                skip = len;
                if (skip == 0) headerPos = 0;
            }
        }

        private void endFrame() {
            byte[] data = payload;
            payload = null;
            int type = wireType & ~FRAME_COMPRESSED_FLAG;
            boolean compressed = (wireType & FRAME_COMPRESSED_FLAG) != 0;
            if (compressed) {
                try {
                    data = gunzipLimited(data, FRAME_INSPECT_LIMIT);
                } catch (IOException e) {
                    return;
                }
            }
            if (type == FRAME_VERSION) {
                onHostVersionFrame(room, data);
            } else if (type == FRAME_ROOM_STATE) {
                onHostRoomStateFrame(room, data);
            }
        }
    }

    private static final class Room {
        final String code;
        final String hostName;
        volatile Socket control;
        /** 房间人数上限；房主可通过 MAXPLAYERS 控制命令调整。 */
        volatile int maxPlayers;
        final long createdAt = System.currentTimeMillis();
        volatile long lastSeen = createdAt;
        volatile boolean closed = false;
        /** 已被版本/模式限制拒绝，防止多个访客线程重复关闭。 */
        boolean rejected = false;
        /** 房主联机协议；从房主→访客的 VERSION 游戏帧只读解析（受 room 锁保护）。 */
        boolean hostVersionKnown = false;
        int hostProtocol = 0;
        int hostVersionCode = 0;
        /** 房主当前房间模式；从房主→访客的 ROOM_STATE 游戏帧只读解析（受 room 锁保护）。 */
        boolean hostModeKnown = false;
        int hostRoomMode = MODE_SOLO;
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
