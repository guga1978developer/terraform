package com.br.springbootexemples.terraform;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
@Disabled("Contexto de aplicação requer PostgreSQL/Redis rodando")
class TerraformApplicationTests {

	@Test
	void contextLoads() {
	}

}
