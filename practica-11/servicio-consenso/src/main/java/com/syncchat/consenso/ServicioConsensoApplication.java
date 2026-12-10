package com.syncchat.consenso;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class ServicioConsensoApplication {
    public static void main(String[] args) {
        System.setProperty("java.awt.headless", "true"); // JFreeChart sin pantalla
        SpringApplication.run(ServicioConsensoApplication.class, args);
    }
}
