

import java.sql.*;
import java.util.Scanner;
public class user {


    private static final String url ="jdbc:mysql://localhost:3306/banking_System";
    private  static final String username ="root";
    private static final String password ="Vm@?2004";

   private static Connection connection;
   private static Scanner scanner;

    public user(Connection connection , Scanner scanner ) {
        this.connection =connection;
        this.scanner = new Scanner(System.in);
    }

    public static String login(){
        System.out.println("enter the email...");
        String email = scanner.next();
        scanner.nextLine();
        System.out.println("enter the password...");
        String user_password =scanner.next();

         if (!existeduser(email)){
             System.out.println("invalid email....");
             int num;
             System.out.println("1. Re-try to login....");
             System.out.println("2. exit");
             num =scanner.nextInt();
             switch (num){
                 case 1:
                     login();
                 case 2:
                     break;
             }

         }

         String Query = "select * from user";
         try{
             Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(Query);
             while (resultSet.next()){
                 String Email = resultSet.getString("email");
                 String password =resultSet.getString("password");
                 if (Email.equals(email) && password.equals(user_password)){
                     System.out.println("login successfully...");
                     return Email;
                 }

             }

         } catch (SQLException e) {
             throw new RuntimeException(e);
         }catch (RuntimeException e) {
             e.printStackTrace();
             throw new RuntimeException(e);
         }

        return login();
    }





    public static String register(){
        String Query = "Insert into user (full_name,email,password) values(?,?,?)";
        Scanner sc = new Scanner(System.in);
        System.out.println("enter the email...");
        String email = sc.next();
        sc.nextLine();

        if(existeduser(email)){
            System.out.println("plzz try another email...");
            register();
        }

        System.out.println("enter the full name....");
        String full_name = sc.next();
        sc.nextLine();
        System.out.println("enter the password...");
        String id_password = sc.next();
        sc.nextLine();


        try {

            PreparedStatement preparedStatement = connection.prepareStatement(Query);
            preparedStatement.setString(1, full_name);
            preparedStatement.setString(2, email);
            preparedStatement.setString(3, id_password);
            int rowsaffected = preparedStatement.executeUpdate();

            if(rowsaffected>0){
                System.out.println("account register successfully...");
                 return email;
            }
        }
        catch (SQLException e){
            System.out.println(e.getMessage());
        }
        return null;
    }


    public static boolean  existeduser(String email){
        String Query="Select email from user; ";

        try{
            connection = DriverManager.getConnection(url,username,password);
            Statement statement = connection.createStatement();
            ResultSet resultSet = statement.executeQuery(Query);
               while(resultSet.next()){
                   String  Email = resultSet.getString("email");
                   if(Email.equalsIgnoreCase(email)){

                       System.out.println("user are already exist in this system....");
                       return true;
                   }
               }

        } catch (SQLException e) {

            System.out.println(e.getMessage());
        }
        return false;
    }

}