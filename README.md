# DrawTattoo · Estudio de tatuajes

Aplicación web para un estudio de tatuajes. Los clientes consultan a los tatuadores y su galería, diseñan su tatuaje con un precio calculado al momento y reservan cita. Después pueden editar o cancelar esa cita desde su cuenta. El administrador del estudio gestiona tatuadores y clientes, y descarga informes en PDF.

Proyecto de Fin de Grado (DAW), refactorizado para dejarlo con una arquitectura por capas, autenticación JWT, validación, tests y despliegue con Docker.

| Capa | Tecnología |
|------|------------|
| Backend | Java 17 · Spring Boot 3.2 (Web, Data JPA, Security, OAuth2 Resource Server, Validation) · iText 7 |
| Frontend | Vue 3 · Vue Router 4 · Vue CLI 5 |
| Base de datos | MySQL 8 |
| Tests | JUnit 5 · Mockito · MockMvc · H2 (modo MySQL) |
| Despliegue | Docker Compose (MySQL + API + nginx) |

---

## Arquitectura

```
┌──────────────────────┐   HTTP/JSON + JWT    ┌──────────────────────────────┐   JPA    ┌──────────┐
│ Frontend Vue (nginx) │ ───────────────────▶ │ API REST Spring Boot         │ ───────▶ │ MySQL 8  │
│  src/api/cliente.js  │  /tiendaTattoos/*    │ controller → servicio → repo │          │          │
└──────────────────────┘                      └──────────────────────────────┘          └──────────┘
```

### Backend (`EstudioTattoo/`)

```
com.estudio
├── configuracion/   SecurityConfig: cadena de filtros, CORS, BCrypt, codificador y decodificador JWT
├── seguridad/       JwtService, UserDetailsService, usuario autenticado sacado del token
├── controller/      Controladores REST finos (validan con @Valid y delegan en el servicio)
├── servicio/        Interfaces de negocio
│   └── impl/        Reglas de negocio y transacciones (@Transactional)
├── repositories/    Spring Data JPA con consultas JPQL de filtros opcionales
├── entities/        Entidades JPA
├── dtos/            DTOs de salida (records); la contraseña nunca sale de la API
│   ├── request/     DTOs de entrada con Bean Validation
│   └── auth/        Login
├── excepciones/     Excepciones de dominio y GlobalExceptionHandler (@RestControllerAdvice)
└── utils/
```

- **Errores HTTP coherentes.** El `GlobalExceptionHandler` devuelve un JSON uniforme con `timestamp`, `status`, `error`, `mensaje`, `ruta` y `errores` por campo. Los códigos son: 400 validación o petición mal formada, 401 sin autenticar, 403 sin permiso, 404 no existe, 409 conflicto (email repetido o tatuador ocupado).
- **Informes PDF bajo demanda.** Se generan en memoria con iText y se descargan como adjunto. No se escribe nada en el disco del servidor.

### Frontend (`frontestudio/`)

- `src/api/cliente.js` es el único punto de acceso HTTP. Añade la URL base, el token `Bearer` y los mensajes de error que devuelve la API.
- `src/api/sesion.js` guarda el token y los datos públicos del usuario en `sessionStorage`. Las contraseñas nunca se guardan en el navegador.
- `src/api/servicios.js` reúne las llamadas por recurso: `authApi`, `clientesApi`, `tatuadoresApi`, `tatuajesApi`, `citasApi` e `imagenesApi`.
- El router protege `/user` y redirige al login si no hay sesión.

**URL de la API.** El cliente lee `VUE_APP_API_URL`, que se fija al compilar:

| Entorno | Valor | Fichero |
|---------|-------|---------|
| Desarrollo (`npm run serve`) | `http://localhost:8080/tiendaTattoos` | `.env.development` |
| Producción / Docker (`npm run build`) | *(vacía)* → ruta relativa `/tiendaTattoos` | — |

En producción la ruta relativa funciona porque nginx sirve el frontend y reenvía `/tiendaTattoos/*` al backend (ver `frontestudio/nginx.conf`). Así navegador y API comparten origen y no hace falta CORS. Para apuntar a una API en otro dominio, compila con `VUE_APP_API_URL=https://api.ejemplo.com/tiendaTattoos npm run build` o pasa el `build-arg` del mismo nombre al Dockerfile.

---

## Reglas de negocio

- **Precio del tatuaje.** Lo calcula siempre el servidor: 60 € base, +15 € si es a color, más un suplemento por tamaño (hasta 7 cm +5 €, hasta 15 cm +15 €, más de 15 cm +30 €). Cualquier precio enviado por el cliente se ignora.
- **Una cita activa por tatuador y día.** Dos tatuadores distintos pueden tener cita el mismo día, pero el mismo tatuador no. Un segundo intento devuelve `409`. El frontend consulta `GET /citas/ocupadas?tatuador={id}` para bloquear esos días.
- No se puede reservar con un tatuador inactivo (`400`) ni en una fecha pasada (`400`).
- **Diseños propios.** Un cliente puede reservar tatuajes del catálogo del estudio o diseños que haya creado él. Solo edita sus diseños mientras ningún otro cliente los use en una cita.
- **Privacidad de las citas.** Un cliente solo ve, edita y cancela sus propias citas. Cancelar es un borrado lógico (`activo = false`).

## Roles y endpoints

Todas las rutas cuelgan del context-path `/tiendaTattoos`.

| Método y ruta | Acceso |
|---------------|--------|
| `POST /auth/login` | Público. Devuelve `{ token, tipo, expiraEnSegundos, usuario }` |
| `POST /clientes` | Público (registro, siempre con rol CLIENTE) |
| `GET /tatuadores`, `GET /tatuajes`, `GET /imagenes` (+ `/{id}`) | Público, con filtros opcionales por query string |
| `POST /tatuajes/calcularPrecio` | Público |
| `GET/PUT /clientes/{id}`, `/citas/**`, `POST/PUT /tatuajes` | Usuario autenticado (CLIENTE solo sobre sus datos) |
| `GET /clientes`, `/informes/{clientes,tatuadores,tatuajes,citas}`, escritura en `/tatuadores` | ADMIN |

---

## Puesta en marcha

### Opción A · Docker Compose (recomendada)

Requiere Docker Desktop.

```powershell
Copy-Item .env.example .env   # edita contraseñas y JWT_SECRET
docker compose up --build
```

| Servicio | URL |
|----------|-----|
| Frontend | http://localhost:8081 |
| API | http://localhost:8080/tiendaTattoos |
| MySQL | `localhost:3307` (puerto del host configurable con `DB_HOST_PORT`) |

`BBDD.sql` se carga solo la primera vez, cuando el volumen está vacío. Para reiniciar los datos de ejemplo, ejecuta `docker compose down -v`.

Si quieres usar solo el MySQL del compose (`docker compose up db`) y arrancar el backend en local, pon en tu `.env` `DB_URL=jdbc:mysql://localhost:3307/estudio_tattoo?serverTimezone=UTC` (o el puerto que hayas puesto en `DB_HOST_PORT`).

### Opción B · En local

Requisitos: JDK 17, MySQL 8 y Node.js 20 o 22 LTS.

1. **Base de datos.** Ejecuta `BBDD.sql` en MySQL. Crea la base `estudio_tattoo` con datos de ejemplo. Al principio del script tienes, comentado, cómo crear un usuario dedicado.
2. **Configuración.** Copia `.env.example` como `.env` en la raíz y rellena `DB_*` y `JWT_SECRET`. El backend lo importa solo, con `spring.config.import`.
3. **Backend.**
   ```powershell
   cd EstudioTattoo
   .\mvnw.cmd spring-boot:run
   ```
4. **Frontend**, en otra terminal:
   ```powershell
   cd frontestudio
   npm install
   npm run serve     # http://localhost:8081
   ```

### Variables de entorno

| Variable | Descripción | Por defecto |
|----------|-------------|-------------|
| `DB_URL` | JDBC de MySQL | `jdbc:mysql://localhost:3306/estudio_tattoo?serverTimezone=UTC` |
| `DB_USER` / `DB_PASSWORD` | Credenciales de la aplicación | — |
| `SERVER_PORT` | Puerto del backend | `8080` |
| `JWT_SECRET` | Clave HMAC del JWT. **Obligatoria y de al menos 32 caracteres.** La aplicación no arranca sin ella | — |
| `JWT_EXPIRATION_MINUTES` | Validez del token | `60` |
| `CORS_ALLOWED_ORIGINS` | Orígenes permitidos, separados por comas | `http://localhost:8081` |
| `MYSQL_ROOT_PASSWORD` | Solo Docker: contraseña de root del contenedor MySQL | — |
| `DB_HOST_PORT` | Solo Docker: puerto de MySQL en el host | `3307` |
| `VUE_APP_API_URL` | Frontend, al compilar: URL base de la API | relativa `/tiendaTattoos` |

`.env` está en `.gitignore`. Nunca subas secretos al repositorio.

### Usuarios de ejemplo (solo desarrollo)

| Email | Contraseña | Rol |
|-------|------------|-----|
| `admin@estudiotattoo.com` | `Admin1234` | ADMIN |
| `juangarcia@example.com` | `clave123` | CLIENTE |
| `marialopez@example.com` | `password456` | CLIENTE |
| `pedromartinez@example.com` | `mipass` | CLIENTE |

Las contraseñas se guardan con BCrypt. Cámbialas o elimínalas antes de cualquier despliegue real.

---

## Tests

```powershell
cd EstudioTattoo
.\mvnw.cmd test
```

Los tests no necesitan MySQL. Usan H2 en memoria en modo MySQL con una copia del esquema y los datos de `BBDD.sql`, que está en `src/test/resources/schema-h2.sql`.

- `TatuajesServiceTest`: cálculo del precio y permisos de edición de diseños (Mockito).
- `CitasServiceTest`: una cita por tatuador y día, tatuador inactivo, diseños ajenos, privacidad y cancelación (Mockito).
- `ApiIntegrationTest`: pruebas de extremo a extremo con MockMvc. Cubre login JWT, acceso por rol, errores 400/401/403/404/409, informes PDF y la regla de disponibilidad.

Frontend: `npm run lint` y `npm run build`.

## Limitaciones conocidas y siguientes pasos

- Las respuestas 401 y 403 que genera el propio filtro de seguridad no llevan cuerpo JSON. Las del `GlobalExceptionHandler` sí.
- Si un cliente cancela una cita, su diseño se conserva. La cita cancelada sigue haciendo referencia a él como histórico y puede reutilizarse en otra reserva.
- No hay refresco de token: al caducar, el usuario vuelve a iniciar sesión.
- Las imágenes de la galería se guardan en base64 en la base de datos. Para producción convendría almacenarlas en un servicio de ficheros.
