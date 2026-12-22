package config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {
    private static final String URL="jdbc:postgresql://localhost:5432/csvproject";
    private static final String USERNAME="admin";
    private static final String PASSWORD="425086";

    private Connection connection;
    public DatabaseConnection(){}

    public Connection getConnection() throws SQLException {
        if(connection==null || connection.isClosed()){
            connection= DriverManager.getConnection(URL,USERNAME,PASSWORD);

        }
        return connection;
    }
}
