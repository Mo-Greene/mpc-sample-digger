package com.mpcdigger;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class MpcSampleDiggerApplication {

    public static void main(String[] args) {
        SpringApplication.run(MpcSampleDiggerApplication.class, args);
    }
}
