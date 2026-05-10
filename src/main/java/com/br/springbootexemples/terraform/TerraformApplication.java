package com.br.springbootexemples.terraform;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@SpringBootApplication
@EnableCaching
public class TerraformApplication {

	public static void main(String[] args) {
		SpringApplication.run(TerraformApplication.class, args);
	}

}
