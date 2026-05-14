import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.io.*;
import java.net.*;
import java.util.*;
import java.util.List;

public class Server extends JFrame {
    private JPanel chatPanel;
    private JTextField inputField;
    private JScrollPane scrollPane;
    private JLabel status;

    // --- NEW COLOR PALETTE ---
    private final Color BG_DARK = new Color(18, 18, 18);      // Deep Black/Grey
    private final Color ACCENT_CYAN = new Color(0, 255, 195); // Neon Cyan
    private final Color SURFACE_LITE = new Color(30, 30, 30); // Slightly lighter grey
    private final Color TEXT_MAIN = new Color(240, 240, 240);
    private final Color SERVER_BUBBLE = new Color(45, 45, 45);
    private final Color CLIENT_BUBBLE = new Color(28, 28, 28);

    private static final List<ClientHandler> clients = Collections.synchronizedList(new ArrayList<>());

    public Server() {
        setTitle("◈ NEURAL SERVER CORE ◈");
        setSize(450, 650);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        getContentPane().setBackground(BG_DARK);
        setLayout(new BorderLayout());

        // Header Status Bar
        status = new JLabel("● SYSTEM INITIALIZING...", JLabel.LEFT);
        status.setOpaque(true);
        status.setBackground(BG_DARK);
        status.setForeground(ACCENT_CYAN);
        status.setFont(new Font("Monospaced", Font.BOLD, 13));
        status.setBorder(new EmptyBorder(15, 20, 15, 20));
        add(status, BorderLayout.NORTH);

        // Chat Display Area
        chatPanel = new JPanel();
        chatPanel.setLayout(new BoxLayout(chatPanel, BoxLayout.Y_AXIS));
        chatPanel.setBackground(BG_DARK);

        scrollPane = new JScrollPane(chatPanel);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.getVerticalScrollBar().setPreferredSize(new Dimension(8, 0));
        scrollPane.getVerticalScrollBar().setBackground(BG_DARK);
        add(scrollPane, BorderLayout.CENTER);

        // Bottom Input Area
        JPanel bottom = new JPanel(new BorderLayout(10, 0));
        bottom.setBackground(SURFACE_LITE);
        bottom.setBorder(new EmptyBorder(15, 15, 15, 15));

        inputField = new JTextField();
        inputField.setFont(new Font("SansSerif", Font.PLAIN, 14));
        inputField.setBackground(BG_DARK);
        inputField.setForeground(Color.WHITE);
        inputField.setCaretColor(ACCENT_CYAN);
        inputField.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(60, 60, 60), 1),
                new EmptyBorder(8, 10, 8, 10)));

        JButton sendBtn = new JButton("BROADCAST");
        sendBtn.setFocusPainted(false);
        sendBtn.setFont(new Font("SansSerif", Font.BOLD, 11));
        sendBtn.setBackground(ACCENT_CYAN);
        sendBtn.setForeground(Color.BLACK);
        sendBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        sendBtn.setBorder(new EmptyBorder(0, 20, 0, 20));

        bottom.add(inputField, BorderLayout.CENTER);
        bottom.add(sendBtn, BorderLayout.EAST);
        add(bottom, BorderLayout.SOUTH);

        // Events
        sendBtn.addActionListener(e -> serverBroadcast());
        inputField.addActionListener(e -> serverBroadcast());

        startServer();
    }

    private void startServer() {
        new Thread(() -> {
            int port = 20388;
            try (ServerSocket serverSocket = new ServerSocket(port)) {
                updateStatus("ONLINE");

                while (true) {
                    Socket socket = serverSocket.accept();
                    ClientHandler handler = new ClientHandler(socket);
                    clients.add(handler);
                    updateStatus("ONLINE");
                    new Thread(handler).start();
                }
            } catch (IOException e) {
                updateStatus("OFFLINE - ERROR");
            }
        }).start();
    }

    private void serverBroadcast() {
        String msg = inputField.getText().trim();
        if (msg.isEmpty()) return;

        broadcastMessage("[CORE-LOG]: " + msg, null);
        addMessage(msg, true);
        inputField.setText("");
    }

    public synchronized void broadcastMessage(String message, ClientHandler sender) {
        synchronized (clients) {
            for (ClientHandler client : clients) {
                if (client != sender) {
                    client.sendMessage(message);
                }
            }
        }
    }

    private void updateStatus(String text) {
        SwingUtilities.invokeLater(() ->
                status.setText("● STATUS: " + text + "  |  NODES ACTIVE: " + clients.size()));
    }

    private void addMessage(String text, boolean isServerMsg) {
        JPanel wrapper = new JPanel(new FlowLayout(isServerMsg ? FlowLayout.RIGHT : FlowLayout.LEFT));
        wrapper.setBackground(BG_DARK);
        wrapper.setMaximumSize(new Dimension(1000, 60)); // Prevents bubbles from stretching too tall

        JTextArea messageArea = new JTextArea(text);
        messageArea.setLineWrap(true);
        messageArea.setWrapStyleWord(true);
        messageArea.setEditable(false);
        messageArea.setFont(new Font("SansSerif", Font.PLAIN, 13));

        // Dynamic colors based on sender
        messageArea.setBackground(isServerMsg ? SERVER_BUBBLE : CLIENT_BUBBLE);
        messageArea.setForeground(isServerMsg ? ACCENT_CYAN : TEXT_MAIN);

        messageArea.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(isServerMsg ? ACCENT_CYAN : new Color(50, 50, 50), 1),
                new EmptyBorder(10, 12, 10, 12)));

        wrapper.add(messageArea);
        wrapper.setBorder(new EmptyBorder(2, 10, 2, 10));

        chatPanel.add(wrapper);
        chatPanel.revalidate();

        SwingUtilities.invokeLater(() -> {
            JScrollBar bar = scrollPane.getVerticalScrollBar();
            bar.setValue(bar.getMaximum());
        });
    }

    private class ClientHandler implements Runnable {
        private final Socket socket;
        private BufferedReader in;
        private BufferedWriter out;

        public ClientHandler(Socket socket) { this.socket = socket; }

        @Override
        public void run() {
            try {
                in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                out = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream()));

                String msg;
                while ((msg = in.readLine()) != null) {
                    final String received = msg;
                    SwingUtilities.invokeLater(() -> addMessage(received, false));
                    broadcastMessage(received, this);
                }
            } catch (IOException e) {
            } finally {
                clients.remove(this);
                updateStatus("ONLINE");
                try { socket.close(); } catch (IOException e) { }
            }
        }

        public void sendMessage(String message) {
            try {
                out.write(message);
                out.newLine();
                out.flush();
            } catch (IOException e) { }
        }
    }

    public static void main(String[] args) {
        try {
            // Set a cleaner Look and Feel for the window borders
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception e) { e.printStackTrace(); }

        SwingUtilities.invokeLater(() -> new Server().setVisible(true));
    }
}