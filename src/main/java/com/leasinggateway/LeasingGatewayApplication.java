package com.leasinggateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@EnableConfigurationProperties
@SpringBootApplication(scanBasePackages = "com.leasinggateway")
public class LeasingGatewayApplication {

	public static void main(String[] args) {
		SpringApplication.run(LeasingGatewayApplication.class, args);
	}

}
