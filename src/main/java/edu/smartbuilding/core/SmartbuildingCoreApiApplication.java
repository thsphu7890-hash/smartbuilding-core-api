package edu.smartbuilding.core;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@ComponentScan(basePackages = {
    "edu.smartbuilding.core",
    "edu.smartbuilding.core.controller"
})
public class SmartbuildingCoreApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(SmartbuildingCoreApiApplication.class, args);
    }

}