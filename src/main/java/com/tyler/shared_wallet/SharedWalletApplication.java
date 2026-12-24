package com.tyler.shared_wallet;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
@ConfigurationPropertiesScan
public class SharedWalletApplication {

	public static void main(String[] args) {
		SpringApplication.run(SharedWalletApplication.class, args);
	}

}
