import java.sql.*;

import java.util.Scanner;

public class HotelReservationSystem {
    private static final String url="jdbc:mysql://localhost:3306/hotel_db";
    private static final String username="root";
    private static final String password ="Admin@123";

    public static void main(String[] args) throws SQLException,ClassNotFoundException
    {

        try
        {
            Class.forName("com.mysql.cj.jdbc.Driver");
        }
        catch (ClassNotFoundException e)
        {
            System.out.println(e.getMessage());
        }

        try
        {
            Connection connection = DriverManager.getConnection(url,username,password);
            while (true)
            {
                System.out.println();
                System.out.println("Hotel Management System");
                Scanner scanner = new Scanner(System.in);
                System.out.println("1.New Reservation");
                System.out.println("2.View Reservation");
                System.out.println("3.Get Room NO");
                System.out.println("4.Update Reservation");
                System.out.println("5.Delete Reservation");
                System.out.println("0. Exit");
                System.out.println("Choose an option : ");
                System.out.println();
                int choice= scanner.nextInt();

                switch (choice)
                {
                    case 1:
                        reserveRoom(connection, scanner);
                        break;

                    case 2:
                        viewReservation(connection);
                        break;
                    case 3:
                        getRoomNumber(connection, scanner);
                        break;
                    case 4:
                        updateReservation(connection, scanner);
                        break;
                    case 5:
                        deleteReservation(connection, scanner);
                        break;
                    case 0:
                        exit();
                        scanner.close();
                        return;

                    default:
                        System.out.println("Enter a valid Choice!!!!");
                }


            }

        }
        catch (SQLException e) {
            System.out.println(e.getMessage());
        }
        catch (InterruptedException e)
        {
            throw new RuntimeException(e);
        }
    }

    public static void reserveRoom(Connection connection,Scanner scanner)
    {
        System.out.println("Enter Your Name : ");
        String guestName = scanner.next();
        scanner.nextLine();
        System.out.println("Enter Room Number : ");
        int roomNo = scanner.nextInt();
        System.out.println("Enter Your Contact Number : ");
        String contactNo = scanner.next();

        String sql = "INSERT INTO reservations (guest_name,room_no,contact_no) VALUES ( '"+guestName+"', "+roomNo+ ",'"+contactNo+"');";

        try(Statement statement= connection.createStatement()){
            int affectedrows=statement.executeUpdate(sql);
            if (affectedrows>0)
            {
                System.out.println("Reservation Sucessfull!!!!");
            }
            else
            {
                System.out.println("Reservation Failed!!!!");
            }
        }
        catch (SQLException e)
        {
            e.printStackTrace();
        }
    }

    public static void viewReservation(Connection connection)
    {
        String sql = "SELECT * FROM reservations;";
        try(Statement statement= connection.createStatement()) {
            ResultSet resultSet=statement.executeQuery(sql);

            System.out.println("Current Reservations : ");
            System.out.println("+----------------+-----------------+---------------+----------------+----------------------+");
            System.out.println("| Reservation Id |      Guest      |  Room Number  | Contact Number |   Reservation Date   |");
            System.out.println("+----------------+-----------------+---------------+----------------+----------------------+");

            while(resultSet.next())
            {
                int id = resultSet.getInt("reservation_id");
                String guestName= resultSet.getString("guest_name");
                int roomNo =resultSet.getInt("room_no");
                String contactNo =resultSet.getString("contact_no");
                String reservationDate=resultSet.getTimestamp("reservation_date").toString();

                System.out.printf("| %-14d | %-15s | %-13d | %-14s | %-19s| \n", id,guestName,roomNo,contactNo,reservationDate);

//                System.out.println("Reservation Id : "+ id);
//                System.out.println("Guest Name : " + guestName);
//                System.out.println("Room Number : " + roomNo);
//                System.out.println("Contact Number : " + contactNo);
//                System.out.println("Reservation Date : " + reservationDate);
            }
            System.out.println("+----------------+-----------------+---------------+----------------+----------------------+");

        }
        catch (SQLException e)
        {
            e.printStackTrace();
        }
    }
    public static void getRoomNumber(Connection connection,Scanner scanner)
    {
        System.out.println("Enter Reservation Id : ");
        int reservationId= scanner.nextInt();
        System.out.println("Enter Guest Name : ");
        String guestName= scanner.next();
        scanner.nextLine();

        String sql="SELECT room_no FROM reservations \n" +
                "WHERE reservation_id = "+reservationId +" AND \n" +
                "guest_name = '"+guestName+"';";

        try(Statement statement = connection.createStatement())
        {
            ResultSet resultSet=statement.executeQuery(sql);

            if(resultSet.next())
            {
                int roomNumber = resultSet.getInt("room_no");
                System.out.println("The room number for reservation id " + reservationId +" and geust "+guestName+" is : " +roomNumber);
            }
            else {
                System.out.println("Reservation Not found for reservation ID : "+reservationId +" and Guest " + guestName );
            }
        }
        catch (SQLException e)
        {
            e.printStackTrace();
        }
    }

    public static void updateReservation(Connection connection,Scanner scanner)
    {
        System.out.println("Enter Reservation Id For Update : ");
        int reservationId = scanner.nextInt();
        scanner.nextLine();

        if (!reservationExist(connection, reservationId)){
            System.out.println("Reservation not found for the Reservation ID : "+ reservationId);
            return;
        }

        System.out.println("Enter New Guest Name To Update : ");
        String newGuestName = scanner.nextLine();
        System.out.println("Enter New Room Number To Update : ");
        int newRoomNumber = scanner.nextInt();
        System.out.println("Enter New Contact Number To Update : ");
        String newContactNo = scanner.nextLine();
        scanner.nextLine();

        String sql = "UPDATE reservations SET guest_name ='"+newGuestName+"' ,"+
                "room_no ="+newRoomNumber+", "+
                "contact_no ='"+ newContactNo +"' " +
                "WHERE reservation_id ="+reservationId+" ;";

        try(Statement statement=connection.createStatement())
        {
            int affectedRows = statement.executeUpdate(sql);

            if (affectedRows>0)
            {
                System.out.println("Resrvation Update Sucessfull !!!");
            }
            else {
                System.out.println("Update Failed !!!!");
            }
        }
        catch (SQLException e) {
            e.printStackTrace();
        }


    }

    public static void deleteReservation(Connection connection,Scanner scanner)
    {
        System.out.println("Enter reservationId to delete Reservation : ");
        int reservationId = scanner.nextInt();
        scanner.nextLine();
        if (!reservationExist(connection, reservationId)){
            System.out.println("Reservation not found for the Reservation ID : "+ reservationId);
            return;
        }
        String sql="DELETE FROM reservations WHERE reservation_id = "+ reservationId +"; ";

        try(Statement statement= connection.createStatement())
        {
            int affectedRows = statement.executeUpdate(sql);
            if (affectedRows>0)
            {
                System.out.println("Reservation Deleted Successfully !!");
            }
            else
            {
                System.out.println("Deletion Failed !!!!");
            }
        }
        catch (SQLException e)
        {
            e.printStackTrace();
        }
    }


    private static boolean reservationExist(Connection connection,int reservationId)
    {
        try
        {
            String sql = "SELECT reservation_id FROM reservations WHERE reservation_id = "+reservationId+";";
            try(Statement statement = connection.createStatement())
            {
                ResultSet resultSet=statement.executeQuery(sql);
                return resultSet.next(); //returns True Or False
            }
        }catch (SQLException e)
        {
            e.printStackTrace();
            return false;
        }
    }

    public static void exit() throws InterruptedException
    {
        System.out.print("Exiting System");
        int i =5;
        while(i!=0)
        {
            System.out.print(".");
            Thread.sleep(500);
            i--;
        }

        System.out.println("\nThank You For Using Hotel Reservation System.....");

    }
}