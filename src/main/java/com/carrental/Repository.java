package com.carrental;

import java.sql.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;

public final class Repository {
    private Repository() { }

    public static User login(String email, String password) throws SQLException {
        String sql = "SELECT id,full_name,email,role,phone FROM users WHERE email=? AND password=?";
        try (Connection c=Database.connect(); PreparedStatement p=c.prepareStatement(sql)) {
            p.setString(1,email); p.setString(2,password); ResultSet r=p.executeQuery();
            return r.next() ? new User(r.getInt("id"),r.getString("full_name"),r.getString("email"),r.getString("role"),r.getString("phone")) : null;
        }
    }
    public static void register(String name,String email,String password,String phone) throws SQLException {
        try(Connection c=Database.connect(); PreparedStatement p=c.prepareStatement("INSERT INTO users(full_name,email,password,phone) VALUES(?,?,?,?)")) {
            p.setString(1,name);p.setString(2,email);p.setString(3,password);p.setString(4,phone);p.executeUpdate();
        }
    }
    public static List<Car> cars(boolean onlyAvailable) throws SQLException {
        List<Car> out=new ArrayList<>(); String sql="SELECT * FROM cars"+(onlyAvailable?" WHERE available=TRUE":"")+" ORDER BY brand,model";
        try(Connection c=Database.connect(); Statement s=c.createStatement(); ResultSet r=s.executeQuery(sql)) { while(r.next()) out.add(car(r)); } return out;
    }
    public static void saveCar(Car car) throws SQLException {
        boolean insert=car.id()==0; String sql=insert?"INSERT INTO cars(brand,model,registration_no,category,daily_rate,available) VALUES(?,?,?,?,?,?)":"UPDATE cars SET brand=?,model=?,registration_no=?,category=?,daily_rate=?,available=? WHERE id=?";
        try(Connection c=Database.connect(); PreparedStatement p=c.prepareStatement(sql)) { bindCar(p,car); if(!insert)p.setInt(7,car.id());p.executeUpdate(); }
    }
    public static void deleteCar(int id) throws SQLException { try(Connection c=Database.connect();PreparedStatement p=c.prepareStatement("DELETE FROM cars WHERE id=?")){p.setInt(1,id);p.executeUpdate();} }
    public static void book(User u, Car car, LocalDate pickup, LocalDate returned) throws SQLException {
        long days=Math.max(1,ChronoUnit.DAYS.between(pickup,returned));
        try(Connection c=Database.connect()) { c.setAutoCommit(false); try {
            try(PreparedStatement p=c.prepareStatement("INSERT INTO bookings(customer_id,car_id,pickup_date,return_date,total_amount) VALUES(?,?,?,?,?)")){p.setInt(1,u.id());p.setInt(2,car.id());p.setDate(3,java.sql.Date.valueOf(pickup));p.setDate(4,java.sql.Date.valueOf(returned));p.setDouble(5,days*car.rate());p.executeUpdate();}
            try(PreparedStatement p=c.prepareStatement("UPDATE cars SET available=FALSE WHERE id=?")){p.setInt(1,car.id());p.executeUpdate();} c.commit();
        } catch(SQLException e){c.rollback();throw e;} }
    }
    public static List<Object[]> bookings(Integer customerId) throws SQLException {
        List<Object[]> out=new ArrayList<>(); String sql="SELECT b.id,u.full_name,c.brand,c.model,c.registration_no,b.pickup_date,b.return_date,b.total_amount,b.status FROM bookings b JOIN users u ON u.id=b.customer_id JOIN cars c ON c.id=b.car_id"+(customerId==null?"":" WHERE b.customer_id=?")+" ORDER BY b.created_at DESC";
        try(Connection c=Database.connect();PreparedStatement p=c.prepareStatement(sql)){if(customerId!=null)p.setInt(1,customerId);ResultSet r=p.executeQuery();while(r.next())out.add(new Object[]{r.getInt(1),r.getString(2),r.getString(3)+" "+r.getString(4),r.getString(5),r.getDate(6),r.getDate(7),r.getDouble(8),r.getString(9)});}return out;
    }
    public static void cancel(int bookingId) throws SQLException { try(Connection c=Database.connect()){c.setAutoCommit(false);try{int car;try(PreparedStatement p=c.prepareStatement("SELECT car_id FROM bookings WHERE id=?")){p.setInt(1,bookingId);ResultSet r=p.executeQuery();if(!r.next())throw new SQLException("Booking not found");car=r.getInt(1);}try(PreparedStatement p=c.prepareStatement("UPDATE bookings SET status='CANCELLED' WHERE id=?")){p.setInt(1,bookingId);p.executeUpdate();}try(PreparedStatement p=c.prepareStatement("UPDATE cars SET available=TRUE WHERE id=?")){p.setInt(1,car);p.executeUpdate();}c.commit();}catch(SQLException e){c.rollback();throw e;}} }
    public static void complete(int bookingId) throws SQLException { try(Connection c=Database.connect()){c.setAutoCommit(false);try{int car;try(PreparedStatement p=c.prepareStatement("SELECT car_id FROM bookings WHERE id=?")){p.setInt(1,bookingId);ResultSet r=p.executeQuery();if(!r.next())throw new SQLException("Booking not found");car=r.getInt(1);}try(PreparedStatement p=c.prepareStatement("UPDATE bookings SET status='COMPLETED' WHERE id=?")){p.setInt(1,bookingId);p.executeUpdate();}try(PreparedStatement p=c.prepareStatement("UPDATE cars SET available=TRUE WHERE id=?")){p.setInt(1,car);p.executeUpdate();}c.commit();}catch(SQLException e){c.rollback();throw e;}} }
    private static Car car(ResultSet r)throws SQLException{return new Car(r.getInt("id"),r.getString("brand"),r.getString("model"),r.getString("registration_no"),r.getString("category"),r.getDouble("daily_rate"),r.getBoolean("available"));}
    private static void bindCar(PreparedStatement p,Car c)throws SQLException{p.setString(1,c.brand());p.setString(2,c.model());p.setString(3,c.registration());p.setString(4,c.category());p.setDouble(5,c.rate());p.setBoolean(6,c.available());}
}
