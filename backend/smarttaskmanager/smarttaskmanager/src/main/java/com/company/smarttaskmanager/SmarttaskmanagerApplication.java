package com.company.smarttaskmanager;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

@SpringBootApplication
public class SmarttaskmanagerApplication {

	public static void main(String[] args) {
        SpringApplication.run(SmarttaskmanagerApplication.class, args);
	}

}
