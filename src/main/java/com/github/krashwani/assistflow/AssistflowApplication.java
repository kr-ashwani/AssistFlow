package com.github.krashwani.assistflow;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@EnableJpaAuditing(auditorAwareRef = "auditorProvider")
@SpringBootApplication
public class AssistflowApplication {

	public static void main(String[] args) {
		SpringApplication.run(AssistflowApplication.class, args);
	}

}
