package com.estudio.controller;

import java.time.LocalDate;
import java.util.function.Supplier;

import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.estudio.servicio.IInformesService;

/** Descarga de informes PDF generados al vuelo. Solo ADMIN (SecurityConfig). */
@RestController
@RequestMapping("/informes")
public class InformesController {

	private final IInformesService informesService;

	public InformesController(IInformesService informesService) {
		this.informesService = informesService;
	}

	@GetMapping("/clientes")
	public ResponseEntity<byte[]> clientes() {
		return pdf("clientes", informesService::informeClientes);
	}

	@GetMapping("/tatuadores")
	public ResponseEntity<byte[]> tatuadores() {
		return pdf("tatuadores", informesService::informeTatuadores);
	}

	@GetMapping("/tatuajes")
	public ResponseEntity<byte[]> tatuajes() {
		return pdf("tatuajes", informesService::informeTatuajes);
	}

	@GetMapping("/citas")
	public ResponseEntity<byte[]> citas() {
		return pdf("citas", informesService::informeCitas);
	}

	private static ResponseEntity<byte[]> pdf(String nombre, Supplier<byte[]> generador) {
		byte[] contenido = generador.get();
		String fichero = "informe-" + nombre + "-" + LocalDate.now() + ".pdf";
		return ResponseEntity.ok()
				.contentType(MediaType.APPLICATION_PDF)
				.header(HttpHeaders.CONTENT_DISPOSITION,
						ContentDisposition.attachment().filename(fichero).build().toString())
				.contentLength(contenido.length)
				.body(contenido);
	}
}
