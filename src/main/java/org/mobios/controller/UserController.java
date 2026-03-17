package org.mobios.controller;

import org.mobios.model.RegisterRequest;
import org.mobios.model.User;
import org.mobios.service.UserService;
import org.springframework.web.bind.annotation.*;

import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/auth-service")
public class UserController {
    UserService userService;

    {
        try {
            userService = new UserService();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
    @CrossOrigin(origins = "http://localhost:5173")
    @PostMapping("/register")
    public boolean addUser(@RequestBody RegisterRequest user){
        try {


            System.out.println();
            if(userService.getUserEmail(user.getEmail())){
                return false; // email already exists
            }

            userService.saveUser(user);
            return true;

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

    }
    @GetMapping("/get-id")
    public String getId(@RequestParam String userName){
        try {
            return userService.getUserId(userName);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @GetMapping
    public String test(){

        System.out.println("Success");
        return "OK";
    }
    @CrossOrigin(origins = "http://localhost:5173")
    @PostMapping("/login")
    public Map<String, Boolean> checkLoginDetail(@RequestBody Map<String, String> payload){
        try {
            Map<String, Boolean> response = new HashMap<>();
            if(userService.checkLogIndetail(payload.get("email"),payload.get("password"))){
                response.put("success", true);
            }
            else {
                response.put("success", false);
            }

            return response;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
    @GetMapping("/check-email")
    public boolean checkEmailCorrectNess(@RequestParam String email){
        try {
            return userService.getUserEmail(email);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
    @CrossOrigin(origins = "http://localhost:5173")
    @PostMapping("/getUserId")
    public String getUserId(@RequestBody String email){
        try {
            return userService.passId(email);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @GetMapping("/get-totalUser")
    @CrossOrigin(origins = "http://localhost:5173", allowedHeaders = "*")
    public int getNoOfUsers(){
        try {
            return userService.getNoOfUsers();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @PostMapping("/forgot-password")
    @CrossOrigin(origins = "http://localhost:5173", allowedHeaders = "*")
    public boolean sendOtp(@RequestBody Map<String,String> mail){

        String email = mail.get("email");

        String token = UUID.randomUUID().toString();

        try {
            userService.saveToken(email, token);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        String resetLink = "http://localhost:5173/reset-password/" + token;

        //emailService.sendEmail(email, "Reset Password", resetLink);
        userService.sendEmail(email, "Reset Password", resetLink);

        System.out.println(mail.get("email"));
        return true;
    }

    @PostMapping("/reset-password")
    @CrossOrigin(origins = "http://localhost:5173", allowedHeaders = "*")
    public boolean resetPassword(@RequestBody Map<String, String> resetValues){
        try {
            if (userService.passwordReset(resetValues.get("token"),resetValues.get("password"))){
                return true;
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return false;
    }



}
