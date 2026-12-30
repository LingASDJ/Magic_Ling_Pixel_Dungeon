import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.zip.GZIPOutputStream;

/**
 * LobbyRelay 本地集成测试：大厅建房/加入/配对/双向转发/错误码。
 *
 * <p>不依赖游戏客户端，直接模拟房主控制连接、访客连接与数据连接。</p>
 */
public final class LobbyRelayTest {

    /** 测试内容关闭时服务器返回的反馈行。 */
    private static final String CLOSED_FEEDBACK_LINE =
            "ERR 1.0测试内容，由于先前错误发行才可游玩，目前已经关闭。";
    private static final int FRAME_VERSION = 25;
    private static final int FRAME_ROOM_STATE = 40;
    private static final int FRAME_HELLO = 1;
    private static final int FRAME_COMPRESSED_FLAG = 0x80;
    private static final int MODE_SOLO = 0;
    private static final int MODE_COOP = 1;
    private static final int MODE_CROSS = 2;

    private static int passed = 0;

    /**
     * 测试入口。
     *
     * @param args 未使用。
     * @throws Exception 测试失败或 IO 错误。
     */
    public static void main(String[] args) throws Exception {
        File config = File.createTempFile("mlpd-lobby-test", ".properties");
        config.deleteOnExit();
        try (FileWriter writer = new FileWriter(config, StandardCharsets.UTF_8)) {
            writer.write("lobby_port=0\n");
            writer.write("data_port=0\n");
            writer.write("guest_wait_seconds=5\n");
            writer.write("control_timeout_seconds=10\n");
            writer.write("rate_limit_per_minute=100\n");
            writer.write("reject_notice_seconds=1\n");
            writer.write("log_level=WARNING\n");
        }

        LobbyRelay relay = new LobbyRelay();
        relay.loadConfig(new String[]{"--config", config.getAbsolutePath()});
        relay.start();
        try {
            testListEmpty(relay);
            testListRooms(relay);
            testListSeparateRateLimit(relay);
            testHappyPath(relay);
            testPassword(relay);
            testNotFound(relay);
            testFull(relay);
            testCreateMaxPlayers(relay);
            testHostResume(relay);
            testBadToken(relay);
            testSoloAllowedForBlockedClient(relay);
            testOldProtocolCoopRejected(relay);
            testBlockedVersionCodeCrossRejected(relay);
            testBlockedVersionCodeCoopRejected(relay);
            testAllowedVersionCoopNotRejected(relay);
            testHigherProtocolCrossNotRejected(relay);
            testSoloSwitchToCoopRejected(relay);
            testCompressedRoomStateRejected(relay);
            System.out.println("LobbyRelayTest PASSED: " + passed + " checks");
        } finally {
            relay.stop();
            config.delete();
        }
    }

    private static void testListEmpty(LobbyRelay relay) throws Exception {
        try (Socket socket = new Socket()) {
            socket.connect(new InetSocketAddress("127.0.0.1", relay.lobbyPort()), 3000);
            socket.setSoTimeout(5000);
            sendLine(socket.getOutputStream(), "LIST");
            InputStream in = socket.getInputStream();
            check("ROOMS 0".equals(readLine(in)), "empty LIST reports zero rooms");
            check("END".equals(readLine(in)), "empty LIST ends");
        }
    }

    private static void testListRooms(LobbyRelay relay) throws Exception {
        try (Socket host1 = new Socket(); Socket host2 = new Socket()) {
            host1.connect(new InetSocketAddress("127.0.0.1", relay.lobbyPort()), 3000);
            host1.setSoTimeout(5000);
            createRoom(host1.getOutputStream(), "Host One");
            String room1 = readLine(host1.getInputStream());
            check(room1 != null && room1.startsWith("ROOM "), "list test host1 created: " + room1);
            String code1 = room1.split("\\s+")[1];
            // 房主创建后下发房间名，列表行应带 n=<base64>
            sendLine(host1.getOutputStream(), "ROOMNAME Test Room One");
            check("ROOMNAME_OK".equals(readLine(host1.getInputStream())),
                    "ROOMNAME accepted");

            host2.connect(new InetSocketAddress("127.0.0.1", relay.lobbyPort()), 3000);
            host2.setSoTimeout(5000);
            createRoom(host2.getOutputStream(), "HostTwo");
            String room2 = readLine(host2.getInputStream());
            check(room2 != null && room2.startsWith("ROOM "), "list test host2 created: " + room2);
            String code2 = room2.split("\\s+")[1];

            try (Socket guest = new Socket()) {
                guest.connect(new InetSocketAddress("127.0.0.1", relay.lobbyPort()), 3000);
                guest.setSoTimeout(5000);
                sendLine(guest.getOutputStream(), "JOIN " + code1);
                check("WAIT".equals(readLine(guest.getInputStream())), "list test guest waits");
                check(readLine(host1.getInputStream()).startsWith("GUEST "), "list test host1 gets GUEST");

                try (Socket list = new Socket()) {
                    list.connect(new InetSocketAddress("127.0.0.1", relay.lobbyPort()), 3000);
                    list.setSoTimeout(5000);
                    sendLine(list.getOutputStream(), "LIST");
                    InputStream in = list.getInputStream();
                    check("ROOMS 2".equals(readLine(in)), "LIST reports two rooms");

                    boolean found1 = false;
                    boolean found2 = false;
                    for (int i = 0; i < 2; i++) {
                        String row = readLine(in);
                        check(row != null && row.startsWith("ROOM "), "LIST row: " + row);
                        String[] parts = row.split("\\s+", 7);
                        check(parts.length == 7, "LIST row has seven fields: " + row);
                        check("4".equals(parts[3]), "LIST row max players is 4: " + row);
                        check("0".equals(parts[4]), "unlocked room reports lock=0: " + row);
                        check(parts[5].startsWith("n="), "LIST row carries room name: " + row);
                        String roomName = new String(Base64.getUrlDecoder().decode(
                                parts[5].substring(2)), StandardCharsets.UTF_8);
                        if (code1.equals(parts[1])) {
                            found1 = true;
                            check("2".equals(parts[2]), "room with guest reports 2 players: " + row);
                            check("Test Room One".equals(roomName),
                                    "room name preserved: " + row);
                            check("Host One".equals(parts[6]), "host name with space preserved: " + row);
                        } else if (code2.equals(parts[1])) {
                            found2 = true;
                            check("1".equals(parts[2]), "empty room reports 1 player: " + row);
                            check(roomName.isEmpty(), "unnamed room has empty room name: " + row);
                            check("HostTwo".equals(parts[6]), "host name preserved: " + row);
                        }
                    }
                    check(found1 && found2, "both rooms present in LIST");
                    check("END".equals(readLine(in)), "LIST ends");
                }
            }
        }
    }

    private static void testListSeparateRateLimit(LobbyRelay relay) throws Exception {
        for (int i = 0; i < 12; i++) {
            try (Socket socket = new Socket()) {
                socket.connect(new InetSocketAddress("127.0.0.1", relay.lobbyPort()), 3000);
                socket.setSoTimeout(5000);
                sendLine(socket.getOutputStream(), "LIST");
                InputStream in = socket.getInputStream();
                String first = readLine(in);
                check(first != null && first.startsWith("ROOMS "), "LIST " + (i + 1) + " succeeds");
                while (true) {
                    String line = readLine(in);
                    if (line == null || "END".equals(line)) break;
                }
            }
        }
        try (Socket host = new Socket()) {
            host.connect(new InetSocketAddress("127.0.0.1", relay.lobbyPort()), 3000);
            host.setSoTimeout(5000);
            createRoom(host.getOutputStream(), "HostAfterLists");
            check(readLine(host.getInputStream()).startsWith("ROOM "),
                    "CREATE still allowed after 12 LIST requests");
        }
    }

    private static void testHappyPath(LobbyRelay relay) throws Exception {
        try (Socket hostControl = new Socket()) {
            hostControl.connect(new InetSocketAddress("127.0.0.1", relay.lobbyPort()), 3000);
            hostControl.setSoTimeout(5000);
            OutputStream hostOut = hostControl.getOutputStream();
            InputStream hostIn = hostControl.getInputStream();
            createRoom(hostOut, "HostPlayer");
            String roomLine = readLine(hostIn);
            check(roomLine != null && roomLine.startsWith("ROOM "), "host receives ROOM: " + roomLine);
            String[] roomParts = roomLine.split("\\s+");
            String code = roomParts[1];
            int dataPort = Integer.parseInt(roomParts[2]);
            check(code.matches("\\d{6}"), "room code is 6 digits: " + code);

            try (Socket guest = new Socket()) {
                guest.connect(new InetSocketAddress("127.0.0.1", relay.lobbyPort()), 3000);
                guest.setSoTimeout(5000);
                OutputStream guestOut = guest.getOutputStream();
                InputStream guestIn = guest.getInputStream();
                sendLine(guestOut, "JOIN " + code);
                check("WAIT".equals(readLine(guestIn)), "guest receives WAIT");

                String guestLine = readLine(hostIn);
                check(guestLine != null && guestLine.startsWith("GUEST "), "host receives GUEST: " + guestLine);
                String[] guestParts = guestLine.split("\\s+");
                String guestId = guestParts[1];
                String token = guestParts[2];

                try (Socket hostData = new Socket()) {
                    hostData.connect(new InetSocketAddress("127.0.0.1", dataPort), 3000);
                    hostData.setSoTimeout(5000);
                    OutputStream hostDataOut = hostData.getOutputStream();
                    InputStream hostDataIn = hostData.getInputStream();
                    sendLine(hostDataOut, "DATA " + code + " " + guestId + " " + token);
                    check("OK".equals(readLine(hostDataIn)), "host data receives OK");
                    check("PAIRED".equals(readLine(guestIn)), "guest receives PAIRED");

                    hostDataOut.write("FROM_HOST".getBytes(StandardCharsets.UTF_8));
                    hostDataOut.flush();
                    check("FROM_HOST".equals(readExact(guestIn, "FROM_HOST".length())), "guest receives host bytes");

                    guestOut.write("FROM_GUEST".getBytes(StandardCharsets.UTF_8));
                    guestOut.flush();
                    check("FROM_GUEST".equals(readExact(hostDataIn, "FROM_GUEST".length())), "host receives guest bytes");
                }
            }
        }
    }

    private static void testPassword(LobbyRelay relay) throws Exception {
        try (Socket host = new Socket()) {
            host.connect(new InetSocketAddress("127.0.0.1", relay.lobbyPort()), 3000);
            host.setSoTimeout(5000);
            createRoom(host.getOutputStream(), "PasswordHost");
            String roomLine = readLine(host.getInputStream());
            check(roomLine != null && roomLine.startsWith("ROOM "),
                    "password test host created: " + roomLine);
            String code = roomLine.split("\\s+")[1];

            sendLine(host.getOutputStream(), "PASSWORD secret");
            check("PASSWORD_OK".equals(readLine(host.getInputStream())),
                    "host can set room password");

            try (Socket guest = new Socket()) {
                guest.connect(new InetSocketAddress("127.0.0.1", relay.lobbyPort()), 3000);
                guest.setSoTimeout(5000);
                sendLine(guest.getOutputStream(), "JOIN " + code + " wrong");
                check("ERR PASSWORD".equals(readLine(guest.getInputStream())),
                        "wrong password is rejected");
            }

            try (Socket list = new Socket()) {
                list.connect(new InetSocketAddress("127.0.0.1", relay.lobbyPort()), 3000);
                list.setSoTimeout(5000);
                sendLine(list.getOutputStream(), "LIST");
                InputStream in = list.getInputStream();
                String header = readLine(in);
                check(header != null && header.startsWith("ROOMS "), "password LIST header: " + header);
                int count = Integer.parseInt(header.substring("ROOMS ".length()).trim());
                boolean found = false;
                for (int i = 0; i < count; i++) {
                    String row = readLine(in);
                    if (row == null || "END".equals(row)) break;
                    String[] parts = row.split("\\s+", 6);
                    if (parts.length >= 6 && code.equals(parts[1])) {
                        found = true;
                        check("1".equals(parts[4]), "locked room reports lock=1: " + row);
                    }
                }
                check(found, "password room appears in LIST");
            }

            try (Socket guest = new Socket()) {
                guest.connect(new InetSocketAddress("127.0.0.1", relay.lobbyPort()), 3000);
                guest.setSoTimeout(5000);
                sendLine(guest.getOutputStream(), "JOIN " + code + " secret");
                check("WAIT".equals(readLine(guest.getInputStream())),
                        "correct password is accepted");
                check(readLine(host.getInputStream()).startsWith("GUEST "),
                        "host receives guest after correct password");
            }

            sendLine(host.getOutputStream(), "PASSWORD");
            check("PASSWORD_OK".equals(readLine(host.getInputStream())),
                    "host can clear room password");
            try (Socket guest = new Socket()) {
                guest.connect(new InetSocketAddress("127.0.0.1", relay.lobbyPort()), 3000);
                guest.setSoTimeout(5000);
                sendLine(guest.getOutputStream(), "JOIN " + code);
                check("WAIT".equals(readLine(guest.getInputStream())),
                        "cleared password allows blank join");
            }
        }
    }

    private static void testNotFound(LobbyRelay relay) throws Exception {
        try (Socket guest = new Socket()) {
            guest.connect(new InetSocketAddress("127.0.0.1", relay.lobbyPort()), 3000);
            guest.setSoTimeout(5000);
            sendLine(guest.getOutputStream(), "JOIN 999999");
            check("ERR NOT_FOUND".equals(readLine(guest.getInputStream())), "unknown room rejected");
        }
    }

    private static void testFull(LobbyRelay relay) throws Exception {
        try (Socket hostControl = new Socket()) {
            hostControl.connect(new InetSocketAddress("127.0.0.1", relay.lobbyPort()), 3000);
            hostControl.setSoTimeout(5000);
            createRoom(hostControl.getOutputStream(), "HostFull");
            String roomLine = readLine(hostControl.getInputStream());
            String code = roomLine.split("\\s+")[1];

            Socket[] guests = new Socket[4];
            try {
                for (int i = 0; i < 3; i++) {
                    guests[i] = new Socket();
                    guests[i].connect(new InetSocketAddress("127.0.0.1", relay.lobbyPort()), 3000);
                    guests[i].setSoTimeout(5000);
                    sendLine(guests[i].getOutputStream(), "JOIN " + code);
                    check("WAIT".equals(readLine(guests[i].getInputStream())), "guest " + (i + 1) + " waits");
                }
                guests[3] = new Socket();
                guests[3].connect(new InetSocketAddress("127.0.0.1", relay.lobbyPort()), 3000);
                guests[3].setSoTimeout(5000);
                sendLine(guests[3].getOutputStream(), "JOIN " + code);
                check("ERR FULL".equals(readLine(guests[3].getInputStream())), "4th guest rejected as FULL");
            } finally {
                for (Socket socket : guests) {
                    if (socket != null) socket.close();
                }
            }
        }
    }

    private static void testCreateMaxPlayers(LobbyRelay relay) throws Exception {
        try (Socket hostControl = new Socket()) {
            hostControl.connect(new InetSocketAddress("127.0.0.1", relay.lobbyPort()), 3000);
            hostControl.setSoTimeout(5000);
            createRoom(hostControl.getOutputStream(), "MaxHost");
            String roomLine = readLine(hostControl.getInputStream());
            String[] parts = roomLine.split("\\s+");
            check(roomLine.startsWith("ROOM "), "max test host created: " + roomLine);
            String code = parts[1];
            sendLine(hostControl.getOutputStream(), "MAXPLAYERS 2");
            check("MAXPLAYERS_OK 2".equals(readLine(hostControl.getInputStream())),
                    "host can set room max players");

            try (Socket guest1 = new Socket(); Socket guest2 = new Socket()) {
                guest1.connect(new InetSocketAddress("127.0.0.1", relay.lobbyPort()), 3000);
                guest1.setSoTimeout(5000);
                sendLine(guest1.getOutputStream(), "JOIN " + code);
                check("WAIT".equals(readLine(guest1.getInputStream())), "max=2 first guest waits");

                guest2.connect(new InetSocketAddress("127.0.0.1", relay.lobbyPort()), 3000);
                guest2.setSoTimeout(5000);
                sendLine(guest2.getOutputStream(), "JOIN " + code);
                check("ERR FULL".equals(readLine(guest2.getInputStream())), "max=2 second guest rejected");
            }
        }
    }

    private static void testHostResume(LobbyRelay relay) throws Exception {
        String code;
        String token;
        Socket host = new Socket();
        host.connect(new InetSocketAddress("127.0.0.1", relay.lobbyPort()), 3000);
        host.setSoTimeout(5000);
        createRoom(host.getOutputStream(), "ResumeHost");
        String roomLine = readLine(host.getInputStream());
        String[] parts = roomLine.split("\\s+");
        check(parts.length >= 4 && parts[0].equals("ROOM"),
                "CREATE returns resume token: " + roomLine);
        code = parts[1];
        token = parts[3];

        host.close();
        Thread.sleep(300);

        try (Socket bad = new Socket()) {
            bad.connect(new InetSocketAddress("127.0.0.1", relay.lobbyPort()), 3000);
            bad.setSoTimeout(5000);
            sendLine(bad.getOutputStream(), "RESUME " + code + " deadbeef");
            check("ERR NOT_FOUND".equals(readLine(bad.getInputStream())),
                    "wrong resume token rejected");
        }

        try (Socket resumed = new Socket()) {
            resumed.connect(new InetSocketAddress("127.0.0.1", relay.lobbyPort()), 3000);
            resumed.setSoTimeout(5000);
            sendLine(resumed.getOutputStream(), "RESUME " + code + " " + token);
            String resumedLine = readLine(resumed.getInputStream());
            check(resumedLine != null && resumedLine.startsWith("ROOM " + code + " "),
                    "host resumes room: " + resumedLine);

            try (Socket guest = new Socket()) {
                guest.connect(new InetSocketAddress("127.0.0.1", relay.lobbyPort()), 3000);
                guest.setSoTimeout(5000);
                sendLine(guest.getOutputStream(), "JOIN " + code);
                check("WAIT".equals(readLine(guest.getInputStream())),
                        "guest can join resumed room");
                check(readLine(resumed.getInputStream()).startsWith("GUEST "),
                        "resumed host receives GUEST");
            }
        }
    }

    private static void testBadToken(LobbyRelay relay) throws Exception {
        try (Socket hostControl = new Socket()) {
            hostControl.connect(new InetSocketAddress("127.0.0.1", relay.lobbyPort()), 3000);
            hostControl.setSoTimeout(5000);
            createRoom(hostControl.getOutputStream(), "HostToken");
            String roomLine = readLine(hostControl.getInputStream());
            String code = roomLine.split("\\s+")[1];
            int dataPort = Integer.parseInt(roomLine.split("\\s+")[2]);

            try (Socket hostData = new Socket()) {
                hostData.connect(new InetSocketAddress("127.0.0.1", dataPort), 3000);
                hostData.setSoTimeout(5000);
                sendLine(hostData.getOutputStream(), "DATA " + code + " 1 deadbeef");
                check("ERR BAD_TOKEN".equals(readLine(hostData.getInputStream())), "bad token rejected");
            }
        }
    }

    /** 正式版旧协议/问题版本代码的各自为战房间必须放行。 */
    private static void testSoloAllowedForBlockedClient(LobbyRelay relay) throws Exception {
        try (PairedRoom room = openPairedRoom(relay, "SoloBlockedHost")) {
            sendVersion(room, 152, 2026122700);
            sendRoomState(room, 8, MODE_SOLO, false);
            sendFrame(room.hostData.getOutputStream(), FRAME_HELLO,
                    "solo-ok".getBytes(StandardCharsets.UTF_8));
            TestFrame vf = readFrame(room.guest.getInputStream());
            check(vf.type == FRAME_VERSION, "VERSION frame forwarded intact to guest");
            TestFrame rf = readFrame(room.guest.getInputStream());
            check(rf.type == FRAME_ROOM_STATE && modeOf(rf.payload) == MODE_SOLO,
                    "SOLO ROOM_STATE frame forwarded intact");
            TestFrame hf = readFrame(room.guest.getInputStream());
            check(hf.type == FRAME_HELLO
                            && "solo-ok".equals(new String(hf.payload, StandardCharsets.UTF_8)),
                    "SOLO game data still forwarded after sniffing");
            sendLine(room.hostControl.getOutputStream(), "PING");
            check("PONG".equals(readLine(room.hostControl.getInputStream())),
                    "SOLO room stays open for protocol 152 / version 2026122700");
        }
    }

    /** 协议低于 160：联合对抗必须关闭。 */
    private static void testOldProtocolCoopRejected(LobbyRelay relay) throws Exception {
        assertModeClosed(relay, "OldProtocolCoopHost", 159, 2147483000, MODE_COOP, false);
    }

    /** 版本代码 2026122700：即使协议达标，异界同战也必须关闭。 */
    private static void testBlockedVersionCodeCrossRejected(LobbyRelay relay) throws Exception {
        assertModeClosed(relay, "BlockedCodeCrossHost", 160, 2026122700, MODE_CROSS, false);
    }

    /** 当前正式版组合（协议 152 + 版本代码 2026122700）：联合对抗必须关闭。 */
    private static void testBlockedVersionCodeCoopRejected(LobbyRelay relay) throws Exception {
        assertModeClosed(relay, "BlockedCodeCoopHost", 152, 2026122700, MODE_COOP, false);
    }

    /** 协议与版本均合规：联合对抗不关闭。 */
    private static void testAllowedVersionCoopNotRejected(LobbyRelay relay) throws Exception {
        try (PairedRoom room = openPairedRoom(relay, "AllowedCoopHost")) {
            sendVersion(room, 160, 2147483000);
            sendRoomState(room, 8, MODE_COOP, false);
            check(readFrame(room.guest.getInputStream()).type == FRAME_VERSION,
                    "allowed COOP VERSION frame forwarded");
            check(readFrame(room.guest.getInputStream()).type == FRAME_ROOM_STATE,
                    "allowed COOP ROOM_STATE frame forwarded");
            sendLine(room.hostControl.getOutputStream(), "PING");
            check("PONG".equals(readLine(room.hostControl.getInputStream())),
                    "protocol 160 COOP room stays open");
        }
    }

    /** 高于 160 的协议且非问题版本代码：异界同战不关闭。 */
    private static void testHigherProtocolCrossNotRejected(LobbyRelay relay) throws Exception {
        try (PairedRoom room = openPairedRoom(relay, "HigherCrossHost")) {
            sendVersion(room, 161, 2147483646);
            sendRoomState(room, 8, MODE_CROSS, false);
            check(readFrame(room.guest.getInputStream()).type == FRAME_VERSION,
                    "higher protocol VERSION frame forwarded");
            check(readFrame(room.guest.getInputStream()).type == FRAME_ROOM_STATE,
                    "higher protocol ROOM_STATE frame forwarded");
            sendLine(room.hostControl.getOutputStream(), "PING");
            check("PONG".equals(readLine(room.hostControl.getInputStream())),
                    "protocol 161 CROSS room stays open");
        }
    }

    /** 旧客户端先是各自为战，随后切换联合对抗：切换后立即关闭。 */
    private static void testSoloSwitchToCoopRejected(LobbyRelay relay) throws Exception {
        try (PairedRoom room = openPairedRoom(relay, "SoloSwitchHost")) {
            sendVersion(room, 152, 2026122700);
            sendRoomState(room, 8, MODE_SOLO, false);
            sendLine(room.hostControl.getOutputStream(), "PING");
            check("PONG".equals(readLine(room.hostControl.getInputStream())),
                    "SOLO room stays open before switching mode");
            sendRoomState(room, 8, MODE_COOP, false);
            check(CLOSED_FEEDBACK_LINE.equals(readLine(room.hostControl.getInputStream())),
                    "switching to COOP closes room with notice");
            check(readLine(room.hostControl.getInputStream()) == null,
                    "host control closed after mode-switch notice");
            assertRoomGone(relay, room.code);
        }
    }

    /** ROOM_STATE 被 gzip 压缩（类型最高位置 1）时仍能识别模式。 */
    private static void testCompressedRoomStateRejected(LobbyRelay relay) throws Exception {
        assertModeClosed(relay, "CompressedCrossHost", 160, 2026122700, MODE_CROSS, true);
    }

    /**
     * 断言命中版本条件且模式不是各自为战的房间被关闭：房主收到关闭反馈并断开，
     * 房间不再出现在列表且无法加入。
     */
    private static void assertModeClosed(LobbyRelay relay, String hostName, int protocol,
                                         int versionCode, int mode, boolean compressed)
            throws Exception {
        try (PairedRoom room = openPairedRoom(relay, hostName)) {
            sendVersion(room, protocol, versionCode);
            sendRoomState(room, 8, mode, compressed);
            check(CLOSED_FEEDBACK_LINE.equals(readLine(room.hostControl.getInputStream())),
                    "mode " + mode + " closed for protocol " + protocol + "/" + versionCode
                            + " (" + hostName + ")");
            check(readLine(room.hostControl.getInputStream()) == null,
                    "host control closed after notice for " + hostName);
            assertRoomGone(relay, room.code);
        }
    }

    /**
     * 建立完整配对的房间：房主控制连接、访客连接（配对后即数据通道）、
     * 房主数据连接。返回时双方已可发送原始游戏帧。
     */
    private static PairedRoom openPairedRoom(LobbyRelay relay, String hostName) throws Exception {
        Socket hostControl = new Socket();
        Socket guest = new Socket();
        Socket hostData = new Socket();
        try {
            hostControl.connect(new InetSocketAddress("127.0.0.1", relay.lobbyPort()), 3000);
            hostControl.setSoTimeout(8000);
            createRoom(hostControl.getOutputStream(), hostName);
            String roomLine = readLine(hostControl.getInputStream());
            check(roomLine != null && roomLine.startsWith("ROOM "),
                    "paired-room host created: " + roomLine);
            String[] parts = roomLine.split("\\s+");
            String code = parts[1];
            int dataPort = Integer.parseInt(parts[2]);

            guest.connect(new InetSocketAddress("127.0.0.1", relay.lobbyPort()), 3000);
            guest.setSoTimeout(8000);
            sendLine(guest.getOutputStream(), "JOIN " + code);
            check("WAIT".equals(readLine(guest.getInputStream())),
                    "paired-room guest waits");

            String guestLine = readLine(hostControl.getInputStream());
            check(guestLine != null && guestLine.startsWith("GUEST "),
                    "paired-room host gets GUEST: " + guestLine);
            String[] guestParts = guestLine.split("\\s+");

            hostData.connect(new InetSocketAddress("127.0.0.1", dataPort), 3000);
            hostData.setSoTimeout(8000);
            sendLine(hostData.getOutputStream(),
                    "DATA " + code + " " + guestParts[1] + " " + guestParts[2]);
            check("OK".equals(readLine(hostData.getInputStream())),
                    "paired-room host data receives OK");
            check("PAIRED".equals(readLine(guest.getInputStream())),
                    "paired-room guest receives PAIRED");
            return new PairedRoom(hostControl, guest, hostData, code);
        } catch (Throwable t) {
            closeQuietly(hostControl);
            closeQuietly(guest);
            closeQuietly(hostData);
            throw t;
        }
    }

    private static void assertRoomGone(LobbyRelay relay, String code) throws Exception {
        try (Socket list = new Socket()) {
            list.connect(new InetSocketAddress("127.0.0.1", relay.lobbyPort()), 3000);
            list.setSoTimeout(5000);
            sendLine(list.getOutputStream(), "LIST");
            InputStream in = list.getInputStream();
            String header = readLine(in);
            check(header != null && header.startsWith("ROOMS "),
                    "LIST after rejection: " + header);
            int count = Integer.parseInt(header.substring("ROOMS ".length()).trim());
            boolean found = false;
            for (int i = 0; i < count; i++) {
                String row = readLine(in);
                if (row != null && row.startsWith("ROOM " + code + " ")) found = true;
            }
            check(!found, "closed room " + code + " is not listed");
            check("END".equals(readLine(in)), "LIST ends after checking room " + code);
        }
        try (Socket guest = new Socket()) {
            guest.connect(new InetSocketAddress("127.0.0.1", relay.lobbyPort()), 3000);
            guest.setSoTimeout(5000);
            sendLine(guest.getOutputStream(), "JOIN " + code);
            check("ERR NOT_FOUND".equals(readLine(guest.getInputStream())),
                    "closed room " + code + " cannot be joined");
        }
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError("FAILED: " + message);
        passed++;
        System.out.println("ok - " + message);
    }

    private static void createRoom(OutputStream out, String hostName) throws IOException {
        sendLine(out, "CREATE " + hostName);
    }

    private static void sendVersion(PairedRoom room, int protocol, int versionCode)
            throws IOException {
        sendFrame(room.hostData.getOutputStream(), FRAME_VERSION,
                versionPayload(protocol, versionCode));
    }

    private static void sendRoomState(PairedRoom room, int format, int mode, boolean compressed)
            throws IOException {
        byte[] payload = roomStatePayload(format, mode);
        int type = FRAME_ROOM_STATE;
        if (compressed) {
            payload = gzip(payload);
            type |= FRAME_COMPRESSED_FLAG;
        }
        sendFrame(room.hostData.getOutputStream(), type, payload);
    }

    private static byte[] versionPayload(int protocol, int versionCode) throws IOException {
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        DataOutputStream dos = new DataOutputStream(bos);
        dos.writeInt(protocol);
        dos.writeInt(versionCode);
        dos.writeInt(0);
        dos.flush();
        return bos.toByteArray();
    }

    /**
     * 构造与客户端 encodeRoomState 布局一致的载荷：模式位于偏移 28（format>=5）。
     */
    private static byte[] roomStatePayload(int format, int mode) throws IOException {
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        DataOutputStream dos = new DataOutputStream(bos);
        dos.writeInt(format);
        dos.writeBoolean(false);   // save.selected
        dos.writeBoolean(false);   // save.isNew
        dos.writeBoolean(false);   // save.started
        dos.writeInt(0);           // save.slot
        dos.writeLong(0L);         // save.seed
        dos.writeInt(0);           // save.depth
        dos.writeInt(0);           // save.level
        dos.writeBoolean(false);   // save.inGame
        if (format >= 5) dos.writeInt(mode);
        dos.writeInt(4);           // maxPlayers
        dos.flush();
        return bos.toByteArray();
    }

    private static int modeOf(byte[] roomStatePayload) {
        return ((roomStatePayload[28] & 0xff) << 24)
                | ((roomStatePayload[29] & 0xff) << 16)
                | ((roomStatePayload[30] & 0xff) << 8)
                | (roomStatePayload[31] & 0xff);
    }

    private static byte[] gzip(byte[] data) throws IOException {
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        try (GZIPOutputStream gz = new GZIPOutputStream(bos)) {
            gz.write(data);
        }
        return bos.toByteArray();
    }

    private static void sendFrame(OutputStream out, int type, byte[] payload) throws IOException {
        out.write((payload.length >>> 24) & 0xff);
        out.write((payload.length >>> 16) & 0xff);
        out.write((payload.length >>> 8) & 0xff);
        out.write(payload.length & 0xff);
        out.write(type & 0xff);
        out.write(payload);
        out.flush();
    }

    private static TestFrame readFrame(InputStream in) throws IOException {
        DataInputStream di = new DataInputStream(in);
        int len = di.readInt();
        int type = di.readUnsignedByte();
        byte[] payload = new byte[len];
        di.readFully(payload);
        return new TestFrame(type, payload);
    }

    private static void closeQuietly(Socket socket) {
        if (socket == null) return;
        try {
            socket.close();
        } catch (IOException ignored) {
            // 测试清理忽略关闭错误。
        }
    }

    private static void sendLine(OutputStream out, String line) throws IOException {
        out.write((line + "\n").getBytes(StandardCharsets.UTF_8));
        out.flush();
    }

    private static String readLine(InputStream in) throws IOException {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        int b;
        while ((b = in.read()) >= 0) {
            if (b == '\n') {
                String s = buffer.toString(StandardCharsets.UTF_8);
                return s.endsWith("\r") ? s.substring(0, s.length() - 1) : s;
            }
            buffer.write(b);
        }
        return buffer.size() == 0 ? null : buffer.toString(StandardCharsets.UTF_8);
    }

    private static String readExact(InputStream in, int length) throws IOException {
        byte[] bytes = new byte[length];
        int off = 0;
        while (off < length) {
            int n = in.read(bytes, off, length - off);
            if (n < 0) throw new IOException("EOF after " + off + " bytes");
            off += n;
        }
        return new String(bytes, StandardCharsets.UTF_8);
    }

    private static final class TestFrame {
        final int type;
        final byte[] payload;

        TestFrame(int type, byte[] payload) {
            this.type = type;
            this.payload = payload;
        }
    }

    private static final class PairedRoom implements AutoCloseable {
        final Socket hostControl;
        final Socket guest;
        final Socket hostData;
        final String code;

        PairedRoom(Socket hostControl, Socket guest, Socket hostData, String code) {
            this.hostControl = hostControl;
            this.guest = guest;
            this.hostData = hostData;
            this.code = code;
        }

        @Override
        public void close() {
            closeQuietly(hostControl);
            closeQuietly(guest);
            closeQuietly(hostData);
        }
    }
}
