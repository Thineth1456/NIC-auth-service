package org.mobios.service;

import org.mobios.model.PasswordResetToken;
import org.mobios.model.RegisterRequest;
import org.mobios.model.User;
import org.mobios.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;

import java.sql.SQLException;
import java.util.List;
import java.util.OptionalInt;
import java.util.Properties;


public class UserService {


    private JavaMailSender mailSender = new JavaMailSenderImpl();
    UserRepository userRepo = new UserRepository();

    public UserService(JavaMailSender mailSender) throws SQLException {
    }


    public UserService() throws SQLException {
    }

    public void sendEmail(String email, String resetPassword, String resetLink) {

        JavaMailSenderImpl mailSender = new JavaMailSenderImpl();
        mailSender.setHost("smtp.gmail.com");
        mailSender.setPort(587);
        mailSender.setUsername("thinethlakshan1456@gmail.com");
        mailSender.setPassword("cgov uwxx jidn zjpi");

        Properties props = mailSender.getJavaMailProperties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");

        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom("thinethlakshan1456@gmail.com");
        message.setTo(email);        // receiver email
        message.setSubject(resetPassword); // email subject
        message.setText(resetLink);    // email body

        mailSender.send(message); // send email
    }

    public void saveUser(RegisterRequest user) throws SQLException {

        User newUser = new User(generateNextId(),user.getName(),user.getEmail(),user.getPassword());
        userRepo.saveUser(newUser);
    }

    public String getUserId(String userName) throws SQLException {
      return   userRepo.getUserId(userName);
    }

    public boolean getUserEmail(String email) throws SQLException {
        List<User> users= userRepo.getAllUsers();

        for(User user:users){
            if(user.getUserEmail().equals(email)){

                return true;
            }
        }
        return false;
    }





    public boolean checkLogIndetail(String email, String password) throws SQLException {
        List<User> users= userRepo.getAllUsers();

        for(User user:users){
            if(user.getUserEmail().equals(email)){
                if (user.getPasswordCOde().equals(password)){
                    return true;
                }
                return false;
            }
        }
        return false;
    }

    public String generateNextId() throws SQLException {

        List<User> users= userRepo.getAllUsers();
        if (users == null || users.isEmpty()) {
            return "U001";
        }
        User user = users.get(users.size() - 1);

        int value = Integer.parseInt(user.getUserId().substring(1));


        int nextValue = value + 1;
        return String.format("U%03d", nextValue);
    }

    public String passId(String email) throws SQLException {
        for (User user: userRepo.getAllUsers()){
            if(user.getUserEmail().equals(email)){
                return user.getUserId();
            }
        }
        return null;
    }



    public int getNoOfUsers() throws SQLException {

            return userRepo.getAllUsers().size();

    }

    public void saveToken(String email, String token) throws SQLException {
        userRepo.saveToken(email,token);
    }

    public boolean passwordReset(String token,String password) throws SQLException {
        PasswordResetToken passwordResetToken = userRepo.findByToken(token);
        if(passwordResetToken==null||passwordResetToken.isExpired()){
            return false;
        }
        return userRepo.updatepassword(passwordResetToken.getEmail(),password);

    }
}

