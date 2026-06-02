

import java.sql.*;
import java.util.Scanner;
public class accounts{


   private   static  Connection connection;
   private static  Scanner scanner ;
   user us = new user(connection,scanner);

   public accounts(Connection connection, Scanner scanner){
       this.connection =connection;
       this.scanner =scanner;
   }
    public long  open_account(String email){
        if(!accountExists(email)) {
            String Querry = "Insert into accounts (full_name,email,security_pin,balance,account_Number) values(?,?,?,?,?)";
            System.out.println("enter full name..");
            String full_name = scanner.next();
            scanner.nextLine();
            String security_pin = createPin();
            System.out.println("enter the deposite the money..");
            double balance = scanner.nextDouble();
            scanner.nextLine();
            long accountNumber = createAccountNumber();
            System.out.println("your account number is " + accountNumber);
            try {
                PreparedStatement preparedStatement = connection.prepareStatement(Querry);
                preparedStatement.setString(1, full_name);
                preparedStatement.setString(2, email);
                preparedStatement.setString(3, security_pin);
                preparedStatement.setDouble(4, balance);
                preparedStatement.setLong(5, accountNumber);
                int rowsAffected = preparedStatement.executeUpdate();

                if (rowsAffected > 0) {
                    System.out.println("account creation successfull and your account number  is " + accountNumber);
                    return accountNumber;
                }
            } catch (SQLException e) {
                System.out.println(e.getMessage());


            }
        }
        else {
            throw new RuntimeException("email does not exixt");
        }
        throw new  RuntimeException("account creation failed");
    }


    public static String createPin(){
        System.out.println("enter the security pin ");
        String pin = scanner.next();
        scanner.nextLine();
        System.out.println("confirm the pin");
        String confirmPin =scanner.next();
        scanner.nextLine();
        if(!pin.equals(confirmPin)){
            System.out.println("re enter the pin");
            createPin();
        }
       return pin;
    }



    public static  long createAccountNumber(){
        try {
            String Query = "select account_number from accounts ORDER BY account_number DESC limit 1;";
            PreparedStatement preparedStatement = connection.prepareStatement(Query);
            ResultSet resultSet = preparedStatement.executeQuery();

             if(resultSet.next()){
                 long accountNumber =resultSet.getLong("account_number");
                 return accountNumber+1;
             }
             else {
                 return 1000001;
             }
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
        return 1000001 ;
    }

    public static long getAccountNumber(String email){


        String Query ="select account_number from accounts where email = ?";
        try {
            PreparedStatement preparedStatement = connection.prepareStatement(Query);
            preparedStatement.setString(1,email);
            ResultSet resultSet = preparedStatement.executeQuery();

            if(resultSet.next()){
                long account_number = resultSet.getLong("account_number");
                return account_number;
            }


        } catch (SQLException e) {
            System.out.println(e.getMessage());
            return 0;
        }
        throw new RuntimeException("Account number doesn't Exist");
    }


    public static  boolean accountExists(String email){
       String Query ="select account_number from accounts where email = ?";
         try{
             PreparedStatement preparedStatement = connection.prepareStatement(Query);
             preparedStatement.setString(1,email);
             ResultSet resultSet = preparedStatement.executeQuery();
             if(resultSet.next()){
                 System.out.println("email are already have a account..");
                 return true;
             }
             else{
                 System.out.println("email does not exists");
                 return false;
             }

         }catch (SQLException e){
             System.out.println(e.getMessage());
         }
         return false;
    }

}