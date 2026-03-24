import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.HashMap;

public class ATMGUI extends JFrame implements ActionListener {

    private HashMap<String, Double> accounts = new HashMap<>();
    private String currentUser = "";

    JTextField userField;
    JPasswordField passField;
    JTextArea screen;

    JButton loginBtn, createBtn, depositBtn, withdrawBtn, balanceBtn;

    public ATMGUI() {
        setTitle("Mini ATM System");
        setSize(400, 500);
        setLayout(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JLabel title = new JLabel("ATM MACHINE");
        title.setBounds(130, 10, 200, 30);
        title.setFont(new Font("Arial", Font.BOLD, 18));
        add(title);

        userField = new JTextField();
        userField.setBounds(100, 60, 200, 30);
        add(userField);

        passField = new JPasswordField();
        passField.setBounds(100, 100, 200, 30);
        add(passField);

        loginBtn = new JButton("Login");
        loginBtn.setBounds(50, 150, 120, 30);
        add(loginBtn);

        createBtn = new JButton("Create Account");
        createBtn.setBounds(200, 150, 150, 30);
        add(createBtn);

        screen = new JTextArea();
        screen.setBounds(50, 200, 300, 80);
        add(screen);

        depositBtn = new JButton("Deposit");
        depositBtn.setBounds(50, 300, 120, 30);
        add(depositBtn);

        withdrawBtn = new JButton("Withdraw");
        withdrawBtn.setBounds(200, 300, 120, 30);
        add(withdrawBtn);

        balanceBtn = new JButton("Check Balance");
        balanceBtn.setBounds(100, 350, 150, 30);
        add(balanceBtn);

        // Add action listeners
        loginBtn.addActionListener(this);
        createBtn.addActionListener(this);
        depositBtn.addActionListener(this);
        withdrawBtn.addActionListener(this);
        balanceBtn.addActionListener(this);

        setVisible(true);
    }

    public void actionPerformed(ActionEvent e) {
        String user = userField.getText();

        if (e.getSource() == createBtn) {
            accounts.put(user, 0.0);
            screen.setText("Account Created!");
        }

        if (e.getSource() == loginBtn) {
            if (accounts.containsKey(user)) {
                currentUser = user;
                screen.setText("Login Successful!");
            } else {
                screen.setText("User Not Found!");
            }
        }

        if (e.getSource() == depositBtn) {
            String amt = JOptionPane.showInputDialog("Enter amount:");
            double amount = Double.parseDouble(amt);
            accounts.put(currentUser, accounts.get(currentUser) + amount);
            screen.setText("Deposited: " + amount);
        }

        if (e.getSource() == withdrawBtn) {
            String amt = JOptionPane.showInputDialog("Enter amount:");
            double amount = Double.parseDouble(amt);

            double bal = accounts.get(currentUser);

            if (amount <= bal) {
                accounts.put(currentUser, bal - amount);
                screen.setText("Withdrawn: " + amount);
            } else {
                screen.setText("Insufficient Balance!");
            }
        }

        if (e.getSource() == balanceBtn) {
            screen.setText("Balance: " + accounts.get(currentUser));
        }
    }
}