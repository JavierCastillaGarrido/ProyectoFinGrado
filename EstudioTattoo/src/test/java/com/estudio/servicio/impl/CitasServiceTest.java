package com.estudio.servicio.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.estudio.dtos.CitasDTO;
import com.estudio.dtos.request.CitaRequest;
import com.estudio.entities.CitasEntity;
import com.estudio.entities.ClientesEntity;
import com.estudio.entities.TatuadoresEntity;
import com.estudio.entities.TatuajesEntity;
import com.estudio.excepciones.AccesoDenegadoException;
import com.estudio.excepciones.ConflictoException;
import com.estudio.excepciones.PeticionInvalidaException;
import com.estudio.repositories.ICitasRepository;
import com.estudio.repositories.IClientesRepository;
import com.estudio.repositories.ITatuadoresRepository;
import com.estudio.repositories.ITatuajesRepository;
import com.estudio.seguridad.UsuarioAutenticado;

@ExtendWith(MockitoExtension.class)
class CitasServiceTest {

	@Mock
	private ICitasRepository citasRepository;
	@Mock
	private IClientesRepository clientesRepository;
	@Mock
	private ITatuadoresRepository tatuadoresRepository;
	@Mock
	private ITatuajesRepository tatuajesRepository;

	@InjectMocks
	private CitasService servicio;

	private static final LocalDate FECHA = LocalDate.now().plusDays(30);
	private static final UsuarioAutenticado CLIENTE_1 = new UsuarioAutenticado(1, false);

	@Test
	void rechazaUnaSegundaCitaDelMismoTatuadorElMismoDia() {
		when(citasRepository.contarCitasActivasDelTatuadorEnFecha(FECHA, 2, null)).thenReturn(1L);

		assertThatThrownBy(() -> servicio.crear(new CitaRequest(null, FECHA, null, 2, 3, null), CLIENTE_1))
				.isInstanceOf(ConflictoException.class)
				.hasMessageContaining("El tatuador ya tiene una cita");
		verify(citasRepository, never()).save(any());
	}

	@Test
	void permiteLaCitaSiElTatuadorEstaLibreAunqueOtroTatuadorTengaCitaEseDia() {
		when(citasRepository.contarCitasActivasDelTatuadorEnFecha(FECHA, 2, null)).thenReturn(0L);
		prepararReferencias(tatuador(2, true), tatuaje(3, null));
		when(citasRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

		CitasDTO cita = servicio.crear(new CitaRequest(null, FECHA, 99, 2, 3, null), CLIENTE_1);

		assertThat(cita.idTatuador()).isEqualTo(2);
		assertThat(cita.activo()).isTrue();
		// Un CLIENTE siempre reserva para sí mismo, aunque mande otro idCliente
		assertThat(cita.idCliente()).isEqualTo(1);
	}

	@Test
	void alEditarNoCuentaLaPropiaCitaComoConflicto() {
		CitasEntity existente = new CitasEntity();
		existente.setIdCitas(10);
		existente.setCliente(cliente(1));
		when(citasRepository.findById(10)).thenReturn(Optional.of(existente));
		when(citasRepository.contarCitasActivasDelTatuadorEnFecha(FECHA, 2, 10)).thenReturn(0L);
		prepararReferencias(tatuador(2, true), tatuaje(3, null));

		servicio.actualizar(new CitaRequest(10, FECHA, null, 2, 3, true), CLIENTE_1);

		verify(citasRepository).contarCitasActivasDelTatuadorEnFecha(eq(FECHA), eq(2), eq(10));
		assertThat(existente.getFecha()).isEqualTo(FECHA);
	}

	@Test
	void unaCitaCanceladaNoCompruebaLaDisponibilidad() {
		prepararReferencias(tatuador(2, true), tatuaje(3, null));
		when(citasRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

		servicio.crear(new CitaRequest(null, FECHA, null, 2, 3, false), CLIENTE_1);

		verify(citasRepository, never()).contarCitasActivasDelTatuadorEnFecha(any(), any(), isNull());
	}

	@Test
	void rechazaUnTatuadorInactivo() {
		when(citasRepository.contarCitasActivasDelTatuadorEnFecha(FECHA, 3, null)).thenReturn(0L);
		when(clientesRepository.findById(1)).thenReturn(Optional.of(cliente(1)));
		when(tatuadoresRepository.findById(3)).thenReturn(Optional.of(tatuador(3, false)));

		assertThatThrownBy(() -> servicio.crear(new CitaRequest(null, FECHA, null, 3, 1, null), CLIENTE_1))
				.isInstanceOf(PeticionInvalidaException.class);
	}

	@Test
	void unClienteNoPuedeReservarElDisenoDeOtroCliente() {
		when(citasRepository.contarCitasActivasDelTatuadorEnFecha(FECHA, 2, null)).thenReturn(0L);
		prepararReferencias(tatuador(2, true), tatuaje(8, cliente(5)));

		assertThatThrownBy(() -> servicio.crear(new CitaRequest(null, FECHA, null, 2, 8, null), CLIENTE_1))
				.isInstanceOf(AccesoDenegadoException.class);
	}

	@Test
	void unClienteNoPuedeVerLaCitaDeOtro() {
		CitasEntity ajena = new CitasEntity();
		ajena.setIdCitas(20);
		ajena.setCliente(cliente(2));
		when(citasRepository.findById(20)).thenReturn(Optional.of(ajena));

		assertThatThrownBy(() -> servicio.obtener(20, CLIENTE_1)).isInstanceOf(AccesoDenegadoException.class);
	}

	@Test
	void cancelarMarcaLaCitaComoInactiva() {
		CitasEntity propia = new CitasEntity();
		propia.setIdCitas(30);
		propia.setActivo(true);
		propia.setCliente(cliente(1));
		when(citasRepository.findById(30)).thenReturn(Optional.of(propia));

		servicio.cancelar(30, CLIENTE_1);

		assertThat(propia.getActivo()).isFalse();
	}

	private void prepararReferencias(TatuadoresEntity tatuador, TatuajesEntity tatuaje) {
		when(clientesRepository.findById(1)).thenReturn(Optional.of(cliente(1)));
		when(tatuadoresRepository.findById(tatuador.getIdTatuadores())).thenReturn(Optional.of(tatuador));
		when(tatuajesRepository.findById(tatuaje.getIdTatuajes())).thenReturn(Optional.of(tatuaje));
	}

	private static ClientesEntity cliente(int id) {
		ClientesEntity c = new ClientesEntity();
		c.setIdClientes(id);
		return c;
	}

	private static TatuadoresEntity tatuador(int id, boolean activo) {
		TatuadoresEntity t = new TatuadoresEntity();
		t.setIdTatuadores(id);
		t.setActivo(activo);
		return t;
	}

	private static TatuajesEntity tatuaje(int id, ClientesEntity creador) {
		TatuajesEntity t = new TatuajesEntity();
		t.setIdTatuajes(id);
		t.setCreador(creador);
		return t;
	}
}
