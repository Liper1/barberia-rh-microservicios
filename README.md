# Sistema de Agenda para Barbería

**Asignatura:** Desarrollo FullStack 1  
**Integrantes:** Felipe Riquelme Montt · Alexander Heredia

## Descripción

Sistema de agendamiento para una barbería desarrollado con arquitectura de microservicios usando Spring Boot. Permite gestionar clientes, barberos, servicios, citas y pagos de forma independiente, con comunicación entre servicios mediante WebClient y un API Gateway centralizado.

---

## Microservicios

| Microservicio       | Funcionalidad                                      | Puerto | Base de Datos   |
|---------------------|----------------------------------------------------|--------|-----------------|
| service-clientes    | Registro y gestión de clientes                     | 8081   | db_clientes     |
| service-barberos    | Gestión de barberos, especialidades y horarios     | 8082   | db_barberos     |
| service-servicios   | Catálogo de servicios y categorías                 | 8083   | db_servicios    |
| service-citas       | Agendamiento de citas (consume clientes, barberos, servicios) | 8084 | db_citas |
| service-pagos       | Registro de pagos asociados a citas                | 8085   | db_pagos        |
| api-gateway         | Punto de entrada único para todos los servicios    | 9090   | —               |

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

Repetir para las 5 bases de datos: `db_clientes`, `db_barberos`, `db_servicios`, `db_citas`, `db_pagos`.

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
   - `gateway` (puerto 9090)

Todos los endpoints se consumen a través del API Gateway: `http://localhost:9090`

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
| GET    | /citas                        | Listar todas              |
| GET    | /citas/{id}                   | Buscar por ID             |
| GET    | /citas/cliente/{clienteId}    | Citas de un cliente       |
| GET    | /citas/barbero/{barberoId}    | Citas de un barbero       |
| GET    | /citas/estado/{estadoId}      | Citas por estado          |
| POST   | /citas                        | Crear cita                |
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
