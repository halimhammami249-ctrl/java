import java.io.*;
import java.net.*;
import java.sql.*;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class ClientHandler extends Thread {

    Socket socket;
    BufferedReader in;
    PrintWriter out;
    String username;

    private final DateTimeFormatter timeFormat =
            DateTimeFormatter.ofPattern("HH:mm");

    public ClientHandler(Socket socket) {

        try {

            this.socket = socket;

            in = new BufferedReader(
                    new InputStreamReader(
                            socket.getInputStream()
                    )
            );

            out = new PrintWriter(
                    socket.getOutputStream(),
                    true
            );

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void run() {

        try {

            // ================= LOGIN =================

            username = in.readLine();

            if (username == null ||
                    username.trim().isEmpty()) {

                socket.close();
                return;
            }

            username =
                    username.trim().toLowerCase();

            System.out.println(
                    "LOGIN USER = "
                            + username
            );

            if (Server.users.contains(username)) {

                send(
                        "❌ Username already taken"
                );

                socket.close();

                return;
            }

            Server.users.add(username);

            String joinTime =
                    LocalTime.now()
                            .format(timeFormat);

            Server.broadcast(
                    "[" + joinTime + "] 🟢 "
                            + username
                            + " joined"
            );

            Server.updateUsers();

            loadHistory();

            // ================= CHAT LOOP =================

            String msg;

            while ((msg = in.readLine()) != null) {

                msg = msg.trim();

                if (msg.isEmpty()) continue;

                String time =
                        LocalTime.now()
                                .format(timeFormat);

                System.out.println(
                        "CHAT ["
                                + username
                                + "] : "
                                + msg
                );

                // ================= TYPING =================

                if (msg.equals("/typing")) {

                    for (ClientHandler c : Server.clients) {

                        if (c != this) {

                            c.send(
                                    "✍ "
                                            + username
                                            + " is typing..."
                            );
                        }
                    }

                    continue;
                }

                // ================= PRIVATE =================

                if (msg.startsWith("/msg ")) {

                    String[] parts =
                            msg.split(" ", 3);

                    if (parts.length < 3)
                        continue;

                    String target =
                            parts[1]
                                    .trim()
                                    .toLowerCase();

                    String text =
                            parts[2];

                    boolean found = false;

                    for (ClientHandler c : Server.clients) {

                        if (c.username != null
                                &&
                                c.username.equals(target)) {

                            c.send(
                                    "[" + time + "] ⭐ 🔒 PM from "
                                            + username
                                            + ": "
                                            + text
                            );

                            found = true;
                        }
                    }

                    if (!found) {

                        send(
                                "❌ User not found: "
                                        + target
                        );
                    }
                }

                // ================= NORMAL CHAT =================

                else {

                    saveMessage(
                            username,
                            msg
                    );

                    Server.broadcast(
                            "[" + time + "] 💬 "
                                    + username
                                    + ": "
                                    + msg
                    );

                    send("👁 Seen by server");
                }
            }

        } catch (Exception e) {

            System.out.println(
                    "Client disconnected: "
                            + username
            );

        } finally {

            if (username != null) {

                Server.users.remove(username);

                String leaveTime =
                        LocalTime.now()
                                .format(timeFormat);

                Server.broadcast(
                        "[" + leaveTime + "] 🔴 "
                                + username
                                + " left"
                );

                Server.updateUsers();
            }

            Server.clients.remove(this);

            try {
                socket.close();
            } catch (Exception ignored) {}
        }
    }

    // ================= SAVE MESSAGE =================

    void saveMessage(
            String username,
            String message
    ) {

        try {

            Connection con =
                    Database.connect();

            String sql =
                    "INSERT INTO messages(username, message) VALUES (?, ?)";

            PreparedStatement ps =
                    con.prepareStatement(sql);

            ps.setString(1, username);
            ps.setString(2, message);

            ps.executeUpdate();

            con.close();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ================= LOAD HISTORY =================

    void loadHistory() {

        try {

            Connection con =
                    Database.connect();

            String sql =
                    "SELECT username, message, created_at " +
                    "FROM messages " +
                    "ORDER BY id DESC LIMIT 20";

            PreparedStatement ps =
                    con.prepareStatement(sql);

            ResultSet rs =
                    ps.executeQuery();

            while (rs.next()) {

                String user =
                        rs.getString("username");

                String message =
                        rs.getString("message");

                String time =
                        rs.getTimestamp("created_at")
                                .toLocalDateTime()
                                .toLocalTime()
                                .toString()
                                .substring(0,5);

                send(
                        "[" + time + "] 💬 "
                                + user
                                + ": "
                                + message
                );
            }

            con.close();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ================= SEND =================

    void send(String msg) {
        out.println(msg);
    }
}