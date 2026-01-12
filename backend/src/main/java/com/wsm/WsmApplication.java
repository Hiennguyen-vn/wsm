package com.wsm;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@SpringBootApplication
@EnableJpaAuditing
public class WsmApplication {

    public static void main(String[] args) {
        SpringApplication.run(WsmApplication.class, args);
    }
}
