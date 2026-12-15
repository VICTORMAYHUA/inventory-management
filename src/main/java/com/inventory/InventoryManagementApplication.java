package com.inventory;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class InventoryManagementApplication {

    public static void main(String[] applicationArguments) {
        SpringApplication.run(InventoryManagementApplication.class, applicationArguments);
    }
}
