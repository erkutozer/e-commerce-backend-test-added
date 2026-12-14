package com.erkutozer;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.web.config.EnableSpringDataWebSupport;


@SpringBootApplication
@EnableSpringDataWebSupport
public class ECommerceTestApplication {

    public static void main(String[] args) {
        SpringApplication.run(ECommerceTestApplication.class, args);
    }

}
