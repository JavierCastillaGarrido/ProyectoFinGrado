package com.estudio.controller;

import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * Pruebas de extremo a extremo de la API (seguridad, validación, reglas de negocio)
 * contra H2 cargada con los datos de ejemplo de BBDD.sql.
 * Cada test se ejecuta en una transacción que se deshace al terminar.
 */
@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(locations = "classpath:test.properties")
@Transactional
class ApiIntegrationTest {

	private static final String JUAN = "juangarcia@example.com";
	private static final String PEDRO = "pedromartinez@example.com";
	private static final String ADMIN = "admin@estudiotattoo.com";

	@Autowired
	private MockMvc mvc;

	@Autowired
	private ObjectMapper json;

	// --------------------------------------------------------------- auth

	@Test
	void loginCorrectoDevuelveTokenYNuncaLaContrasena() throws Exception {
		mvc.perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON)
				.content("{\"email\":\"" + JUAN + "\",\"password\":\"clave123\"}"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.token").isNotEmpty())
				.andExpect(jsonPath("$.tipo").value("Bearer"))
				.andExpect(jsonPath("$.usuario.email").value(JUAN))
				.andExpect(jsonPath("$.usuario.rol").value("CLIENTE"))
				.andExpect(jsonPath("$.usuario.password").doesNotExist());
	}

	@Test
	void loginConContrasenaIncorrectaDevuelve401() throws Exception {
		mvc.perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON)
				.content("{\"email\":\"" + JUAN + "\",\"password\":\"mala\"}"))
				.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.error").value("Email o contraseña incorrectos"));
	}

	// ---------------------------------------------------- acceso por rol

	@Test
	void elCatalogoEsPublico() throws Exception {
		mvc.perform(get("/tatuadores")).andExpect(status().isOk());
		mvc.perform(get("/tatuajes")).andExpect(status().isOk());
	}

	@Test
	void listarClientesSoloLoPuedeHacerUnAdmin() throws Exception {
		mvc.perform(get("/clientes")).andExpect(status().isUnauthorized());
		mvc.perform(get("/clientes").header(HttpHeaders.AUTHORIZATION, bearer(JUAN, "clave123")))
				.andExpect(status().isForbidden());
		mvc.perform(get("/clientes").header(HttpHeaders.AUTHORIZATION, bearer(ADMIN, "Admin1234")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[*].password").doesNotExist());
	}

	@Test
	void losInformesPdfSonSoloParaAdmin() throws Exception {
		mvc.perform(get("/informes/citas").header(HttpHeaders.AUTHORIZATION, bearer(JUAN, "clave123")))
				.andExpect(status().isForbidden());
		mvc.perform(get("/informes/citas").header(HttpHeaders.AUTHORIZATION, bearer(ADMIN, "Admin1234")))
				.andExpect(status().isOk())
				.andExpect(content().contentType(MediaType.APPLICATION_PDF))
				.andExpect(header().string(HttpHeaders.CONTENT_DISPOSITION,
						org.hamcrest.Matchers.startsWith("attachment")));
	}

	@Test
	void unClienteSoloVeSusPropiasCitas() throws Exception {
		// Juan (id 1) tiene la cita 1; la cita 2 es de María
		mvc.perform(get("/citas").header(HttpHeaders.AUTHORIZATION, bearer(JUAN, "clave123")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[*].idCliente", not(hasItem(2))));
		mvc.perform(get("/citas/2").header(HttpHeaders.AUTHORIZATION, bearer(JUAN, "clave123")))
				.andExpect(status().isForbidden());
	}

	// ------------------------------------------------- errores HTTP

	@Test
	void unRecursoInexistenteDevuelve404ConMensaje() throws Exception {
		mvc.perform(get("/tatuadores/9999"))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.mensaje").value("Tatuador con id 9999 no existe"));
	}

	@Test
	void unaCitaInvalidaDevuelve400ConLosCamposQueFallan() throws Exception {
		mvc.perform(conToken(post("/citas"), JUAN, "clave123").content("{\"fecha\":\"2020-01-01\"}"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.errores.fecha").exists())
				.andExpect(jsonPath("$.errores.idTatuador").exists())
				.andExpect(jsonPath("$.errores.idTatuaje").exists());
	}

	@Test
	void registrarUnEmailRepetidoDevuelve409() throws Exception {
		mvc.perform(post("/clientes").contentType(MediaType.APPLICATION_JSON).content(
				"{\"nombre\":\"Otro\",\"apellidos\":\"Juan\",\"email\":\"" + JUAN + "\",\"password\":\"secreto1\"}"))
				.andExpect(status().isConflict());
	}

	// ------------------------------------- regla: una cita por tatuador y día

	@Test
	void unTatuadorSoloPuedeTenerUnaCitaActivaPorDia() throws Exception {
		String fecha = LocalDate.now().plusYears(1).toString();

		// Juan reserva con el tatuador 1
		mvc.perform(conToken(post("/citas"), JUAN, "clave123").content(cita(fecha, 1, 1)))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.idCliente").value(1));

		// Pedro puede reservar ese mismo día con otro tatuador
		mvc.perform(conToken(post("/citas"), PEDRO, "mipass").content(cita(fecha, 2, 2)))
				.andExpect(status().isCreated());

		// ...pero no con el tatuador 1, que ya está ocupado
		mvc.perform(conToken(post("/citas"), PEDRO, "mipass").content(cita(fecha, 1, 2)))
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.mensaje").value("El tatuador ya tiene una cita el " + fecha));

		// Los días ocupados se consultan por tatuador
		mvc.perform(get("/citas/ocupadas").param("tatuador", "1")
				.header(HttpHeaders.AUTHORIZATION, bearer(PEDRO, "mipass")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasItem(fecha)));
	}

	@Test
	void noSePuedeReservarConUnTatuadorInactivo() throws Exception {
		// Sofía (tatuadora 3) está inactiva en los datos de ejemplo
		mvc.perform(conToken(post("/citas"), JUAN, "clave123")
				.content(cita(LocalDate.now().plusDays(10).toString(), 3, 1)))
				.andExpect(status().isBadRequest());
	}

	@Test
	void elPrecioLoCalculaSiempreElServidor() throws Exception {
		mvc.perform(conToken(post("/tatuajes"), JUAN, "clave123")
				.content("{\"descripcion\":\"Ancla\",\"color\":0,\"tamano\":25.75,\"precio\":1}"))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.precio").value(90.0))
				.andExpect(jsonPath("$.idCreador").value(1));
	}

	// ------------------------------------------------------------ helpers

	private String bearer(String email, String password) throws Exception {
		String respuesta = mvc.perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON)
				.content("{\"email\":\"" + email + "\",\"password\":\"" + password + "\"}"))
				.andExpect(status().isOk())
				.andReturn().getResponse().getContentAsString();
		JsonNode nodo = json.readTree(respuesta);
		return "Bearer " + nodo.get("token").asText();
	}

	private MockHttpServletRequestBuilder conToken(MockHttpServletRequestBuilder peticion, String email,
			String password) throws Exception {
		return peticion.header(HttpHeaders.AUTHORIZATION, bearer(email, password))
				.contentType(MediaType.APPLICATION_JSON);
	}

	private static String cita(String fecha, int idTatuador, int idTatuaje) {
		return "{\"fecha\":\"" + fecha + "\",\"idTatuador\":" + idTatuador + ",\"idTatuaje\":" + idTatuaje + "}";
	}
}
