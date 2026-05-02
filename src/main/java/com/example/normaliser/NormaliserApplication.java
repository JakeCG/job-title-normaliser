package com.example.normaliser;

import com.example.normaliser.config.NormaliserProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties(NormaliserProperties.class)
public class NormaliserApplication {

	public static void main(String[] args) {
		SpringApplication.run(NormaliserApplication.class, args);
	}

}
