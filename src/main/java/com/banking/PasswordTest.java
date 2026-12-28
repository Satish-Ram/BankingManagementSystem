package com.banking;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class PasswordTest {

    public static void main(String[] args) {

        BCryptPasswordEncoder encoder =
                new BCryptPasswordEncoder();

        String password = "satish123";

        String encodedPassword = encoder.encode(password);

        System.out.println("Original Password: " + password);

        System.out.println("Encrypted Hash: " + encodedPassword);

        boolean result = encoder.matches(
                password,
                encodedPassword
        );

        System.out.println("Password Match: " + result);
    }
}