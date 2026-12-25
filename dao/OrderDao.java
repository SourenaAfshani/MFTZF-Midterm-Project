package dao;

import config.DatabaseConnection;
import model.Order;
import model.Product;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class OrderDao {
    private final DatabaseConnection database;

    public OrderDao(DatabaseConnection database) {
        this.database = database;
    }

    public boolean addOrder(Order or) throws SQLException {

        String Query="insert into orders(customerid,totalprice,status) values(?,?,?)";
        Connection connection = database.getConnection();
        try(PreparedStatement ps=connection.prepareStatement(Query)){
            ps.setInt(1,or.getCustomerId());
            ps.setDouble(2,or.getTotalPrice());
            ps.setString(3,or.getStatus());

            return ps.executeUpdate()==1;

        }

    }

    public Order searchOrder(int orderId) throws SQLException {
        String Query="select * from orders where id=?";
        Connection connection=database.getConnection();
        try(PreparedStatement ps=connection.prepareStatement(Query)){
            ps.setInt(1,orderId);
            try(ResultSet rs=ps.executeQuery()){
                if(rs.next()){
                    return mapRow(rs);
                }
                return null;
            }
        }
    }

    public List<Order> showCustomerOrders(int csId) throws SQLException {
        String Query="select * from orders where customerid=?";
        List<Order> orders=new ArrayList<>();
        Connection connection=database.getConnection();
        try(PreparedStatement ps=connection.prepareStatement(Query)){
            ps.setInt(1,csId);
            try(ResultSet rs=ps.executeQuery()){
                while(rs.next()){
                    orders.add(mapRow(rs));
                }

            }
        }
        return orders;
    }

    private Order mapRow(ResultSet rs)throws SQLException{
        return new Order(rs.getInt("id"),
                rs.getInt("customerid"),
                rs.getDouble("totalprice"),
                rs.getString("Status"));
    }

    public void completeOrder(int orderId) throws SQLException {
        String Query="update orders set status='Completed' where id=?";
        Connection connection=database.getConnection();
        try(PreparedStatement ps=connection.prepareStatement(Query)){
            ps.setInt(1,orderId);
            ps.executeUpdate();
        }
    }
    public void cancelOrder(int orderId) throws SQLException {
        String Query="update orders set status='Canceled' where id=?";
        Connection connection=database.getConnection();
        try(PreparedStatement ps=connection.prepareStatement(Query)){
            ps.setInt(1,orderId);
            ps.executeUpdate();
        }
    }

}
