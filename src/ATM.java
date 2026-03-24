import java.util.HashMap;
import java.util.Scanner;

public class ATM {
    HashMap<String, Account> accounts = new HashMap<>();
    Scanner sc = new Scanner(System.in);

    public void start() {
        while (true) {
            System.out.println("\n1. Create Account");
            System.out.println("2. Login");
            System.out.println("3. Exit");

            int choice = sc.nextInt();

            if (choice == 1) createAccount();
            else if (choice == 2) login();
            else break;
        }
    }

    void createAccount() {
        System.out.print("Enter username: ");
        String u = sc.next();
        System.out.print("Enter password: ");
        String p = sc.next();

        accounts.put(u, new Account(u, p));
        System.out.println("Account Created!");
    }

    void login() {
        System.out.print("Username: ");
        String u = sc.next();
        System.out.print("Password: ");
        String p = sc.next();

        Account acc = accounts.get(u);

        if (acc != null && acc.checkPassword(p)) {
            System.out.println("Login Success!");
            menu(acc);
        } else {
            System.out.println("Invalid!");
        }
    }

    void menu(Account acc) {
        while (true) {
            System.out.println("\n1. Balance\n2. Deposit\n3. Withdraw\n4. Logout");

            int ch = sc.nextInt();

            switch (ch) {
                case 1:
                    System.out.println("Balance: " + acc.getBalance());
                    break;
                case 2:
                    System.out.print("Amount: ");
                    acc.deposit(sc.nextDouble());
                    break;
                case 3:
                    System.out.print("Amount: ");
                    acc.withdraw(sc.nextDouble());
                    break;
                case 4:
                    return;
            }
        }
    }
}