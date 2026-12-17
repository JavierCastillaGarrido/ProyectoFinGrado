package com.estudio.negocio;

import java.sql.SQLException;
import java.util.List;

import com.estudio.dtos.ClientesDTO;
import com.estudio.dtos.request.ClienteActualizarRequest;
import com.estudio.dtos.request.ClienteRegistroRequest;

public interface IClientesService {

	public List<ClientesDTO> buscarClientes(Integer id, String nombre, String apellidos, String telefono, String email) throws ClassNotFoundException, SQLException;

	/** Registra un cliente con la contraseña cifrada (BCrypt) y rol CLIENTE. Devuelve el id creado. */
	public Integer insertarClientes(ClienteRegistroRequest datos) throws ClassNotFoundException, SQLException;

	/** Actualiza los datos del cliente; conserva contraseña y rol si no se envía una nueva contraseña. */
	public ClientesDTO actualizarClientes(ClienteActualizarRequest datos) throws ClassNotFoundException, SQLException;

}
