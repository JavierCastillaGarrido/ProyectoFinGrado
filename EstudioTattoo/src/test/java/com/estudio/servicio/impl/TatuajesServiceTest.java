package com.estudio.servicio.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.estudio.dtos.TatuajesDTO;
import com.estudio.dtos.request.TatuajeRequest;
import com.estudio.entities.ClientesEntity;
import com.estudio.entities.TatuajesEntity;
import com.estudio.excepciones.AccesoDenegadoException;
import com.estudio.excepciones.RecursoNoEncontradoException;
import com.estudio.repositories.ICitasRepository;
import com.estudio.repositories.IClientesRepository;
import com.estudio.repositories.ITatuajesRepository;
import com.estudio.seguridad.UsuarioAutenticado;

@ExtendWith(MockitoExtension.class)
class TatuajesServiceTest {

	@Mock
	private ITatuajesRepository tatuajesRepository;
	@Mock
	private ICitasRepository citasRepository;
	@Mock
	private IClientesRepository clientesRepository;

	@InjectMocks
	private TatuajesService servicio;

	private static final UsuarioAutenticado CLIENTE_1 = new UsuarioAutenticado(1, false);

	@ParameterizedTest(name = "color={0}, tamaño={1} cm -> {2} €")
	@CsvSource({
			"0, 5,     65",
			"0, 7,     65",
			"0, 7.1,   75",
			"0, 15,    75",
			"0, 25.75, 90",
			"1, 5,     80",
			"1, 15.5, 105",
			"1, 20,   105" })
	void calculaElPrecioSegunColorYTamano(int color, double tamano, double esperado) {
		assertThat(servicio.calcularPrecio(color, tamano)).isEqualTo(esperado);
	}

	@Test
	void alCrearIgnoraElPrecioDelClienteYGuardaAlCreador() {
		when(clientesRepository.getReferenceById(1)).thenReturn(cliente(1));
		when(tatuajesRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

		TatuajesDTO creado = servicio.crear(new TatuajeRequest(null, "Rosa", 1, 10.0), CLIENTE_1);

		assertThat(creado.precio()).isEqualTo(90.0);
		assertThat(creado.idCreador()).isEqualTo(1);
	}

	@Test
	void unClienteNoPuedeEditarUnTatuajeDelCatalogo() {
		TatuajesEntity catalogo = tatuaje(5, null);
		when(tatuajesRepository.findById(5)).thenReturn(Optional.of(catalogo));

		assertThatThrownBy(() -> servicio.actualizar(new TatuajeRequest(5, "Otro", 0, 3.0), CLIENTE_1))
				.isInstanceOf(AccesoDenegadoException.class);
		assertThat(catalogo.getDescripcion()).isEqualTo("Original");
	}

	@Test
	void elCreadorNoPuedeEditarSuDisenoSiLoUsaOtroCliente() {
		when(tatuajesRepository.findById(7)).thenReturn(Optional.of(tatuaje(7, cliente(1))));
		when(citasRepository.existsByTatuajes_IdTatuajesAndCliente_IdClientesNot(7, 1)).thenReturn(true);

		assertThatThrownBy(() -> servicio.actualizar(new TatuajeRequest(7, "Otro", 0, 3.0), CLIENTE_1))
				.isInstanceOf(AccesoDenegadoException.class);
	}

	@Test
	void elCreadorEditaSuDisenoYSeRecalculaElPrecio() {
		when(tatuajesRepository.findById(7)).thenReturn(Optional.of(tatuaje(7, cliente(1))));
		when(citasRepository.existsByTatuajes_IdTatuajesAndCliente_IdClientesNot(7, 1)).thenReturn(false);

		TatuajesDTO editado = servicio.actualizar(new TatuajeRequest(7, "Nuevo", 0, 30.0), CLIENTE_1);

		assertThat(editado.descripcion()).isEqualTo("Nuevo");
		assertThat(editado.precio()).isEqualTo(90.0);
	}

	@Test
	void unAdminEditaCualquierTatuajeSinComprobarCitas() {
		when(tatuajesRepository.findById(5)).thenReturn(Optional.of(tatuaje(5, null)));

		servicio.actualizar(new TatuajeRequest(5, "Catálogo", 1, 3.0), new UsuarioAutenticado(99, true));

		verify(citasRepository, never()).existsByTatuajes_IdTatuajesAndCliente_IdClientesNot(any(), any());
	}

	@Test
	void obtenerUnTatuajeInexistenteLanza404() {
		when(tatuajesRepository.findById(404)).thenReturn(Optional.empty());

		assertThatThrownBy(() -> servicio.obtener(404))
				.isInstanceOf(RecursoNoEncontradoException.class)
				.hasMessageContaining("404");
	}

	private static ClientesEntity cliente(int id) {
		ClientesEntity c = new ClientesEntity();
		c.setIdClientes(id);
		return c;
	}

	private static TatuajesEntity tatuaje(int id, ClientesEntity creador) {
		TatuajesEntity t = new TatuajesEntity();
		t.setIdTatuajes(id);
		t.setDescripcion("Original");
		t.setColor(0);
		t.setTamano(5.0);
		t.setPrecio(65.0);
		t.setCreador(creador);
		return t;
	}
}
