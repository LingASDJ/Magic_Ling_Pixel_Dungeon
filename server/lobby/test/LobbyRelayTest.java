import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

/**
 * LobbyRelay 本地集成测试：大厅建房/加入/配对/双向转发/错误码。
 *
 * <p>不依赖游戏客户端，直接模拟房主控制连接、访客连接与数据连接。</p>
 */
public final class LobbyRelayTest {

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
            sendLine(host1.getOutputStream(), "CREATE Host One");
            String room1 = readLine(host1.getInputStream());
            check(room1 != null && room1.startsWith("ROOM "), "list test host1 created: " + room1);
            String code1 = room1.split("\\s+")[1];
            // 房主创建后下发房间名，列表行应带 n=<base64>
            sendLine(host1.getOutputStream(), "ROOMNAME Test Room One");
            check("ROOMNAME_OK".equals(readLine(host1.getInputStream())),
                    "ROOMNAME accepted");

            host2.connect(new InetSocketAddress("127.0.0.1", relay.lobbyPort()), 3000);
            host2.setSoTimeout(5000);
            sendLine(host2.getOutputStream(), "CREATE HostTwo");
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
            sendLine(host.getOutputStream(), "CREATE HostAfterLists");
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
            sendLine(hostOut, "CREATE HostPlayer");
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
            sendLine(host.getOutputStream(), "CREATE PasswordHost");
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
            sendLine(hostControl.getOutputStream(), "CREATE HostFull");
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
            sendLine(hostControl.getOutputStream(), "CREATE MaxHost");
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
        sendLine(host.getOutputStream(), "CREATE ResumeHost");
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
            sendLine(hostControl.getOutputStream(), "CREATE HostToken");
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

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError("FAILED: " + message);
        passed++;
        System.out.println("ok - " + message);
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
}
