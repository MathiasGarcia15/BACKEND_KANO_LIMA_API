package com.api.AppCitas;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class AppCitasApplication {

	public static void main(String[] args) {
		SpringApplication.run(AppCitasApplication.class, args);
	}

}
