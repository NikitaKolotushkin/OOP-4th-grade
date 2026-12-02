package ru.kolotushkin.northline;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.transaction.annotation.EnableTransactionManagement;

@SpringBootApplication
@EnableTransactionManagement
public class NorthlineApplication {
    public static void main(String[] args) {
        SpringApplication.run(NorthlineApplication.class, args);
    }
}
