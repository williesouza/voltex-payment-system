package com.voltex.collection;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
public class BillingCollectionApplication {

    public static void main(String[] args) {
        SpringApplication.run(BillingCollectionApplication.class, args);
    }
}
