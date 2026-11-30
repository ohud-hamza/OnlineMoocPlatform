package com.mooc.onlinemooc;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

// The assignment reminder relies on the scheduling support
@EnableScheduling
@SpringBootApplication
public class onlineMoocApplication {

	public static void main(String[] args) {
		SpringApplication.run(onlineMoocApplication.class, args);
	}

}
