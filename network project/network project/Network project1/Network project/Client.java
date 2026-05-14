import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.io.*;
import java.net.*;

public class Client extends JFrame {
    private JPanel chatPanel;
    private JTextField inputField;
    private BufferedWriter out;
    private JScrollPane scrollPane;
    private JLabel header;
    private String username;

    // --- NEURAL CLIENT COLOR PALETTE ---
    private final Color BG_DARK = new Color(18, 18, 18);      // Deep Black/Grey
    private final Color ACCENT_GREEN = new Color(50, 255, 126); // Neon Emerald
    private final Color SURFACE_LITE = new Color(30, 30, 30); // Slightly lighter grey
    private final Color TEXT_MAIN = new Color(240, 240, 240);
    private final Color USER_BUBBLE = new Color(34, 48, 38);   // Dark green tint
    private final Color OTHER_BUBBLE = new Color(45, 45, 45); // Neutral grey

    public Client() {
        // Initial setup remains similar but with UI tweaks
        UIManager.put("OptionPane.background", BG_DARK);
        UIManager.put("Panel.background", BG_DARK);

        username = JOptionPane.showInputDialog(this, "Enter your neural signature:", "AUTHENTICATION", JOptionPane.PLAIN_MESSAGE);
        if (username == null || username.trim().isEmpty()) username = "Node_" + (int)(Math.random()*1000);

        setTitle("◈ CLIENT NODE: " + username + " ◈");
        setSize(450, 650);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        getContentPane().setBackground(BG_DARK);
        setLayout(new BorderLayout());

        // Header Status
        header = new JLabel("● ESTABLISHING UPLINK...", JLabel.LEFT);
        header.setOpaque(true);
        header.setBackground(BG_DARK);
        header.setForeground(ACCENT_GREEN);
        header.setFont(new Font("Monospaced", Font.BOLD, 13));
        header.setBorder(new EmptyBorder(15, 20, 15, 20));
        add(header, BorderLayout.NORTH);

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
        inputField.setCaretColor(ACCENT_GREEN);
        inputField.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(60, 60, 60), 1),
                new EmptyBorder(8, 10, 8, 10)));

        JButton sendBtn = new JButton("SEND");
        sendBtn.setFocusPainted(false);
        sendBtn.setFont(new Font("SansSerif", Font.BOLD, 11));
        sendBtn.setBackground(ACCENT_GREEN);
        sendBtn.setForeground(Color.BLACK);
        sendBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        sendBtn.setBorder(new EmptyBorder(0, 20, 0, 20));

        bottom.add(inputField, BorderLayout.CENTER);
        bottom.add(sendBtn, BorderLayout.EAST);
        add(bottom, BorderLayout.SOUTH);

        sendBtn.addActionListener(e -> sendMessage());
        inputField.addActionListener(e -> sendMessage());

        connect();
    }

    private void connect() {
        new Thread(() -> {
            try {
                Socket socket = new Socket("localhost", 20388);
                header.setText("● UPLINK ACTIVE // " + username);

                BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                out = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream()));

                String msg;
                while ((msg = in.readLine()) != null) {
                    final String received = msg;
                    SwingUtilities.invokeLater(() -> addMessage(received, false));
                }
            } catch (IOException e) {
                header.setText("● UPLINK FAILED");
                header.setForeground(Color.RED);
                addMessage("Critical Error: Unable to reach server node.", false);
            }
        }).start();
    }

    private void sendMessage() {
        try {
            String text = inputField.getText().trim();
            if (text.isEmpty()) return;

            out.write("[" + username + "]: " + text);
            out.newLine();
            out.flush();

            addMessage(text, true);
            inputField.setText("");
        } catch (IOException e) {
            addMessage("Transmission failed.", false);
        }
    }

    private void addMessage(String text, boolean isUser) {
        // Wrapper for alignment
        JPanel wrapper = new JPanel(new FlowLayout(isUser ? FlowLayout.RIGHT : FlowLayout.LEFT));
        wrapper.setBackground(BG_DARK);
        wrapper.setMaximumSize(new Dimension(1000, 70));

        JTextArea messageArea = new JTextArea(text);
        messageArea.setLineWrap(true);
        messageArea.setWrapStyleWord(true);
        messageArea.setEditable(false);
        messageArea.setFont(new Font("SansSerif", Font.PLAIN, 13));

        // Colors based on who sent it
        messageArea.setBackground(isUser ? USER_BUBBLE : OTHER_BUBBLE);
        messageArea.setForeground(isUser ? ACCENT_GREEN : TEXT_MAIN);

        messageArea.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(isUser ? ACCENT_GREEN : new Color(55, 55, 55), 1),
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

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception e) {}
        SwingUtilities.invokeLater(() -> new Client().setVisible(true));
    }
}