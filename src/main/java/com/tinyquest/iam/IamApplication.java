package com.tinyquest.iam;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class IamApplication {

    private static final Logger log = LoggerFactory.getLogger(IamApplication.class);

    public static void main(String[] args) {
        SpringApplication.run(IamApplication.class, args);
    }

    @Bean
    public CommandLineRunner testLogger() {
        return args -> {
            log.trace("This is a TRACE log");
            log.debug("This is a DEBUG log");
            log.info("This is an INFO log");
            log.warn("This is a WARN log");
            log.error("This is an ERROR log");
        };
    }
}
