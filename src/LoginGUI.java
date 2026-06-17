import com.formdev.flatlaf.FlatDarkLaf;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import javax.imageio.ImageIO;
import java.io.File;
import java.io.IOException;

public class LoginGUI extends JFrame implements ActionListener {

    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JButton btnLogin;
    private JLabel lblMessage;
    private Image backgroundImage;  // ← new field for the image

    public LoginGUI() {
        FlatDarkLaf.setup();

        setTitle("Electricity Bill System - Login");
        setSize(500, 400);
        setMinimumSize(new Dimension(480, 380));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        // Load background image (change path to your file)
        try {
            // Option 1: From project folder (recommended for simple projects)
            backgroundImage = ImageIO.read(new File("D:\\java\\coursework\\src\\login-bg.jpg"));  // ← your image name here

            // Option 2: If in images/ subfolder
            // backgroundImage = ImageIO.read(new File("images/login-bg.jpg"));

            // Option 3: From resources (if using JAR/export)
            // backgroundImage = ImageIO.read(getClass().getResource("/login-bg.jpg"));
        } catch (IOException e) {
            System.err.println("Background image not found: " + e.getMessage());
            backgroundImage = null;  // fallback to no image
        }

        // Main panel with background image
        JPanel mainPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (backgroundImage != null) {
                    // Draw scaled image to fill panel (keeps aspect ratio somewhat)
                    Graphics2D g2d = (Graphics2D) g.create();
                    g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                    g2d.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
                    g2d.dispose();
                } else {
                    // Fallback gradient if image fails
                    GradientPaint gp = new GradientPaint(0, 0, new Color(30, 30, 45), 0, getHeight(), new Color(20, 20, 35));
                    ((Graphics2D) g).setPaint(gp);
                    g.fillRect(0, 0, getWidth(), getHeight());
                }
            }
        };
        mainPanel.setLayout(new BorderLayout(20, 20));
        mainPanel.setBorder(new EmptyBorder(40, 60, 40, 60));
        setContentPane(mainPanel);

        // Header
        JPanel headerPanel = new JPanel();
        headerPanel.setOpaque(false);
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));

        JLabel lblWelcome = new JLabel("Welcome Back", JLabel.CENTER);
        lblWelcome.setFont(new Font("Segoe UI", Font.BOLD, 32));
        lblWelcome.setForeground(new Color(200, 183, 0));

        JLabel lblSubtitle = new JLabel("Sign in to manage electricity bills", JLabel.CENTER);
        lblSubtitle.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        lblSubtitle.setForeground(new Color(255, 255, 255, 255));

        headerPanel.add(lblWelcome);
        headerPanel.add(Box.createVerticalStrut(8));
        headerPanel.add(lblSubtitle);
        headerPanel.add(Box.createVerticalStrut(30));

        mainPanel.add(headerPanel, BorderLayout.NORTH);

        // Form (same as before, but ensure fields have semi-transparent bg if needed)
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setOpaque(false);  // important: transparent so bg image shows through
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(12, 0, 12, 0);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;
        gbc.weightx = 1.0;

        // Username label & field
        JLabel lblUser = new JLabel("Username");
        lblUser.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        lblUser.setForeground(Color.WHITE);
        gbc.gridy = 0;
        formPanel.add(lblUser, gbc);

        txtUsername = new JTextField();
        styleTextField(txtUsername);
        gbc.gridy = 1;
        formPanel.add(txtUsername, gbc);

        // Password
        JLabel lblPass = new JLabel("Password");
        lblPass.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        lblPass.setForeground(Color.WHITE);
        gbc.gridy = 2;
        formPanel.add(lblPass, gbc);

        txtPassword = new JPasswordField();
        styleTextField(txtPassword);
        gbc.gridy = 3;
        formPanel.add(txtPassword, gbc);

        lblMessage = new JLabel("", JLabel.CENTER);
        lblMessage.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblMessage.setForeground(new Color(255, 100, 100));
        gbc.gridy = 4;
        gbc.insets = new Insets(10, 0, 20, 0);
        formPanel.add(lblMessage, gbc);

        btnLogin = new JButton("Login  →");
        btnLogin.setFont(new Font("Segoe UI", Font.BOLD, 18));
        btnLogin.setBackground(new Color(0, 150, 136));
        btnLogin.setForeground(Color.WHITE);
        btnLogin.setFocusPainted(false);
        btnLogin.setBorderPainted(false);
        btnLogin.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnLogin.setPreferredSize(new Dimension(300, 50));
        btnLogin.addActionListener(this);
        gbc.gridy = 5;
        gbc.insets = new Insets(10, 0, 0, 0);
        formPanel.add(btnLogin, gbc);

        mainPanel.add(formPanel, BorderLayout.CENTER);

        txtPassword.addActionListener(e -> btnLogin.doClick());
        txtUsername.addActionListener(e -> txtPassword.requestFocusInWindow());

        setVisible(true);
    }

    // Helper to style text fields (semi-transparent bg for better visibility over image)
    private void styleTextField(JTextField field) {
        field.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        field.setPreferredSize(new Dimension(300, 45));
        field.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        field.setBackground(new Color(40, 40, 60, 180));  // semi-transparent dark
        field.setForeground(Color.WHITE);
        field.setCaretColor(Color.WHITE);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        // (your existing login logic remains unchanged)
        if (e.getSource() == btnLogin) {
            String username = txtUsername.getText().trim();
            String password = new String(txtPassword.getPassword()).trim();

            if (username.isEmpty() || password.isEmpty()) {
                lblMessage.setText("Please fill in both fields");
                lblMessage.setForeground(new Color(255, 180, 100));
                return;
            }

            lblMessage.setText("");

            try (Connection con = DBConnection.getConnection()) {
                String sql = "SELECT * FROM users WHERE username = ? AND password = ?";
                PreparedStatement pst = con.prepareStatement(sql);
                pst.setString(1, username);
                pst.setString(2, password);

                ResultSet rs = pst.executeQuery();

                if (rs.next()) {
                    lblMessage.setForeground(new Color(100, 255, 180));
                    lblMessage.setText("Login successful! Redirecting...");
                    JOptionPane.showMessageDialog(this, "Login Successful!", "Welcome", JOptionPane.INFORMATION_MESSAGE);
                    dispose();
                    new ElectricityBillGUI();
                } else {
                    lblMessage.setForeground(new Color(255, 100, 100));
                    lblMessage.setText("Invalid username or password");
                }

            } catch (Exception ex) {
                lblMessage.setForeground(new Color(255, 100, 100));
                lblMessage.setText("Database error: " + ex.getMessage());
                ex.printStackTrace();
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(LoginGUI::new);
    }
}