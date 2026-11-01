package com.saumrit.myfirstaiapp;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication
@EnableJpaRepositories(escapeCharacter = '-')
@EntityScan(basePackages = "com.saumrit.myfirstaiapp.model")
public class MyfirstaiappApplication {

	public static void main(String[] args) {
		SpringApplication.run(MyfirstaiappApplication.class, args);
	}

}
