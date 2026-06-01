package com.github.asenka.proton.hello;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class HelloWorldRunner implements CommandLineRunner {

    @Override
    public void run(String... args) {
        log.info("=================================");
        log.info("Hello World !");
        log.info("Application Spring Boot CLI démarrée avec succès.");
        log.info("Arguments reçus : {}", String.join(", ", args));
        log.info("=================================");
    }
}