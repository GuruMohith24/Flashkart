package com.mohith.flashkart;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@SpringBootApplication
@EnableCaching
public class FlashkartApplication {

	public static void main(String[] args) {
		SpringApplication.run(FlashkartApplication.class, args);
	}

}
