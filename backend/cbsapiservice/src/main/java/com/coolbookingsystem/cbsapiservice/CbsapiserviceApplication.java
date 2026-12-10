package com.coolbookingsystem.cbsapiservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.security.autoconfigure.UserDetailsServiceAutoConfiguration;

// Accounts arrive in M2, so don't generate Spring Boot's default user.
@SpringBootApplication(exclude = UserDetailsServiceAutoConfiguration.class)
public class CbsapiserviceApplication {

	public static void main(String[] args) {
		SpringApplication.run(CbsapiserviceApplication.class, args);
	}

}
