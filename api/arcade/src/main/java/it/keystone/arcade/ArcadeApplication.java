package it.keystone.arcade;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class ArcadeApplication {

	public static void main(String[] args) {
		SpringApplication.run(ArcadeApplication.class, args);
	}

}
