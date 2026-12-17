package com.estudio;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

/** Comprueba que el contexto completo arranca con la configuración de tests (H2). */
@SpringBootTest
@TestPropertySource(locations = "classpath:test.properties")
class BackEstudioApplicationTests {

	@Test
	void contextLoads() {
	}

}
