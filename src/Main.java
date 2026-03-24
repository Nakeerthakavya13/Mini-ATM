import javax.swing.*;
import java.awt.*;
import java.sql.*;

import com.itextpdf.text.Document;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.pdf.PdfWriter;

public class Main {

    static ATMService atmService = new ATMService();
    static User currentUser = null;
    static int attempts = 3;

    public static void main(String[] args) {

        JFrame frame = new JFrame("Mini ATM");
        frame.setSize(500, 500);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);

        CardLayout cardLayout = new CardLayout();
        JPanel mainPanel = new JPanel(cardLayout);

        // ---------------- LOGIN PANEL ----------------
        JPanel loginPanel = new JPanel(new GridBagLayout());
        loginPanel.setBackground(new Color(30,144,255));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10,10,10,10);

        JLabel title = new JLabel("ATM Login");
        title.setFont(new Font("Arial", Font.BOLD, 22));
        title.setForeground(Color.WHITE);

        JTextField accField = new JTextField(15);
        JPasswordField pinField = new JPasswordField(15);
        JButton loginBtn = new JButton("Login");

        gbc.gridx = 0; gbc.gridy = 0;
        loginPanel.add(title, gbc);

        gbc.gridy++;
        loginPanel.add(new JLabel("Account Number"), gbc);

        gbc.gridy++;
        loginPanel.add(accField, gbc);

        gbc.gridy++;
        loginPanel.add(new JLabel("PIN"), gbc);

        gbc.gridy++;
        loginPanel.add(pinField, gbc);

        gbc.gridy++;
        loginPanel.add(loginBtn, gbc);

        // ---------------- DASHBOARD PANEL ----------------
        JPanel dashPanel = new JPanel(new BorderLayout(10,10));
        dashPanel.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));

        JLabel dashTitle = new JLabel("ATM Dashboard", JLabel.CENTER);
        dashTitle.setFont(new Font("Arial", Font.BOLD, 20));

        // TOP PANEL
        JPanel topPanel = new JPanel(new FlowLayout());
        JTextField amountField = new JTextField(10);
        JButton depositBtn = new JButton("Deposit");
        JButton withdrawBtn = new JButton("Withdraw");

        topPanel.add(new JLabel("Amount:"));
        topPanel.add(amountField);
        topPanel.add(depositBtn);
        topPanel.add(withdrawBtn);

        // BUTTON PANEL
        JPanel btnPanel = new JPanel(new FlowLayout());
        JButton balanceBtn = new JButton("Balance");
        JButton historyBtn = new JButton("History");
        JButton pdfBtn = new JButton("Export PDF");
        JButton logoutBtn = new JButton("Logout");

        btnPanel.add(balanceBtn);
        btnPanel.add(historyBtn);
        btnPanel.add(pdfBtn);
        btnPanel.add(logoutBtn);

        // TABLE
        String[] columns = {"Type", "Amount", "Date"};
        JTable table = new JTable();
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setPreferredSize(new Dimension(450, 180));

        // BOTTOM PANEL (FIXED LAYOUT)
        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.add(btnPanel, BorderLayout.NORTH);
        bottomPanel.add(scrollPane, BorderLayout.CENTER);

        dashPanel.add(dashTitle, BorderLayout.NORTH);
        dashPanel.add(topPanel, BorderLayout.CENTER);
        dashPanel.add(bottomPanel, BorderLayout.SOUTH);

        mainPanel.add(loginPanel, "login");
        mainPanel.add(dashPanel, "dashboard");

        // ---------------- LOGIN ----------------
        loginBtn.addActionListener(e -> {
            currentUser = atmService.login(
                    accField.getText(),
                    new String(pinField.getPassword())
            );

            if (currentUser != null) {
                JOptionPane.showMessageDialog(frame, "Login Successful");
                cardLayout.show(mainPanel, "dashboard");
            } else {
                attempts--;
                JOptionPane.showMessageDialog(frame, "Attempts left: " + attempts);
                if (attempts == 0) System.exit(0);
            }
        });

        // ---------------- BALANCE ----------------
        balanceBtn.addActionListener(e ->
                JOptionPane.showMessageDialog(frame,
                        "Balance: ₹" + currentUser.getBalance())
        );

        // ---------------- DEPOSIT ----------------
        depositBtn.addActionListener(e -> {
            try {
                double amt = Double.parseDouble(amountField.getText());

                currentUser.deposit(amt);
                atmService.updateBalance(currentUser);
                atmService.addTransaction(currentUser.getAccountNumber(), "DEPOSIT", amt);

                Toolkit.getDefaultToolkit().beep();

                JOptionPane.showMessageDialog(frame,
                        "Deposit Successful!\n\n" +
                                "Amount: ₹" + amt + "\n" +
                                "Updated Balance: ₹" + currentUser.getBalance());

                amountField.setText("");

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(frame, "Enter valid amount!");
            }
        });

        // ---------------- WITHDRAW ----------------
        withdrawBtn.addActionListener(e -> {
            try {
                double amt = Double.parseDouble(amountField.getText());

                if (currentUser.withdraw(amt)) {
                    atmService.updateBalance(currentUser);
                    atmService.addTransaction(currentUser.getAccountNumber(), "WITHDRAW", amt);

                    Toolkit.getDefaultToolkit().beep();

                    JOptionPane.showMessageDialog(frame,
                            "Withdraw Successful!\n\n" +
                                    "Amount: ₹" + amt + "\n" +
                                    "Remaining Balance: ₹" + currentUser.getBalance());

                    amountField.setText("");

                } else {
                    JOptionPane.showMessageDialog(frame, "Insufficient Balance!");
                }

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(frame, "Enter valid amount!");
            }
        });

        // ---------------- HISTORY ----------------
        historyBtn.addActionListener(e -> {
            try {
                Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(
                        "SELECT type, amount, date FROM transactions WHERE account_no=?"
                );
                ps.setString(1, currentUser.getAccountNumber());

                ResultSet rs = ps.executeQuery();

                javax.swing.table.DefaultTableModel model =
                        new javax.swing.table.DefaultTableModel(columns,0);

                while (rs.next()) {
                    model.addRow(new Object[]{
                            rs.getString("type"),
                            rs.getDouble("amount"),
                            rs.getTimestamp("date")
                    });
                }

                table.setModel(model);

            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });

        // ---------------- PDF EXPORT ----------------
        pdfBtn.addActionListener(e -> {
            try {
                Document doc = new Document();
                PdfWriter.getInstance(doc, new java.io.FileOutputStream("transactions.pdf"));

                doc.open();
                doc.add(new Paragraph("ATM Transaction History\n\n"));

                for (int i = 0; i < table.getRowCount(); i++) {
                    doc.add(new Paragraph(
                            table.getValueAt(i,0) + " | " +
                                    table.getValueAt(i,1) + " | " +
                                    table.getValueAt(i,2)
                    ));
                }

                doc.close();

                JOptionPane.showMessageDialog(frame, "PDF Saved!");

            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });

        // ---------------- LOGOUT ----------------
        logoutBtn.addActionListener(e -> {
            currentUser = null;
            amountField.setText("");
            cardLayout.show(mainPanel, "login");
        });

        frame.add(mainPanel);
        frame.setVisible(true);
    }
}