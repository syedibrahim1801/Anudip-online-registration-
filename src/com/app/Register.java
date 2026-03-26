package com.app;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Scanner;
import java.util.regex.Pattern;

public class Register {
    public static boolean isEmailValid(String email) {
        String regex = "^[\\w-\\.]+@([\\w-]+\\.)+[\\w-]{2,4}$";
        return Pattern.matches(regex, email);
    }

    public static boolean isEmailExists(String email) {
        try (Connection conn = DBConnection.getConnection()) {
            String sql = "SELECT id FROM users WHERE email = ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, email);
            ResultSet rs = ps.executeQuery();
            return rs.next();
        } catch (Exception e) {
            System.out.println("Error checking email: " + e.getMessage());
            return true;
        }
    }

    public static boolean registerUser(User user) {
        if (isEmailExists(user.getEmail())) {
            System.out.println("Error: Email already registered.");
            return false;
        }
        try (Connection conn = DBConnection.getConnection()) {
            String sql = "INSERT INTO users (name, email, password) VALUES (?, ?, ?)";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, user.getName());
            ps.setString(2, user.getEmail());
            ps.setString(3, user.getPassword()); // For hashing, use hashPassword(user.getPassword())
            int rows = ps.executeUpdate();
            if (rows > 0) {
                System.out.println("Registration successful!");
                return true;
            }
        } catch (Exception e) {
            System.out.println("Registration failed: " + e.getMessage());
        }
        return false;
    }

    // Optional: Password hashing (simple example)
    public static String hashPassword(String password) {
        // Use a real hashing library in production (e.g., BCrypt)
        return Integer.toHexString(password.hashCode());
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        System.out.println("=== User Registration ===");
        System.out.print("Name: ");
        String name = sc.nextLine().trim();
        System.out.print("Email: ");
        String email = sc.nextLine().trim();
        System.out.print("Password: ");
        String password = sc.nextLine().trim();

        if (name.isEmpty() || email.isEmpty() || password.isEmpty()) {
            System.out.println("Error: All fields are required.");
            return;
        }
        if (!isEmailValid(email)) {
            System.out.println("Error: Invalid email format.");
            return;
        }

        // Optional: Hash password before storing
        // password = hashPassword(password);

        User user = new User(name, email, password);
        registerUser(user);
    }
}