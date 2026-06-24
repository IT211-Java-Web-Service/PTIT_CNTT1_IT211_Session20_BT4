package com.rk.bt4;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients
public class Bt4Application {

    public static void main(String[] args) {
        SpringApplication.run(Bt4Application.class, args);
    }

}
