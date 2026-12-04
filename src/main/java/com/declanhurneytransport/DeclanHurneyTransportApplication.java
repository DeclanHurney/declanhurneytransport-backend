package com.declanhurneytransport;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class DeclanHurneyTransportApplication {

    public static void main(String[] args) {
        SpringApplication.run(
            DeclanHurneyTransportApplication.class,
            args
        );
        System.out.println(
        	    "Gemini API key available: " +
        	    (System.getenv("GEMINI_API_KEY") != null)
        	);
    }

}