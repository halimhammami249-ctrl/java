import java.net.*;
import java.util.concurrent.CopyOnWriteArrayList;

public class Server {

    static CopyOnWriteArrayList<ClientHandler> clients = new CopyOnWriteArrayList<>();
    static CopyOnWriteArrayList<String> users = new CopyOnWriteArrayList<>();

    public static void main(String[] args) throws Exception {

        ServerSocket serverSocket = new ServerSocket(5000);
        System.out.println("Server started on port 5000...");

        while (true) {

            Socket socket = serverSocket.accept();

            ClientHandler ch = new ClientHandler(socket);

            clients.add(ch);

            ch.start();
        }
    }

    // ================= BROADCAST =================
    static void broadcast(String msg) {
        for (ClientHandler c : clients) {
            c.send(msg);
        }
    }

    // ================= USERS UPDATE (IMPORTANT) =================
    static void updateUsers() {

        String list = String.join(",", users);

        for (ClientHandler c : clients) {
            c.send("/users " + list);
        }
    }
}