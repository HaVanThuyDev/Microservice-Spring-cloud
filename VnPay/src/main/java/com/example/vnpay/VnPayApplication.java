package com.example.vnpay;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@EnableDiscoveryClient
@SpringBootApplication
public class VnPayApplication {

    public static void main(String[] args) {
        SpringApplication.run(VnPayApplication.class, args);
    }

}
