package dao;

import config.DatabaseConnection;
import model.Product;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProductDao {
    private final DatabaseConnection database;

    public ProductDao(DatabaseConnection database) {
        this.database = database;
    }
    public boolean addProduct(Product pr) throws SQLException {
        String Query="insert into products(productname,category,price,quantity) values (?,?,?,?)";
        Connection connection=database.getConnection();
        try(PreparedStatement ps=connection.prepareStatement(Query)){
            ps.setString(1,pr.getName());
            ps.setString(2,pr.getCategory());
            ps.setDouble(3,pr.getPrice());
            ps.setInt(4,pr.getQuantity());

            return ps.executeUpdate()==1;
        }

    }
    public Product FindProductById(int id) throws SQLException {
        String Query = "select * from products where id=?";
        Connection connection = database.getConnection();
        try (PreparedStatement ps = connection.prepareStatement(Query)) {
            ps.setInt(1, id);
            // اینجا توی ترای وید ریسورس اولیه ریزالت ست رو نمیزاریم چون اول باید کویری مقدار دهی بشه
            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return mapRow(rs);
                }

                return null;
            }
        }
    }
    public List<Product> ShowAllProducts() throws SQLException{
        String Query="select * from products ";
        List<Product> products=new ArrayList<>();
        Connection connection=database.getConnection();
        try(Statement st=connection.prepareStatement(Query);
            ResultSet rs=st.executeQuery(Query)){
            while(!rs.next()){
                products.add(mapRow(rs));
            }

        }
        return products;
    }

    private Product mapRow(ResultSet rs)throws SQLException{
        return new Product(rs.getInt("id"),
                rs.getString("productname"),
                rs.getString("category"),
                rs.getDouble("price"),
                rs.getInt("quantity"));
    }

    public boolean removeProduct(int id) throws SQLException {
        String Query="delete from products where id=?";
        Connection connection = database.getConnection();
        try(PreparedStatement ps=connection.prepareStatement(Query)){
            ps.setInt(1,id);

            return ps.executeUpdate()==1;

        }

    }

    public boolean editProduct(Product newProduct) throws SQLException {
        String Query="update products set productname=?," +
                "category=?," +
                "price=?," +
                "quantity=? where id=?";
        Connection connection=database.getConnection();
        try(PreparedStatement ps=connection.prepareStatement(Query)){
            ps.setString(1, newProduct.getName());
            ps.setString(2, newProduct.getCategory());
            ps.setDouble(3,newProduct.getPrice());
            ps.setInt(4,newProduct.getQuantity());
            ps.setInt(5,newProduct.getId());

            return ps.executeUpdate()==1;
        }
    }
}
