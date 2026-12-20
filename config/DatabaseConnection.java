package config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {
    private static final String URL="";
    private static final String USERNAME="";
    private static final String PASSWORD="";

    private Connection connection;
    private DatabaseConnection(){}

    public Connection getConnection() throws SQLException {
        if(connection==null || connection.isClosed()){
            connection= DriverManager.getConnection(URL,USERNAME,PASSWORD);

        }
        return connection;
    }
}
