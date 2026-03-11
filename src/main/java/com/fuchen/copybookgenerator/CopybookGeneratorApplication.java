package com.fuchen.copybookgenerator;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class CopybookGeneratorApplication {

    public static void main(String[] args) {
        SpringApplication.run(CopybookGeneratorApplication.class, args);
    }
}
