package com.estudio.excepciones;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import jakarta.servlet.http.HttpServletRequest;

/**
 * Traduce las excepciones a códigos HTTP correctos con un cuerpo JSON común.
 * Los 401/403 del filtro de seguridad (sin token o sin rol) los gestiona
 * Spring Security antes de llegar aquí.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

	private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

	// ------------------------------- 400 -------------------------------

	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<ErrorResponse> validacion(MethodArgumentNotValidException ex, HttpServletRequest req) {
		Map<String, String> errores = new LinkedHashMap<>();
		for (FieldError fe : ex.getBindingResult().getFieldErrors()) {
			errores.putIfAbsent(fe.getField(), fe.getDefaultMessage());
		}
		ex.getBindingResult().getGlobalErrors()
				.forEach(ge -> errores.putIfAbsent(ge.getObjectName(), ge.getDefaultMessage()));
		return construir(HttpStatus.BAD_REQUEST, "Hay campos con datos no válidos", req, errores);
	}

	@ExceptionHandler(HandlerMethodValidationException.class)
	public ResponseEntity<ErrorResponse> validacionParametros(HandlerMethodValidationException ex,
			HttpServletRequest req) {
		Map<String, String> errores = new LinkedHashMap<>();
		ex.getAllValidationResults().forEach(r -> r.getResolvableErrors().forEach(
				e -> errores.putIfAbsent(r.getMethodParameter().getParameterName(), e.getDefaultMessage())));
		return construir(HttpStatus.BAD_REQUEST, "Hay parámetros no válidos", req, errores);
	}

	@ExceptionHandler(HttpMessageNotReadableException.class)
	public ResponseEntity<ErrorResponse> cuerpoIlegible(HttpMessageNotReadableException ex, HttpServletRequest req) {
		return construir(HttpStatus.BAD_REQUEST,
				"El cuerpo de la petición no es un JSON válido o tiene tipos incorrectos", req, null);
	}

	@ExceptionHandler(MethodArgumentTypeMismatchException.class)
	public ResponseEntity<ErrorResponse> tipoIncorrecto(MethodArgumentTypeMismatchException ex,
			HttpServletRequest req) {
		return construir(HttpStatus.BAD_REQUEST, "Valor no válido para el parámetro", req,
				Map.of(ex.getName(), "Valor no válido: " + ex.getValue()));
	}

	@ExceptionHandler(MissingServletRequestParameterException.class)
	public ResponseEntity<ErrorResponse> parametroAusente(MissingServletRequestParameterException ex,
			HttpServletRequest req) {
		return construir(HttpStatus.BAD_REQUEST, "Falta un parámetro obligatorio", req,
				Map.of(ex.getParameterName(), "Es obligatorio"));
	}

	@ExceptionHandler(PeticionInvalidaException.class)
	public ResponseEntity<ErrorResponse> peticionInvalida(PeticionInvalidaException ex, HttpServletRequest req) {
		return construir(HttpStatus.BAD_REQUEST, ex.getMessage(), req, null);
	}

	// --------------------------- 403 / 404 / 405 / 409 ---------------------------

	@ExceptionHandler(AccesoDenegadoException.class)
	public ResponseEntity<ErrorResponse> accesoDenegado(AccesoDenegadoException ex, HttpServletRequest req) {
		return construir(HttpStatus.FORBIDDEN, ex.getMessage(), req, null);
	}

	@ExceptionHandler(RecursoNoEncontradoException.class)
	public ResponseEntity<ErrorResponse> noEncontrado(RecursoNoEncontradoException ex, HttpServletRequest req) {
		return construir(HttpStatus.NOT_FOUND, ex.getMessage(), req, null);
	}

	@ExceptionHandler(NoResourceFoundException.class)
	public ResponseEntity<ErrorResponse> rutaInexistente(NoResourceFoundException ex, HttpServletRequest req) {
		return construir(HttpStatus.NOT_FOUND, "Ruta no encontrada", req, null);
	}

	@ExceptionHandler(HttpRequestMethodNotSupportedException.class)
	public ResponseEntity<ErrorResponse> metodoNoPermitido(HttpRequestMethodNotSupportedException ex,
			HttpServletRequest req) {
		return construir(HttpStatus.METHOD_NOT_ALLOWED, "Método " + ex.getMethod() + " no permitido en esta ruta",
				req, null);
	}

	@ExceptionHandler(ConflictoException.class)
	public ResponseEntity<ErrorResponse> conflicto(ConflictoException ex, HttpServletRequest req) {
		return construir(HttpStatus.CONFLICT, ex.getMessage(), req, null);
	}

	@ExceptionHandler(DataIntegrityViolationException.class)
	public ResponseEntity<ErrorResponse> integridad(DataIntegrityViolationException ex, HttpServletRequest req) {
		log.warn("Violación de integridad en {}: {}", req.getRequestURI(), ex.getMostSpecificCause().getMessage());
		return construir(HttpStatus.CONFLICT, "La operación viola una restricción de datos (duplicado o referencia)",
				req, null);
	}

	@ExceptionHandler(ResponseStatusException.class)
	public ResponseEntity<ErrorResponse> estado(ResponseStatusException ex, HttpServletRequest req) {
		return construir(ex.getStatusCode(), ex.getReason(), req, null);
	}

	@ExceptionHandler(AuthenticationException.class)
	public ResponseEntity<ErrorResponse> noAutenticado(AuthenticationException ex, HttpServletRequest req) {
		return construir(HttpStatus.UNAUTHORIZED, "Se requiere autenticación", req, null);
	}

	// ------------------------------- 500 -------------------------------

	@ExceptionHandler(Exception.class)
	public ResponseEntity<ErrorResponse> inesperado(Exception ex, HttpServletRequest req) {
		log.error("Error no controlado en {} {}", req.getMethod(), req.getRequestURI(), ex);
		return construir(HttpStatus.INTERNAL_SERVER_ERROR, "Error interno del servidor", req, null);
	}

	private ResponseEntity<ErrorResponse> construir(HttpStatusCode status, String mensaje, HttpServletRequest req,
			Map<String, String> errores) {
		String error = (status instanceof HttpStatus hs) ? hs.getReasonPhrase() : String.valueOf(status.value());
		ErrorResponse body = new ErrorResponse(Instant.now(), status.value(), error, mensaje, req.getRequestURI(),
				errores);
		return ResponseEntity.status(status).body(body);
	}
}
