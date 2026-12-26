package dao;

import config.DatabaseConnection;
import model.Customer;
import model.Order;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CustomerDao {
    private final DatabaseConnection databaseConnection;

    public CustomerDao(DatabaseConnection databaseConnection) {
        this.databaseConnection = databaseConnection;
    }

    public List<Customer> showAllCustomers() throws SQLException {
        String Query="Select * from customers ";
        List<Customer> customers=new ArrayList<>();
        Connection connection= databaseConnection.getConnection();
        try(Statement st=connection.prepareStatement(Query);
            ResultSet rs=st.executeQuery(Query)){
            while(rs.next()){
                customers.add(mapRow(rs));
            }

        }
        return customers;

    }
    public Customer  findCustomerById(int id) throws SQLException{
        String Query="select * from customers where id=?";
        Connection connection= databaseConnection.getConnection();
        try(PreparedStatement ps=connection.prepareStatement(Query)){
            ps.setInt(1,id);
            try(ResultSet rs= ps.executeQuery()){
                if(!rs.next()){
                    return mapRow(rs);
                }
            }
        }
        return null;
    }
    public void addCustomer(Customer cr) throws SQLException {
        String Query="insert into customers(name,phone) values (?,?)";
        Connection connection= databaseConnection.getConnection();
        try(PreparedStatement ps=connection.prepareStatement(Query)){
            ps.setString(1,cr.getName());
            ps.setString(2,cr.getPhoneNumber());
            ps.executeUpdate();
        }
    }
    public void removeCustomer(Customer cr) throws SQLException{
        String Query="delete from products where phone=?";
        Connection connection= databaseConnection.getConnection();
        try(PreparedStatement ps=connection.prepareStatement(Query)){
            ps.setString(1,cr.getPhoneNumber());
            ps.executeUpdate();
        }
    }
    public void editCustomer(Customer cr) throws SQLException{
        String Query="update customers set name=?," +
                "phone=?," +
                "where id=?";
        Connection connection=databaseConnection.getConnection();
        try(PreparedStatement ps=connection.prepareStatement(Query)){
            ps.setString(1, cr.getName());
            ps.setString(2, cr.getPhoneNumber());
            ps.setInt(3,cr.getId());
            ps.executeUpdate();

        }
    }




    public Customer mapRow(ResultSet rs) throws SQLException {
        return new Customer(rs.getInt("id"),
                rs.getString("name")
                ,rs.getString("phone"));
    }
}
