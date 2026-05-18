import java.io.*;
import java.net.*;

public class Client {

    private Socket socket;
    private BufferedReader in;
    private PrintWriter out;

    public Client(String username) throws Exception {

        socket = new Socket("localhost", 5000);

        in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        out = new PrintWriter(socket.getOutputStream(), true);

        // ================= LOGIN (ONLY ONCE) =================
        out.println(username);

        // ================= LISTENER THREAD =================
        Thread listener = new Thread(() -> {
            try {
                String msg;

                while ((msg = in.readLine()) != null) {

                    // safety check
                    if (msg.trim().isEmpty()) continue;

                    ChatReceiver.receive(msg);
                }

            } catch (Exception e) {
                System.out.println("❌ Disconnected from server");
            }
        });

        listener.setDaemon(true);
        listener.start();
    }

    // ================= SEND MESSAGE =================
    public void send(String msg) {
        if (out != null) {
            out.println(msg);
        }
    }

    // optional future use (good practice)
    public void close() {
        try {
            if (socket != null) socket.close();
        } catch (Exception ignored) {}
    }
}