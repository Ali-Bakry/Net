import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.io.*;
import java.net.*;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.List;

public class Server extends JFrame {
    private JPanel chatPanel;
    private JTextField inputField;
    private JScrollPane scrollPane;
    private JLabel status;

    // --- CYBER-RED PALETTE ---
    private final Color BG_VOID = new Color(12, 12, 14);      // Darker Obsidian
    private final Color ACCENT_RED = new Color(255, 60, 60);  // Warning Red
    private final Color SURFACE = new Color(24, 24, 28);      // Elevated Surface
    private final Color TEXT_OFF_WHITE = new Color(220, 220, 225);

    private static List<BufferedWriter> clientWriters = Collections.synchronizedList(new ArrayList<>());

    public Server() {
        setTitle("◈ NEURAL OVERLORD ◈");
        setSize(450, 650);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        getContentPane().setBackground(BG_VOID);
        setLayout(new BorderLayout());

        // Header
        status = new JLabel("● INITIALIZING CORE...", JLabel.LEFT);
        status.setOpaque(true);
        status.setBackground(BG_VOID);
        status.setForeground(ACCENT_RED);
        status.setFont(new Font("Monospaced", Font.BOLD, 13));
        status.setBorder(new EmptyBorder(15, 20, 15, 20));
        add(status, BorderLayout.NORTH);

        // Chat Display Area
        chatPanel = new JPanel();
        chatPanel.setLayout(new BoxLayout(chatPanel, BoxLayout.Y_AXIS));
        chatPanel.setBackground(BG_VOID);

        scrollPane = new JScrollPane(chatPanel);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.getVerticalScrollBar().setPreferredSize(new Dimension(8, 0));
        scrollPane.getVerticalScrollBar().setBackground(BG_VOID);
        add(scrollPane, BorderLayout.CENTER);

        // Input Area
        JPanel bottom = new JPanel(new BorderLayout(12, 0));
        bottom.setBackground(SURFACE);
        bottom.setBorder(new EmptyBorder(15, 15, 15, 15));

        inputField = new JTextField();
        inputField.setFont(new Font("SansSerif", Font.PLAIN, 14));
        inputField.setBackground(BG_VOID);
        inputField.setForeground(Color.WHITE);
        inputField.setCaretColor(ACCENT_RED);
        inputField.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(45, 45, 50), 1),
                new EmptyBorder(8, 12, 8, 12)));

        JButton sendBtn = new JButton("BROADCAST");
        sendBtn.setFocusPainted(false);
        sendBtn.setFont(new Font("SansSerif", Font.BOLD, 11));
        sendBtn.setBackground(ACCENT_RED);
        sendBtn.setForeground(Color.WHITE);
        sendBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        sendBtn.setBorder(new EmptyBorder(0, 15, 0, 15));

        bottom.add(inputField, BorderLayout.CENTER);
        bottom.add(sendBtn, BorderLayout.EAST);
        add(bottom, BorderLayout.SOUTH);

        // Listeners
        sendBtn.addActionListener(e -> broadcastMessage("[SERVER]: " + inputField.getText(), true));
        inputField.addActionListener(e -> broadcastMessage("[SERVER]: " + inputField.getText(), true));

        startServer();
    }

    private void startServer() {
        new Thread(() -> {
            try (ServerSocket serverSocket = new ServerSocket(20388)) {
                updateStatus("LISTENING ON 20402");
                while (true) {
                    Socket socket = serverSocket.accept();
                    new Thread(new ClientHandler(socket)).start();
                }
            } catch (Exception e) {
                updateStatus("CORE ERROR");
            }
        }).start();
    }

    private class ClientHandler implements Runnable {
        private Socket socket;
        private BufferedWriter writer;

        public ClientHandler(Socket socket) { this.socket = socket; }

        @Override
        public void run() {
            try {
                BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                writer = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream()));

                clientWriters.add(writer);
                updateStatus("NODES ACTIVE: " + clientWriters.size());

                String msg;
                while ((msg = in.readLine()) != null) {
                    final String receivedMsg = msg;
                    SwingUtilities.invokeLater(() -> addMessage(receivedMsg, false));
                    broadcastToOthers(receivedMsg, writer);
                }
            } catch (Exception e) {
                // Connection lost
            } finally {
                clientWriters.remove(writer);
                updateStatus("NODES ACTIVE: " + clientWriters.size());
            }
        }
    }

    private void broadcastMessage(String msg, boolean fromServer) {
        if (inputField.getText().isEmpty() && fromServer) return;

        synchronized (clientWriters) {
            for (BufferedWriter writer : clientWriters) {
                try {
                    writer.write(msg);
                    writer.newLine();
                    writer.flush();
                } catch (Exception e) { }
            }
        }
        if (fromServer) {
            addMessage(inputField.getText(), true);
            inputField.setText("");
        }
    }

    private void broadcastToOthers(String msg, BufferedWriter currentWriter) {
        synchronized (clientWriters) {
            for (BufferedWriter writer : clientWriters) {
                if (writer != currentWriter) {
                    try {
                        writer.write(msg);
                        writer.newLine();
                        writer.flush();
                    } catch (Exception e) { }
                }
            }
        }
    }

    private void updateStatus(String text) {
        SwingUtilities.invokeLater(() -> status.setText("● STATUS: " + text));
    }

    private void addMessage(String text, boolean isServer) {
        JPanel wrapper = new JPanel(new FlowLayout(isServer ? FlowLayout.RIGHT : FlowLayout.LEFT));
        wrapper.setBackground(BG_VOID);
        wrapper.setMaximumSize(new Dimension(1000, 80));

        JPanel bubble = new JPanel();
        bubble.setLayout(new BoxLayout(bubble, BoxLayout.Y_AXIS));
        bubble.setBackground(isServer ? new Color(40, 20, 20) : SURFACE);
        bubble.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(isServer ? ACCENT_RED : new Color(50, 50, 55), 1),
                new EmptyBorder(8, 12, 8, 12)));

        JTextArea message = new JTextArea(text);
        message.setLineWrap(true);
        message.setWrapStyleWord(true);
        message.setEditable(false);
        message.setFont(new Font("SansSerif", Font.PLAIN, 13));
        message.setBackground(new Color(0,0,0,0)); // Transparent to show bubble color
        message.setForeground(isServer ? ACCENT_RED : TEXT_OFF_WHITE);

        JLabel time = new JLabel(new SimpleDateFormat("HH:mm").format(new Date()));
        time.setFont(new Font("Monospaced", Font.PLAIN, 9));
        time.setForeground(isServer ? new Color(150, 50, 50) : Color.DARK_GRAY);
        time.setAlignmentX(isServer ? Component.RIGHT_ALIGNMENT : Component.LEFT_ALIGNMENT);

        bubble.add(message);
        bubble.add(Box.createVerticalStrut(4));
        bubble.add(time);

        wrapper.add(bubble);
        wrapper.setBorder(new EmptyBorder(4, 10, 4, 10));

        chatPanel.add(wrapper);
        chatPanel.revalidate();

        SwingUtilities.invokeLater(() -> {
            JScrollBar bar = scrollPane.getVerticalScrollBar();
            bar.setValue(bar.getMaximum());
        });
    }

    public static void main(String[] args) {
        try { UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName()); } catch (Exception e) {}
        SwingUtilities.invokeLater(() -> new Server().setVisible(true));
    }
}