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
        String Query="insert into product(productname,category,price,quantity) values (?,?,?,?)";
        Connection connection=database.getConnection();
        try(PreparedStatement ps=connection.prepareStatement(Query)){
            ps.setString(1,pr.getName());
            ps.setString(2,pr.getCategory());
            ps.setDouble(3,pr.getPrice());
            ps.setInt(4,pr.getQuantity());

            return ps.executeUpdate()==1;
        }

    }
    public Product FindProductById(int id)throws SQLException{
        String Query="select * from product where id=?";
        Connection connection=database.getConnection();
        try(PreparedStatement ps=connection.prepareStatement(Query);
            ResultSet rs=ps.executeQuery()){
            ps.setInt(1,id);
            if(rs!=null){
                return mapRow(rs);
            }
            else{
                return null;
            }


        }

    }
    public List<Product> ShowAllProducts() throws SQLException{
        String Query="select * from product ";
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
}
