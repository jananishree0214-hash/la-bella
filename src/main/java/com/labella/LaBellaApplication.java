package com.labella;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class LaBellaApplication {
    public static void main(String[] args) {
        SpringApplication.run(LaBellaApplication.class, args);
        System.out.println("\n✨ ================================ ✨");
        System.out.println("   La Bella – The Art of Aari");
        System.out.println("   Running: http://localhost:8080");
        System.out.println("   Login: admin / labella123");
        System.out.println("✨ ================================ ✨\n");
    }
}