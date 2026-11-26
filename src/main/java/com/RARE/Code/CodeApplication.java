package com.RARE.Code;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.data.mongodb.core.MongoTemplate;

@SpringBootApplication
public class CodeApplication {

	public static void main(String[] args) {
		SpringApplication.run(CodeApplication.class, args);
	}

	@Bean
	CommandLineRunner logMongoConnection(MongoTemplate mongoTemplate) {
		return args -> {
			System.out.println("MongoDB connection successful!");
			System.out.println(mongoTemplate.getDb().getName());
		};
	}
}
