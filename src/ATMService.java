import java.sql.*;

public class ATMService {

    public User login(String accNo, String pin) {
        try {
            Connection con = DBConnection.getConnection();

            PreparedStatement ps = con.prepareStatement(
                    "SELECT * FROM users WHERE account_no=? AND pin=?"
            );

            ps.setString(1, accNo);
            ps.setString(2, pin);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return new User(
                        rs.getString("account_no"),
                        rs.getString("pin"),
                        rs.getDouble("balance")
                );
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public void updateBalance(User user) {
        try {
            Connection con = DBConnection.getConnection();

            PreparedStatement ps = con.prepareStatement(
                    "UPDATE users SET balance=? WHERE account_no=?"
            );

            ps.setDouble(1, user.getBalance());
            ps.setString(2, user.getAccountNumber());

            ps.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void addTransaction(String accNo, String type, double amount) {
        try {
            Connection con = DBConnection.getConnection();

            PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO transactions(account_no,type,amount) VALUES(?,?,?)"
            );

            ps.setString(1, accNo);
            ps.setString(2, type);
            ps.setDouble(3, amount);

            ps.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}