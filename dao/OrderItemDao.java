package dao;

import config.DatabaseConnection;
import model.OrderItem;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class OrderItemDao {
    private final DatabaseConnection database;

    public OrderItemDao(DatabaseConnection database) {
        this.database = database;
    }
    public void addOrderItems(OrderItem[] items) throws SQLException {
        String Query="insert into ordersitems(orderid,productid,unitprice,quantity) values(?,?,?,?)";
        Connection connection= database.getConnection();
        try(PreparedStatement ps= connection.prepareStatement(Query)){
            for(int i=0;i< items.length;i++) {
                ps.setInt(1,items[i].getOrderId());
                ps.setInt(2,items[i].getProductId());
                ps.setDouble(3,items[i].getUnitPrice());
                ps.setInt(4,items[i].getQuantity());
                ps.executeUpdate();

            }
        }

    }
}
