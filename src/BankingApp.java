import java.sql.*;
import java.util.Scanner;

public class BankingApp {


    private static final String url ="jdbc:mysql://localhost:3306/banking_System";
    private  static final String username ="root";
    private static final String password ="Vm@?2004";

    private static Connection connection;
    private static Scanner scanner;

    public static   user user = new user(connection,scanner);
    public static accounts accounts = new accounts(connection, scanner);
    public static account_manager account_manager = new account_manager(connection, scanner);

    public static void main(String[] args)throws ClassNotFoundException,SQLException {





        try{
            Class.forName("com.mysql.cj.jdbc.Driver");
        }
        catch (ClassNotFoundException e) {
            System.out.println(e.getMessage());
        }
        try {
            connection = DriverManager.getConnection(url, username, password);
            scanner = new Scanner(System.in);


            user us = new user(connection, scanner);
            account_manager accountManager = new account_manager(connection, scanner);
            accounts Accounts = new accounts(connection, scanner);
            UserCourse userCourse = new UserCourse(connection,scanner);
            String email;
            long account_numeber;

            while (true) {
                System.out.println("  welcome to banking System ");
                System.out.println();
                System.out.println("  1      register");
                System.out.println("  2       login");
                System.out.println("  3       exit");
                System.out.println("Enter your choice");
                int number = scanner.nextInt();

                switch (number) {
                    case 1:
                        us.register();
                    case 2:
                        email = us.login();
                        if (email != null) {
                            System.out.println();
                            System.out.println("user logged in!!!!");
                            if (!Accounts.accountExists(email)) {
                                System.out.println();
                                System.out.println("1. open a new bank account");
                                System.out.println("2. exit");
                                if (scanner.nextInt() == 1) {
                                    account_numeber = Accounts.open_account(email);
                                    System.out.println("Account Created  successfully");
                                    System.out.println("your account Number  is :" + account_numeber);
                                } else {
                                    break;
                                }
                            }

                            account_numeber = Accounts.getAccountNumber(email);
                            System.out.println(email+"  "+account_numeber);
                            int choice2 = 0;
                            while (choice2 != 7) {
                                System.out.println();
                                System.out.println("1.Debit money");
                                System.out.println("2.credit money");
                                System.out.println("3.transfer Money");
                                System.out.println("4.check balance");
                                System.out.println("5. Enroll in course");
                                System.out.println("6. View enrolled course");
                                System.out.println("7.log out");
                                System.out.println("Enter your choice:");
                                choice2 = scanner.nextInt();
                                switch (choice2) {
                                    case 1:
                                        account_manager.debitMoney(account_numeber);
                                        break;
                                    case 2:
                                        account_manager.credit_money(account_numeber);
                                        break;
                                    case 3:
                                        account_manager.transferMoney(account_numeber);
                                        break;
                                    case 4:
                                        account_manager.checkBalance(account_numeber);
                                        break;
                                    case 5:
                                        userCourse.showUserCourse(email);
                                        break;
                                    case 6:
                                        userCourse.enrollCourse(email);
                                        break;
                                    case 7:
                                        break;
                                    default:
                                        System.out.println("enter valid choice");
                                        break;
                                }


                            }
                        } else {
                            System.out.println("Incorrect email or password");
                        }

                    case 3:
                        System.out.println("Thank you for using Banking System");
                        System.out.println("exiting system");
                        return;
                    default:
                        System.out.println("Enter valid choice");
                        break;
                }

            }


        }

        catch (SQLException e){
            System.out.println(e.getMessage());
        }

    }
}
