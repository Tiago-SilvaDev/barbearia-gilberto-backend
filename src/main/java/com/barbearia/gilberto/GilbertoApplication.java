package com.barbearia.gilberto;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.persistence.autoconfigure.EntityScan;

@SpringBootApplication
@EntityScan("com.barbearia.gilberto.model")
public class GilbertoApplication {

    public static void main(String[] args) {
        SpringApplication.run(GilbertoApplication.class, args);
    }
}