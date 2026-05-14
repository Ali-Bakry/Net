import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.io.*;
import java.net.*;
import java.text.SimpleDateFormat;
import java.util.Date;

public class Client extends JFrame {
    private JPanel chatPanel;
    private JTextField inputField;
    private BufferedWriter out;
    private String username;
    private JScrollPane scrollPane;
    private JLabel header;

    // --- CYBER-PURPLE PALETTE ---
    private final Color BG_VOID = new Color(12, 12, 14);       // Dark Obsidian
    private final Color ACCENT_PURPLE = new Color(187, 134, 252); // Electric Purple
    private final Color SURFACE = new Color(24, 24, 28);       // Elevated Surface
    private final Color TEXT_OFF_WHITE = new Color(220, 220, 225);
    private final Color USER_BUBBLE = new Color(40, 30, 55);    // Deep Purple Tint

    public Client() {
        // Styled Input Dialog
        UIManager.put("OptionPane.background", BG_VOID);
        UIManager.put("Panel.background", BG_VOID);
        UIManager.put("OptionPane.messageForeground", Color.WHITE);

        username = JOptionPane.showInputDialog(null, "Enter Neural Signature:", "IDENTITY AUTH", JOptionPane.PLAIN_MESSAGE);
        if (username == null || username.trim().isEmpty()) username = "Ghost_" + (int)(Math.random()*100);

        setTitle("◈ OPERATIVE: " + username + " ◈");
        setSize(450, 650);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        getContentPane().setBackground(BG_VOID);
        setLayout(new BorderLayout());

        // Header Status
        header = new JLabel("● INITIALIZING UPLINK...", JLabel.LEFT);
        header.setOpaque(true);
        header.setBackground(BG_VOID);
        header.setForeground(ACCENT_PURPLE);
        header.setFont(new Font("Monospaced", Font.BOLD, 13));
        header.setBorder(new EmptyBorder(15, 20, 15, 20));
        add(header, BorderLayout.NORTH);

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

        // Bottom Input Area
        JPanel bottom = new JPanel(new BorderLayout(12, 0));
        bottom.setBackground(SURFACE);
        bottom.setBorder(new EmptyBorder(15, 15, 15, 15));

        inputField = new JTextField();
        inputField.setFont(new Font("SansSerif", Font.PLAIN, 14));
        inputField.setBackground(BG_VOID);
        inputField.setForeground(Color.WHITE);
        inputField.setCaretColor(ACCENT_PURPLE);
        inputField.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(45, 45, 50), 1),
                new EmptyBorder(8, 12, 8, 12)));

        JButton sendBtn = new JButton("TRANSMIT");
        sendBtn.setFocusPainted(false);
        sendBtn.setFont(new Font("SansSerif", Font.BOLD, 11));
        sendBtn.setBackground(ACCENT_PURPLE);
        sendBtn.setForeground(Color.BLACK); // High contrast on purple
        sendBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        sendBtn.setBorder(new EmptyBorder(0, 15, 0, 15));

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
                SwingUtilities.invokeLater(() -> header.setText("● UPLINK ACTIVE // " + username.toUpperCase()));

                BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                out = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream()));

                String msg;
                while ((msg = in.readLine()) != null) {
                    final String receivedMsg = msg;
                    SwingUtilities.invokeLater(() -> addMessage(receivedMsg, false));
                }
            } catch (Exception e) {
                SwingUtilities.invokeLater(() -> {
                    header.setText("● UPLINK CRITICAL FAILURE");
                    header.setForeground(new Color(255, 60, 60));
                });
            }
        }).start();
    }

    private void sendMessage() {
        try {
            String msg = inputField.getText().trim();
            if (msg.isEmpty()) return;

            String formatted = "[" + username + "]: " + msg;
            out.write(formatted);
            out.newLine();
            out.flush();

            addMessage(msg, true);
            inputField.setText("");
        } catch (Exception e) {
            addMessage("Transmission error", false);
        }
    }

    private void addMessage(String text, boolean isUser) {
        JPanel wrapper = new JPanel(new FlowLayout(isUser ? FlowLayout.RIGHT : FlowLayout.LEFT));
        wrapper.setBackground(BG_VOID);
        wrapper.setMaximumSize(new Dimension(1000, 80));

        JPanel bubble = new JPanel();
        bubble.setLayout(new BoxLayout(bubble, BoxLayout.Y_AXIS));
        bubble.setBackground(isUser ? USER_BUBBLE : SURFACE);
        bubble.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(isUser ? ACCENT_PURPLE : new Color(50, 50, 55), 1),
                new EmptyBorder(8, 12, 8, 12)));

        JTextArea message = new JTextArea(text);
        message.setLineWrap(true);
        message.setWrapStyleWord(true);
        message.setEditable(false);
        message.setFont(new Font("SansSerif", Font.PLAIN, 13));
        message.setBackground(new Color(0,0,0,0)); // Transparent
        message.setForeground(isUser ? ACCENT_PURPLE : TEXT_OFF_WHITE);

        JLabel time = new JLabel(new SimpleDateFormat("HH:mm").format(new Date()));
        time.setFont(new Font("Monospaced", Font.PLAIN, 9));
        time.setForeground(Color.DARK_GRAY);
        time.setAlignmentX(isUser ? Component.RIGHT_ALIGNMENT : Component.LEFT_ALIGNMENT);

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
        SwingUtilities.invokeLater(() -> new Client().setVisible(true));
    }
}