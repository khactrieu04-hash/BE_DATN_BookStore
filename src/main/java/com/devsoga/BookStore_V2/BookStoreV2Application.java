package com.devsoga.BookStore_V2;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class BookStoreV2Application {

	public static void main(String[] args) {
		SpringApplication.run(BookStoreV2Application.class, args);
	}

}
