package com.dung.book_management;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class PasswordEncoderTest {
    @Test
    void xemBCrypt() {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        String lan1 = encoder.encode("123456");
        String lan2 = encoder.encode("123456");

        System.out.println("lan1 = " + lan1);
        System.out.println("lan2 = " + lan2);
        System.out.println("A: " + lan1.equals(lan2));
        System.out.println("B: " + encoder.matches("123456", lan1));
        System.out.println("C: " + encoder.matches("123456", lan2));
        System.out.println("D: " + encoder.matches("654321", lan1));
    }
}
