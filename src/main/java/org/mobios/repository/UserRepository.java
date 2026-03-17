package org.mobios.repository;

import org.mobios.db.DbConnection;
import org.mobios.model.PasswordResetToken;
import org.mobios.model.User;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class UserRepository {
    Connection connection = DbConnection.getInstance().getConnection();

    public UserRepository() throws SQLException {

    }

    public void saveUser(User user) throws SQLException {
        PreparedStatement psTm = connection.prepareStatement("INSERT INTO user VALUES(?,?,?,?)");
        psTm.setObject(1,user.getUserId());
        psTm.setObject(2,user.getUserName());
        psTm.setObject(3,user.getUserEmail());
        psTm.setObject(4,user.getPasswordCOde());

        psTm.executeUpdate();



    }

    public String getUserId(String name) throws SQLException {
        PreparedStatement pstm = connection.prepareStatement("SELECT id from user WHERE UserName = ?");
        pstm.setObject(1,name);
        ResultSet resultSet =  pstm.executeQuery();
        resultSet.next();
        return resultSet.getString(1);
    }

    public String getUserMail(String userId) throws SQLException {
        PreparedStatement pstm = connection.prepareStatement("SELECT email from user WHERE id = ?");
        pstm.setObject(1,userId);
        ResultSet resultSet =  pstm.executeQuery();
        resultSet.next();

        return resultSet.getString(1);
    }



    public List<User> getAllUsers() throws SQLException {
        PreparedStatement pstm = connection.prepareStatement("SELECT * from user");
        ResultSet resultSet =  pstm.executeQuery();
        resultSet.next();
        List<User> userList = new ArrayList<>();
        while (resultSet.next()){
            userList.add(new User(resultSet.getString(1),resultSet.getString(2),resultSet.getString(3),resultSet.getString(4)));
        }

        return userList;
    }

    public void saveToken(String email, String token) throws SQLException {
        PreparedStatement pstm = connection.prepareStatement("INSERT INTO password_reset_tokens (email, token, expiry_time) VALUES (?, ?,?)");
        pstm.setString(1, email);
        pstm.setString(2, token);
        pstm.setTimestamp(3, Timestamp.valueOf(LocalDateTime.now().plusMinutes(15)));
        pstm.executeUpdate();
    }

    public PasswordResetToken findByToken(String token) throws SQLException {
        PreparedStatement pstm = connection.prepareStatement("select * from password_reset_tokens where token = ?");
        pstm.setObject(1,token);
        ResultSet resultSet = pstm.executeQuery();
        if(resultSet.next()){
            PasswordResetToken prt = new PasswordResetToken(resultSet.getString(2),resultSet.getString(3),resultSet.getObject(4,LocalDateTime.class));

            return prt;
        }
        return null;
    }

    public boolean updatepassword(String email, String password) throws SQLException {
        PreparedStatement pstm = connection.prepareStatement("UPDATE user SET usrPassword = ? WHERE email = ?");
        pstm.setObject(1,password);
        pstm.setObject(2,email);
         ;
        if(pstm.executeUpdate()>0){
            deleteToken(email);
            return true;
        }
        return false;
    }

    private void deleteToken(String email) throws SQLException {
        PreparedStatement pstm = connection.prepareStatement("DELETE FROM password_reset_tokens WHERE email = ?");
        pstm.setObject(1,email);
        pstm.executeUpdate();

    }
}
