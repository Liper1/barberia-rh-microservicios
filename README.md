# Sistema de Agenda para Barbería

**Asignatura:** Desarrollo FullStack 1  
**Integrantes:** Felipe Riquelme Montt · Alexander Heredia

## Descripción

Sistema de agendamiento para una barbería desarrollado con arquitectura de microservicios usando Spring Boot. Permite gestionar clientes, barberos, servicios, citas y pagos de forma independiente, con comunicación entre servicios mediante WebClient y un API Gateway centralizado.

## Tecnologías implementadas

- **Spring Boot 3.5.13** + **Java 21**
- **Spring Data JPA** + **MySQL** — persistencia por microservicio
- **Spring HATEOAS** — respuestas con links de navegación (`self`, `eliminar`, `todos`)
- **SpringDoc OpenAPI 2.8.0 (Swagger)** — documentación automática por servicio y **centralizada en el Gateway** (`http://localhost:9090/swagger-ui.html`)
- **Spring Validation** — validaciones en modelos (`@NotBlank`, `@NotNull`, `@Email`, `@Min`, `@Max`)
- **WebClient** — comunicación entre microservicios (citas, pagos, recordatorios, reseñas)
- **@Scheduled** — procesamiento automático de recordatorios cada hora
- **Spring Cloud Gateway** — punto de entrada único en puerto 9090, **valida el token JWT** y aplica los permisos por rol antes de enrutar
- **Spring Security + JWT** — autenticación en service-auth (puerto 8091), token verificado en el gateway
- **CORS global** — configurado en todos los servicios vía `WebConfig`
- **GlobalExceptionHandler** — manejo centralizado de errores (404, 400)

---

## Microservicios

| Microservicio       | Funcionalidad                                      | Puerto | Base de Datos   |
|---------------------|----------------------------------------------------|--------|-----------------|
| service-clientes      | Registro y gestión de clientes                              | 8081   | db_clientes      |
| service-barberos      | Gestión de barberos, especialidades y horarios              | 8082   | db_barberos      |
| service-servicios     | Catálogo de servicios y categorías                          | 8083   | db_servicios     |
| service-citas         | Agendamiento de citas (consume clientes, barberos, servicios) | 8084 | db_citas       |
| service-pagos         | Registro de pagos asociados a citas                         | 8085   | db_pagos         |
| service-recordatorios | Recordatorios de citas (consume citas y clientes)           | 8086   | db_recordatorios |
| service-herramientas  | Gestión de herramientas del local                           | 8087   | db_herramientas  |
| service-productos     | Gestión de productos de venta                               | 8088   | db_productos     |
| service-resenas       | Reseñas de clientes (consume clientes, barberos y citas)    | 8089   | db_resenas       |
| service-mobiliario    | Gestión del mobiliario del local                            | 8090   | db_mobiliario    |
| service-auth          | Autenticación y gestión de usuarios                  | 8091   | db_auth          |
| api-gateway           | Punto de entrada único para todos los servicios             | 9090   | —                |

---

## Requisitos

- Java 21
- Maven 3.8+
- XAMPP con MySQL corriendo en `localhost:3306` (usuario: `root`, contraseña vacía)
- VS Code con **Spring Boot Extension Pack** instalado

---

## Paso 1 — Importar las bases de datos

Las bases de datos con datos de prueba se encuentran en la carpeta `base_de_datos/`.

1. Iniciar XAMPP y activar el módulo **MySQL**
2. Abrir `http://localhost/phpmyadmin`
3. Para cada archivo `.sql` de la carpeta `base_de_datos/`:
   - Clic en **Nueva** en el panel izquierdo
   - Escribir el nombre de la base de datos (`db_clientes`, `db_barberos`, etc.) y hacer clic en **Crear**
   - Entrar a la base de datos recién creada → pestaña **Importar**
   - Seleccionar el archivo `.sql` correspondiente → clic en **Importar**

Repetir para las **11 bases de datos**: `db_clientes`, `db_barberos`, `db_servicios`, `db_citas`, `db_pagos`, `db_recordatorios`, `db_herramientas`, `db_productos`, `db_resenas`, `db_mobiliario`, `db_auth`.

---

## Paso 2 — Ejecutar los microservicios

1. Abrir el proyecto en **VS Code**
2. En el panel lateral izquierdo abrir la vista **Spring Boot Dashboard**
3. Iniciar los servicios en el siguiente orden haciendo clic en el botón ▶ de cada uno:
   - `service-clientes` (puerto 8081)
   - `service-barberos` (puerto 8082)
   - `service-servicios` (puerto 8083)
   - `service-pagos` (puerto 8085)
   - `service-citas` (puerto 8084)
   - `service-recordatorios` (puerto 8086)
   - `service-herramientas` (puerto 8087)
   - `service-productos` (puerto 8088)
   - `service-resenas` (puerto 8089)
   - `service-mobiliario` (puerto 8090)
   - `service-auth` (puerto 8091)
   - `gateway` (puerto 9090)

Todos los endpoints se consumen a través del API Gateway: `http://localhost:9090`

---

## Documentación Swagger

### Swagger centralizado (recomendado)

Con el gateway corriendo, toda la documentación se consulta desde un solo lugar:

```
http://localhost:9090/swagger-ui.html
```

En la esquina superior derecha aparece el menú **"Select a definition"**, que permite cambiar entre los 11 microservicios y probar sus endpoints con **Try it out** sin salir de la página.

> Si un microservicio no está levantado, su definición mostrará error al seleccionarla — basta con iniciar ese servicio.

### Swagger individual por microservicio

Cada servicio también expone su propia interfaz Swagger y su especificación OpenAPI (JSON):

| Microservicio       | Swagger UI                              | Especificación OpenAPI (JSON)                  |
|---------------------|------------------------------------------|------------------------------------------------|
| service-clientes      | http://localhost:8081/swagger-ui.html  | http://localhost:9090/clientes/v3/api-docs      |
| service-barberos      | http://localhost:8082/swagger-ui.html  | http://localhost:9090/barberos/v3/api-docs      |
| service-servicios     | http://localhost:8083/swagger-ui.html  | http://localhost:9090/servicios/v3/api-docs     |
| service-citas         | http://localhost:8084/swagger-ui.html  | http://localhost:9090/citas/v3/api-docs         |
| service-pagos         | http://localhost:8085/swagger-ui.html  | http://localhost:9090/pagos/v3/api-docs         |
| service-recordatorios | http://localhost:8086/swagger-ui.html  | http://localhost:9090/recordatorios/v3/api-docs |
| service-herramientas  | http://localhost:8087/swagger-ui.html  | http://localhost:9090/herramientas/v3/api-docs  |
| service-productos     | http://localhost:8088/swagger-ui.html  | http://localhost:9090/productos/v3/api-docs     |
| service-resenas       | http://localhost:8089/swagger-ui.html  | http://localhost:9090/resenas/v3/api-docs       |
| service-mobiliario    | http://localhost:8090/swagger-ui.html  | http://localhost:9090/mobiliario/v3/api-docs    |
| service-auth          | http://localhost:8091/swagger-ui.html  | http://localhost:9090/aut/v3/api-docs           |

### Qué se puede probar desde Swagger

- **CRUD completo** de cada recurso con los JSON de ejemplo precargados (`@Schema`)
- **Validaciones**: enviar un JSON vacío en un POST devuelve `400 Bad Request` con el detalle de cada campo obligatorio
- **Errores**: buscar un ID inexistente devuelve `404` con el formato de `ErrorResponse`
- **Login JWT**: en "Servicio Autenticación" → `POST /aut/login` con `admin` / `admin123` retorna el token

---

## Autenticación y permisos (JWT en el Gateway)

El gateway valida el token en **toda** petición antes de reenviarla al microservicio. El token se genera en el login y se firma con un secreto compartido entre `service-auth` y el gateway.

**Reglas de acceso:**

| Petición                                   | Resultado            |
|--------------------------------------------|----------------------|
| `/aut/login`, `/aut/registrar`, `/aut/refresh` y Swagger | Público (sin token) |
| `GET` de servicios, barberos, `citas/ocupadas`, `citas/estados`, `pagos/metodos` | Público |
| Cualquier otra ruta sin token o token inválido | `401` `{"mensaje": ...}` |
| Rol `ADMIN`                                | Todo permitido       |
| Rol `BARBERO`                              | Solo `GET` de servicios, barberos, citas y pagos |
| Rol `CLIENTE`                              | `POST citas`, `POST pagos`, `GET` de sus citas, pagos y ficha |
| Cualquier otro caso                        | `403` `{"mensaje": ...}` |

El detalle completo está en `CONTRATO-FRONT.md`.

**Cómo enviar el token desde Swagger:**

1. Abrir `http://localhost:9090/swagger-ui.html`
2. En "Servicio Autenticación" ejecutar `POST /aut/login` con `{"correo": "admin@duoc.cl", "clave": "admin123"}` y copiar el `accessToken`
3. Seleccionar el servicio a probar (ej: Clientes) y hacer clic en el botón **Authorize** 🔓 (arriba a la derecha)
4. Pegar el token (sin escribir `Bearer`, se agrega solo) → **Authorize** → **Close**
5. Ejecutar los endpoints; Swagger enviará `Authorization: Bearer <token>` automáticamente

**Cómo enviar el token desde Postman:** agregar el header `Authorization: Bearer <token>` en cada petición protegida.

---

## Cómo levantar para la web (EP3)

La web Next.js (`http://localhost:3000`) usa solo 7 procesos; el resto no hace falta.

1. MySQL de XAMPP encendido (root sin clave). Las bases se crean solas y se llenan con datos mínimos si están vacías.
2. Compilar cada uno: `./mvnw -DskipTests package` dentro de su carpeta.
3. Levantar en este orden: `service-clientes` (8081), `service-barberos` (8082), `service-servicios` (8083), `service-citas` (8084), `service-pagos` (8085), `service-auth` (8091) y `gateway` (9090). Ejemplo: `java -Xmx256m -jar target/service-clientes-0.0.1-SNAPSHOT.jar`.
4. La web llama a `http://localhost:9090/api/v1/...` (contrato en `CONTRATO-FRONT.md`).

Cuentas:

| Correo | Clave | Rol |
|---|---|---|
| admin@duoc.cl | admin123 | ADMIN |
| barbero@duoc.cl | barbero1 | BARBERO (vinculado al barbero con ese email) |
| cliente@gmail.com | cliente1 | CLIENTE (su ficha en clientes se crea en el primer login) |

Tarjeta de prueba rechazada: `4000000000000002`; cualquier otra de 16 dígitos se aprueba.

---

## Endpoints y datos de prueba (Postman)

> Usar base URL: `http://localhost:9090`

### Clientes (`/clientes`)

| Método | Ruta                    | Descripción               |
|--------|-------------------------|---------------------------|
| GET    | /clientes               | Listar todos              |
| GET    | /clientes/{id}          | Buscar por ID             |
| GET    | /clientes/rut/{rut}     | Buscar por RUT            |
| POST   | /clientes               | Crear cliente             |
| PUT    | /clientes/{id}          | Actualizar cliente        |
| DELETE | /clientes/{id}          | Eliminar cliente          |
| GET    | /clientes/tipos         | Listar tipos de cliente   |
| POST   | /clientes/tipos         | Crear tipo de cliente     |

**POST /clientes/tipos**
```json
{ "nombre": "Regular" }
```

**POST /clientes**
```json
{
  "rut": "12345678-9",
  "nombres": "Juan",
  "apellidos": "Pérez",
  "telefono": "+56912345678",
  "email": "juan@correo.com",
  "fechaRegistro": "2025-05-10",
  "tipoCliente": { "id": 1 }
}
```

---

### Barberos (`/barberos`)

| Método | Ruta                          | Descripción               |
|--------|-------------------------------|---------------------------|
| GET    | /barberos                     | Listar todos              |
| GET    | /barberos/activos             | Listar barberos activos   |
| GET    | /barberos/{id}                | Buscar por ID             |
| POST   | /barberos                     | Crear barbero             |
| PUT    | /barberos/{id}                | Actualizar barbero        |
| DELETE | /barberos/{id}                | Eliminar barbero          |
| GET    | /barberos/{id}/horarios       | Ver horarios del barbero  |
| POST   | /barberos/{id}/horarios       | Agregar horario           |
| DELETE | /barberos/horarios/{id}       | Eliminar horario          |
| GET    | /barberos/especialidades      | Listar especialidades     |
| POST   | /barberos/especialidades      | Crear especialidad        |

**POST /barberos/especialidades**
```json
{ "nombre": "Corte clásico" }
```

**POST /barberos**
```json
{
  "rut": "98765432-1",
  "nombres": "Carlos",
  "apellidos": "González",
  "telefono": "+56987654321",
  "email": "carlos@barberia.com",
  "activo": true,
  "especialidad": { "id": 1 }
}
```

**POST /barberos/{id}/horarios**
```json
{
  "diaSemana": "LUNES",
  "horaInicio": "09:00",
  "horaFin": "18:00"
}
```

---

### Servicios (`/servicios`)

| Método | Ruta                        | Descripción               |
|--------|-----------------------------|---------------------------|
| GET    | /servicios                  | Listar todos              |
| GET    | /servicios/activos          | Listar servicios activos  |
| GET    | /servicios/{id}             | Buscar por ID             |
| POST   | /servicios                  | Crear servicio            |
| PUT    | /servicios/{id}             | Actualizar servicio       |
| DELETE | /servicios/{id}             | Eliminar servicio         |
| GET    | /servicios/categorias       | Listar categorías         |
| POST   | /servicios/categorias       | Crear categoría           |

**POST /servicios/categorias**
```json
{ "nombre": "Cortes" }
```

**POST /servicios**
```json
{
  "nombre": "Corte de cabello",
  "descripcion": "Corte clásico con tijera",
  "duracion": 30,
  "precio": 8000,
  "activo": true,
  "categoria": { "id": 1 }
}
```

---

### Citas (`/citas`)

| Método | Ruta                          | Descripción               |
|--------|-------------------------------|---------------------------|
| GET    | /citas                        | Listar todos              |
| GET    | /citas/{id}                   | Buscar por ID             |
| GET    | /citas/cliente/{clienteId}    | Citas de un cliente       |
| GET    | /citas/barbero/{barberoId}    | Citas de un barbero       |
| GET    | /citas/estado/{estadoId}      | Citas por estado          |
| POST   | /citas                        | Crear cita (genera recordatorio automático 24h antes) |
| PUT    | /citas/{id}                   | Actualizar cita           |
| PUT    | /citas/{id}/estado/{estadoId} | Cambiar estado de cita    |
| DELETE | /citas/{id}                   | Eliminar cita             |
| GET    | /citas/estados                | Listar estados de cita    |
| POST   | /citas/estados                | Crear estado de cita      |

**POST /citas/estados**
```json
{ "nombre": "Pendiente" }
```

**POST /citas**
```json
{
  "clienteId": 1,
  "barberoId": 1,
  "servicioId": 1,
  "fechaHora": "2025-05-20T10:00:00",
  "observaciones": "Primera visita",
  "estadoCita": { "id": 1 }
}
```

---

### Pagos (`/pagos`)

| Método | Ruta                          | Descripción               |
|--------|-------------------------------|---------------------------|
| GET    | /pagos                        | Listar todos              |
| GET    | /pagos/{id}                   | Buscar por ID             |
| GET    | /pagos/cita/{citaId}          | Pagos de una cita         |
| GET    | /pagos/estado/{estadoId}      | Pagos por estado          |
| POST   | /pagos                        | Registrar pago            |
| PUT    | /pagos/{id}                   | Actualizar pago           |
| PUT    | /pagos/{id}/estado/{estadoId} | Cambiar estado de pago    |
| DELETE | /pagos/{id}                   | Eliminar pago             |
| GET    | /pagos/estados                | Listar estados de pago    |
| POST   | /pagos/estados                | Crear estado de pago      |
| GET    | /pagos/metodos                | Listar métodos de pago    |
| POST   | /pagos/metodos                | Crear método de pago      |

**POST /pagos/estados**
```json
{ "nombre": "Pendiente" }
```

**POST /pagos/metodos**
```json
{ "nombre": "Efectivo" }
```

**POST /pagos**
```json
{
  "citaId": 1,
  "monto": 8000,
  "fechaPago": "2025-05-20T10:30:00",
  "observaciones": "Pago en efectivo",
  "metodoPago": { "id": 1 },
  "estadoPago": { "id": 1 }
}
```

---

### Recordatorios (`/recordatorios`)

> Los recordatorios se crean **automáticamente** al crear una cita con `fechaEnvio = fechaHora - 24 horas`. El servicio los procesa cada 1 hora y marca como enviados los que ya vencieron.

| Método | Ruta                                   | Descripción               |
|--------|----------------------------------------|---------------------------|
| GET    | /recordatorios                         | Listar todos              |
| GET    | /recordatorios/{id}                    | Buscar por ID             |
| GET    | /recordatorios/cita/{citaId}           | Por cita                  |
| GET    | /recordatorios/cliente/{clienteId}     | Por cliente               |
| GET    | /recordatorios/pendientes              | No enviados aún           |
| POST   | /recordatorios                         | Crear                     |
| PUT    | /recordatorios/{id}                    | Actualizar                |
| PUT    | /recordatorios/{id}/marcar-enviado     | Marcar como enviado       |
| DELETE | /recordatorios/{id}                    | Eliminar                  |
| GET    | /recordatorios/tipos                   | Listar tipos              |
| POST   | /recordatorios/tipos                   | Crear tipo                |

**POST /recordatorios/tipos**
```json
{ "nombre": "Email" }
```

**POST /recordatorios**
```json
{
  "citaId": 1,
  "clienteId": 1,
  "mensaje": "Recuerda tu cita mañana a las 10:00",
  "fechaEnvio": "2026-05-19T09:00:00",
  "tipoRecordatorio": { "id": 1 }
}
```

---

### Herramientas (`/herramientas`)

| Método | Ruta                              | Descripción               |
|--------|-----------------------------------|---------------------------|
| GET    | /herramientas                     | Listar todas              |
| GET    | /herramientas/activas             | Solo activas              |
| GET    | /herramientas/{id}                | Buscar por ID             |
| POST   | /herramientas                     | Crear                     |
| PUT    | /herramientas/{id}                | Actualizar                |
| DELETE | /herramientas/{id}                | Eliminar                  |
| GET    | /herramientas/categorias          | Listar categorías         |
| POST   | /herramientas/categorias          | Crear categoría           |
| GET    | /herramientas/estados             | Listar estados            |
| POST   | /herramientas/estados             | Crear estado              |

**POST /herramientas**
```json
{
  "nombre": "Máquina Inalámbrica Pro",
  "descripcion": "Máquina de corte profesional inalámbrica",
  "marca": "Wahl",
  "modelo": "Senior Cordless",
  "fechaAdquisicion": "2024-01-15",
  "categoriaHerramienta": { "id": 1 },
  "estadoHerramienta": { "id": 1 }
}
```

---

### Productos (`/productos`)

| Método | Ruta                              | Descripción               |
|--------|-----------------------------------|---------------------------|
| GET    | /productos                        | Listar todos              |
| GET    | /productos/activos                | Solo activos              |
| GET    | /productos/{id}                   | Buscar por ID             |
| POST   | /productos                        | Crear                     |
| PUT    | /productos/{id}                   | Actualizar                |
| DELETE | /productos/{id}                   | Eliminar                  |
| GET    | /productos/categorias             | Listar categorías         |
| POST   | /productos/categorias             | Crear categoría           |

**POST /productos**
```json
{
  "nombre": "Cera Mate Strong",
  "descripcion": "Cera de fijación fuerte con acabado mate",
  "precio": 5990.00,
  "stock": 25,
  "categoriaProducto": { "id": 1 }
}
```

---

### Reseñas (`/resenas`)

| Método | Ruta                              | Descripción               |
|--------|-----------------------------------|---------------------------|
| GET    | /resenas                          | Listar todas              |
| GET    | /resenas/{id}                     | Buscar por ID             |
| GET    | /resenas/barbero/{barberoId}      | Por barbero               |
| GET    | /resenas/cliente/{clienteId}      | Por cliente               |
| GET    | /resenas/aprobadas                | Solo aprobadas            |
| POST   | /resenas                          | Crear reseña              |
| PUT    | /resenas/{id}                     | Actualizar                |
| PUT    | /resenas/{id}/aprobar             | Aprobar reseña            |
| PUT    | /resenas/{id}/rechazar            | Rechazar reseña           |
| DELETE | /resenas/{id}                     | Eliminar                  |

**POST /resenas**
```json
{
  "clienteId": 1,
  "barberoId": 1,
  "citaId": 1,
  "puntuacion": 5,
  "comentario": "Excelente servicio, el corte quedó perfecto",
  "fechaResena": "2026-05-20T11:00:00"
}
```

---

### Mobiliario (`/mobiliario`)

| Método | Ruta                              | Descripción               |
|--------|-----------------------------------|---------------------------|
| GET    | /mobiliario                       | Listar todo               |
| GET    | /mobiliario/activo                | Solo activos              |
| GET    | /mobiliario/{id}                  | Buscar por ID             |
| POST   | /mobiliario                       | Crear                     |
| PUT    | /mobiliario/{id}                  | Actualizar                |
| DELETE | /mobiliario/{id}                  | Eliminar                  |
| GET    | /mobiliario/categorias            | Listar categorías         |
| POST   | /mobiliario/categorias            | Crear categoría           |
| GET    | /mobiliario/estados               | Listar estados            |
| POST   | /mobiliario/estados               | Crear estado              |

**POST /mobiliario**
```json
{
  "nombre": "Silla Barbero Clásica 3",
  "descripcion": "Silla hidráulica reclinable para barbero",
  "marca": "Takara Belmont",
  "modelo": "Empress",
  "fechaAdquisicion": "2024-06-01",
  "categoriaMobiliario": { "id": 1 },
  "estadoMobiliario": { "id": 1 }
}
```

---

### Autenticación (`/aut`)

> Servicio de autenticación independiente que gestiona usuarios y roles. Proporciona endpoints públicos para registro y login, generando tokens JWT válidos por 2 horas. Los otros servicios consumen estos endpoints a través del API Gateway para autenticar usuarios.

| Método | Ruta                 | Descripción               |
|--------|----------------------|---------------------------|
| POST   | /aut/registrar       | Registrar nuevo usuario   |
| POST   | /aut/login           | Autenticar usuario y obtener token JWT |

**POST /aut/registrar**
```json
{
  "nombreUsuario": "nuevo_usuario",
  "contrasena": "password123",
  "correo": "usuario@email.com",
  "roles": [
    { "id": 2, "nombreRol": "CLIENTE" }
  ]
}
```

**POST /aut/login**
```json
{
  "nombreUsuario": "admin",
  "contrasena": "admin123"
}
```

> **Respuesta esperada (ejemplo):**
> ```
> eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJhZG1pbiIsInJvbGVzIjpbIkFETUlOIl0sImlhdCI6MTczMTA5MjAwMCwiZXhwIjoxNzMxMDk5MjAwfQ.abcdefghijklmnopqrstuvwxyz
> ```

> **Usuarios predefinidos (creados automáticamente al iniciar):**
> - **Admin**: `admin` / `admin123` (rol: ADMIN)
> - **Cliente**: `cliente` / `cliente123` (rol: CLIENTE)

---