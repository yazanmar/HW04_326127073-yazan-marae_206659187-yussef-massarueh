import java.net.*;
import java.io.*;
import java.util.ArrayList;

class ClientData {
    String name;
    String number;
    int totalItems;

    ClientData(String name, String number, int totalItems) {
        this.name = name;
        this.number = number;
        this.totalItems = totalItems;
    }
}

public class CentralServer {

    static ArrayList<ClientData> clients = new ArrayList<>();

    public static void main(String[] args) throws Exception {
        ServerSocket serverSocket = new ServerSocket(9999);
        System.out.println("Server started on port 9999...");

        while (true) {
            Socket clientSocket = serverSocket.accept();
            System.out.println("Client connected");
            new Handler(clientSocket).start();
        }
    }

    static class Handler extends Thread {
        private Socket socket;

        Handler(Socket socket) {
            this.socket = socket;
        }

        @Override
        public void run() {
            try {
                BufferedReader in = new BufferedReader(
                        new InputStreamReader(socket.getInputStream()));
                PrintWriter out = new PrintWriter(socket.getOutputStream(), true);

                String message;
                while ((message = in.readLine()) != null) {
                    if (message.equals("Disconnecting")) break;

                    String[] parts = message.split(";");
                    if (parts.length < 4 || parts[0].trim().isEmpty() || parts[1].trim().isEmpty()) {
                        out.println("200: Missing data");
                        continue;
                    }

                    String name = parts[0].trim();
                    String number = parts[1].trim();
                    int quantity;
                    try {
                        quantity = Integer.parseInt(parts[3].trim());
                    } catch (NumberFormatException e) {
                        out.println("202: Invalid quantity");
                        continue;
                    }

                    ClientData existing = null;
                    for (ClientData c : clients) {
                        if (c.name.equals(name) && c.number.equals(number)) {
                            existing = c;
                            break;
                        }
                    }

                    if (existing != null) {
                        existing.totalItems += quantity;
                        out.println("100: Updated total items to " + existing.totalItems);
                    } else {
                        clients.add(new ClientData(name, number, quantity));
                        out.println("100: Client added with " + quantity + " items");
                    }
                }

            } catch (Exception e) {
                e.printStackTrace();
            } finally {
                try { socket.close(); } catch (Exception ignored) {}
                System.out.println("Client disconnected");
            }
        }
    }
}
