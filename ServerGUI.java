import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.net.*;
import java.util.*;

public class ServerGUI extends JFrame {

    private JTextArea logArea;
    private ServerSocket serverSocket;
    private final Set<PrintWriter> clientOutputs = Collections.synchronizedSet(new HashSet<>());

    public ServerGUI(int port) {
        setTitle("Simple Chat Server");
        setSize(400, 400);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        logArea = new JTextArea();
        logArea.setEditable(false);
        add(new JScrollPane(logArea), BorderLayout.CENTER);

        setVisible(true);

        new Thread(() -> startServer(port)).start();
    }

    private void startServer(int port) {
        try {
            serverSocket = new ServerSocket(port);
            log("Server running on port " + port);

            while (true) {
                Socket socket = serverSocket.accept();
                InetAddress addr = socket.getInetAddress();

                log("Client connected: " + addr.getHostAddress());
                new ClientHandler(socket).start();
            }

        } catch (IOException e) {
            log("Server error: " + e.getMessage());
        }
    }

    private void log(String msg) {
        SwingUtilities.invokeLater(() -> logArea.append(msg + "\n"));
        System.out.println(msg);
    }

    private void broadcast(String msg) {
        synchronized (clientOutputs) {
            for (PrintWriter pw : clientOutputs) {
                pw.println(msg);
            }
        }
        log("Broadcast: " + msg);
    }

    private class ClientHandler extends Thread {
        private Socket socket;
        private BufferedReader in;
        private PrintWriter out;

        ClientHandler(Socket socket) {
            this.socket = socket;
        }

        public void run() {
            try {
                in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                out = new PrintWriter(socket.getOutputStream(), true);

                clientOutputs.add(out);

                String message;
                while ((message = in.readLine()) != null) {
                    broadcast("Client says: " + message);
                }

            } catch (IOException e) {
                log("Client disconnected.");
            }
        }
    }

    public static void main(String[] args) {
        new ServerGUI(5000);
    }
}