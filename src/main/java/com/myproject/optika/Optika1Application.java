package com.myproject.optika;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class Optika1Application {

    public static void main(String[] args) {
        SpringApplication.run(Optika1Application.class, args);
    }
}
