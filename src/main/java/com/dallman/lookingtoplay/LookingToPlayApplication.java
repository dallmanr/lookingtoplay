package com.dallman.lookingtoplay;

import com.dallman.lookingtoplay.service.IgdbApiProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

/** Entry point that starts the web runtime and exposes catalogue credentials to managed components. */
@SpringBootApplication
@EnableConfigurationProperties(IgdbApiProperties.class)
public class LookingToPlayApplication {

	static void main(String[] args) {
		SpringApplication.run(LookingToPlayApplication.class, args);
	}

}
