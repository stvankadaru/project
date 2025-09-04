package com.worknest;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@ComponentScan("com.worknest")
public class WorknestfinalApplication {
    public static void main(String[] args) {
        SpringApplication.run(WorknestfinalApplication.class, args);
    }
}
