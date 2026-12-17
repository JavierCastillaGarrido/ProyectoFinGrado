package com.estudio.negocio.impl;

import java.io.FileNotFoundException;
import java.sql.SQLException;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.estudio.dao.IClientesDAO;
import com.estudio.dtos.ClientesDTO;
import com.estudio.dtos.request.ClienteActualizarRequest;
import com.estudio.dtos.request.ClienteRegistroRequest;
import com.estudio.entities.ClientesEntity;
import com.estudio.negocio.IClientesService;
import com.estudio.repositories.IClientesRepository;
import com.estudio.seguridad.UsuarioActual;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;

@Component
public class ClientesService implements IClientesService{
	
	String des = "..\\Registros\\RegistroDeClientes.pdf";
	
	@Autowired
	IClientesDAO clientesDAOImpl;
	
	@Autowired
	private IClientesRepository clientesRepository;

	@Autowired
	private PasswordEncoder passwordEncoder;
	
	
	@Override
	public List<ClientesDTO> buscarClientes(Integer id, String nombre, String apellidos, String telefono, String email)
			throws ClassNotFoundException, SQLException {
		
		return clientesDAOImpl.buscarClientes(id, nombre, apellidos, telefono, email);
		
	}

	@Override
	@Transactional
	public Integer insertarClientes(ClienteRegistroRequest datos) throws ClassNotFoundException, SQLException {
		
		String email = datos.email().trim().toLowerCase();
		if (clientesRepository.existsByEmail(email)) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe un cliente con ese email");
		}

		ClientesEntity ce = new ClientesEntity(datos.nombre().trim(), datos.apellidos().trim(),
				vacioANull(datos.telefono()), email, passwordEncoder.encode(datos.password()));
		ce.setRol(UsuarioActual.ROL_CLIENTE);
		clientesRepository.save(ce);
		
		generarPdfSinBloquear();
		
		return ce.getIdClientes();
	}

	@Override
	@Transactional
	public ClientesDTO actualizarClientes(ClienteActualizarRequest datos) throws ClassNotFoundException, SQLException {

		ClientesEntity ce = clientesRepository.findById(datos.idClientes())
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cliente no encontrado"));

		String email = datos.email().trim().toLowerCase();
		if (clientesRepository.existsByEmailAndIdClientesNot(email, ce.getIdClientes())) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe un cliente con ese email");
		}

		ce.setNombre(datos.nombre().trim());
		ce.setApellidos(datos.apellidos().trim());
		ce.setTelefono(vacioANull(datos.telefono()));
		ce.setEmail(email);
		if (datos.password() != null && !datos.password().isBlank()) {
			ce.setPassword(passwordEncoder.encode(datos.password()));
		}
		clientesRepository.save(ce);
		
		generarPdfSinBloquear();
		
		return ClientesDTO.desde(ce);
		
	}

	private static String vacioANull(String valor) {
		return (valor == null || valor.isBlank()) ? null : valor.trim();
	}

	private void generarPdfSinBloquear() {
		try {
			generarPdfClientes(clientesRepository.findAll());
		}catch (Exception e) {
			e.printStackTrace();
		}
	}
	
	private void generarPdfClientes(Iterable<ClientesEntity> clientes) throws FileNotFoundException {
		PdfWriter writer = new PdfWriter(des);
		PdfDocument pdfDoc = new PdfDocument(writer);
		Document document = new Document(pdfDoc);
		
		document.setMargins(20, 20, 20, 20);
		float[] columnWidths = {1,4,10,2};
		Table table = new Table(columnWidths);
		table.setWidth(200);
		
		document.add(new Paragraph("Registro de Clientes: "));
		
		table.addHeaderCell(new Cell().add(new Paragraph("Id Cliente")));
	    table.addHeaderCell(new Cell().add(new Paragraph("Nombre")));
	    table.addHeaderCell(new Cell().add(new Paragraph("Apellidos")));
	    table.addHeaderCell(new Cell().add(new Paragraph("Teléfono")));
	    table.addHeaderCell(new Cell().add(new Paragraph("Correo")));
	    
	    for (ClientesEntity cliente : clientes) {
	        table.addCell(new Cell().add(new Paragraph(cliente.getIdClientes().toString())));
	        table.addCell(new Cell().add(new Paragraph(cliente.getNombre())));
	        table.addCell(new Cell().add(new Paragraph(cliente.getApellidos() )));
	        table.addCell(new Cell().add(new Paragraph(cliente.getTelefono() )));
	        table.addCell(new Cell().add(new Paragraph(cliente.getEmail() )));
	    }
	    
	    document.add(table);
	    
		document.close();
	}

}
