package com.estudio.servicio.impl;

import java.io.ByteArrayOutputStream;
import java.util.List;
import java.util.function.Function;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.estudio.entities.CitasEntity;
import com.estudio.entities.ClientesEntity;
import com.estudio.entities.TatuadoresEntity;
import com.estudio.entities.TatuajesEntity;
import com.estudio.repositories.ICitasRepository;
import com.estudio.repositories.IClientesRepository;
import com.estudio.repositories.ITatuadoresRepository;
import com.estudio.repositories.ITatuajesRepository;
import com.estudio.servicio.IInformesService;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.property.UnitValue;

/**
 * Genera los informes PDF en memoria cuando se piden. Sustituye a la antigua
 * escritura en "..\\Registros\\*.pdf" en cada alta o modificación.
 */
@Service
@Transactional(readOnly = true)
public class InformesService implements IInformesService {

	private final IClientesRepository clientesRepository;
	private final ITatuadoresRepository tatuadoresRepository;
	private final ITatuajesRepository tatuajesRepository;
	private final ICitasRepository citasRepository;

	public InformesService(IClientesRepository clientesRepository, ITatuadoresRepository tatuadoresRepository,
			ITatuajesRepository tatuajesRepository, ICitasRepository citasRepository) {
		this.clientesRepository = clientesRepository;
		this.tatuadoresRepository = tatuadoresRepository;
		this.tatuajesRepository = tatuajesRepository;
		this.citasRepository = citasRepository;
	}

	@Override
	public byte[] informeClientes() {
		List<ClientesEntity> clientes = clientesRepository.findAll(Sort.by("idClientes"));
		return generar("Registro de clientes",
				new String[] { "Id", "Nombre", "Apellidos", "Teléfono", "Email", "Rol" },
				new float[] { 1, 3, 4, 3, 6, 2 }, clientes,
				c -> new Object[] { c.getIdClientes(), c.getNombre(), c.getApellidos(), c.getTelefono(), c.getEmail(),
						c.getRol() });
	}

	@Override
	public byte[] informeTatuadores() {
		List<TatuadoresEntity> tatuadores = tatuadoresRepository.findAll(Sort.by("idTatuadores"));
		return generar("Registro de tatuadores",
				new String[] { "Id", "Nombre", "Apellidos", "Email", "Especialidad", "Activo" },
				new float[] { 1, 3, 4, 6, 3, 2 }, tatuadores,
				t -> new Object[] { t.getIdTatuadores(), t.getNombre(), t.getApellidos(), t.getEmail(),
						t.getEspecialidad(), siNo(t.getActivo()) });
	}

	@Override
	public byte[] informeTatuajes() {
		List<TatuajesEntity> tatuajes = tatuajesRepository.findAll(Sort.by("idTatuajes"));
		return generar("Registro de tatuajes",
				new String[] { "Id", "Descripción", "Color", "Tamaño (cm)", "Precio (€)" },
				new float[] { 1, 6, 2, 3, 3 }, tatuajes,
				t -> new Object[] { t.getIdTatuajes(), t.getDescripcion(), siNo(t.getColor() != null && t.getColor() == 1),
						t.getTamano(), t.getPrecio() });
	}

	@Override
	public byte[] informeCitas() {
		List<CitasEntity> citas = citasRepository.findAll(Sort.by("fecha", "idCitas"));
		return generar("Registro de citas",
				new String[] { "Id", "Fecha", "Cliente", "Tatuador", "Tatuaje", "Precio (€)", "Activa" },
				new float[] { 1, 3, 4, 4, 5, 2, 2 }, citas,
				c -> new Object[] { c.getIdCitas(), c.getFecha(),
						c.getCliente().getNombre() + " " + c.getCliente().getApellidos(),
						c.getTatuador().getNombre() + " " + c.getTatuador().getApellidos(),
						c.getTatuajes().getDescripcion(), c.getTatuajes().getPrecio(), siNo(c.getActivo()) });
	}

	// ------------------------------------------------------------------

	private static <T> byte[] generar(String titulo, String[] cabeceras, float[] anchos, List<T> filas,
			Function<T, Object[]> columnas) {
		ByteArrayOutputStream salida = new ByteArrayOutputStream();
		try (Document documento = new Document(new PdfDocument(new PdfWriter(salida)))) {
			documento.setMargins(20, 20, 20, 20);
			documento.add(new Paragraph(titulo).setBold().setFontSize(14));

			Table tabla = new Table(UnitValue.createPercentArray(anchos)).useAllAvailableWidth();
			for (String cabecera : cabeceras) {
				tabla.addHeaderCell(new Cell().add(new Paragraph(cabecera).setBold()));
			}
			for (T fila : filas) {
				for (Object valor : columnas.apply(fila)) {
					tabla.addCell(new Cell().add(new Paragraph(texto(valor))));
				}
			}
			documento.add(tabla);
		}
		return salida.toByteArray();
	}

	private static String texto(Object valor) {
		return valor == null ? "" : valor.toString();
	}

	private static String siNo(Boolean valor) {
		return Boolean.TRUE.equals(valor) ? "Sí" : "No";
	}
}
