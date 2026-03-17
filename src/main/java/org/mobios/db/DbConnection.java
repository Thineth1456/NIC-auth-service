package org.mobios.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DbConnection {
    private static DbConnection instance;
    private Connection connection;

    private DbConnection() throws SQLException {
        connection = DriverManager.getConnection("jdbc:mysql://localhost:3306/NIC_authService", "root", "1234");
    }

    public static DbConnection getInstance() throws SQLException {
        if(instance==null){
            return instance = new DbConnection();

        }
        return instance;
    }

    public Connection getConnection(){
        return connection;
    }
}
