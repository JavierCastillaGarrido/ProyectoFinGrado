package com.estudio.servicio;

import java.util.List;

import com.estudio.dtos.ClientesDTO;
import com.estudio.dtos.request.ClienteActualizarRequest;
import com.estudio.dtos.request.ClienteRegistroRequest;
import com.estudio.seguridad.UsuarioAutenticado;

public interface IClientesService {

	List<ClientesDTO> buscar(Integer id, String nombre, String apellidos, String telefono, String email);

	ClientesDTO obtener(Integer id, UsuarioAutenticado usuario);

	/** Alta pública: contraseña cifrada con BCrypt y rol CLIENTE. */
	ClientesDTO registrar(ClienteRegistroRequest datos);

	/** Conserva la contraseña y el rol si no se envía una nueva contraseña. */
	ClientesDTO actualizar(ClienteActualizarRequest datos, UsuarioAutenticado usuario);
}
