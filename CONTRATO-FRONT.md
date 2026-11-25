# Contrato frontend ↔ microservicios (EP3) — lo que está implementado

La web (`barberia-rh-tienda`, Next.js en http://localhost:3000) solo habla con el **gateway**.

**Base URL: `http://localhost:9090/api/v1/`**. El gateway quita `/api/v1` y enruta al microservicio
(las rutas sin prefijo, p. ej. `http://localhost:9090/citas`, siguen funcionando para Swagger).
CORS: el gateway acepta `http://localhost:3000` (y `http://localhost:9090`), métodos GET/POST/PUT/DELETE/OPTIONS, cualquier header.

Procesos necesarios: gateway (9090), auth (8091), clientes (8081), barberos (8082), servicios (8083),
citas (8084), pagos (8085). Recordatorios y el resto NO hacen falta (crear cita no falla si están apagados).

## Formato real (leer con cuidado)
- Hay dos formatos de lista según el endpoint:
  - **HAL** (Spring HATEOAS): `GET servicios`, `GET barberos`, `GET citas`, `GET pagos`, `GET clientes` responden
    `{"_embedded": {"servicioList": [...]}, "_links": {...}}` (la llave es `servicioList`, `barberoList`, `citaList`,
    `pagoList`, `clienteList`). **Si la lista está vacía no viene `_embedded`** → tratar como `[]`.
  - **Arreglo simple** `[...]`: `servicios/activos`, `servicios/categorias`, `barberos/activos`, `barberos/{id}/horarios`,
    `citas/cliente/{id}`, `citas/barbero/{id}`, `citas/ocupadas`, `citas/estados`, `pagos/cita/{id}`, `pagos/metodos`, `pagos/estados`.
  - Recomendación: para el catálogo usar `servicios/activos` y `barberos/activos` (arreglos simples).
- Objetos sueltos (`GET x/{id}`, `POST`) vienen con `_links` extra: ignorarlo.
- Fecha-hora `"YYYY-MM-DDTHH:mm:ss"` (hora local de Chile, sin zona; `fechaPago` puede traer fracción de segundos, p. ej. `"2026-12-01T13:35:43.6186653"`). Horas de horario `"HH:mm:ss"`. Horas en `ocupadas`: `"HH:mm"`.
- Precios: número decimal (`5000.0` o `5000.00`), en CLP.
- Errores:
  - Gateway (401/403): `{"mensaje": "..."}`.
  - Auth, citas y pagos (reglas de negocio 400/403/404/409/503): `{"mensaje": "..."}`.
  - Validación de campos (400) en PUT/POST de entidades: `{"campo": "mensaje", ...}` (mapa simple, sin `mensaje`).
  - "No encontrado" en `GET x/{id}` de servicios/barberos/clientes/citas/pagos: 404 `{"status": 404, "mensaje": "...", "timestamp": 0}`.
- Token: header `Authorization: Bearer <accessToken>`.

## Roles (claim `rol` en el JWT): `ADMIN`, `BARBERO`, `CLIENTE`
| | ADMIN | BARBERO | CLIENTE | sin sesión |
|---|---|---|---|---|
| GET servicios/**, barberos/**, `citas/ocupadas`, `citas/estados`, `pagos/metodos` | ✓ | ✓ | ✓ | ✓ |
| POST/PUT/DELETE servicios, categorías, barberos, horarios | ✓ | 403 | 403 | 401 |
| GET citas/**, pagos/** (todo) | ✓ | ✓ (solo lectura) | solo las suyas (ver abajo) | 401 |
| POST citas, POST pagos | ✓ | 403 | ✓ (solo para sí) | 401 |
| PUT/DELETE citas, cambiar estado | ✓ | 403 | 403 | 401 |
| clientes | ✓ | 403 | GET/PUT `clientes/{suClienteId}` | 401 |
| GET `aut/yo` | ✓ | ✓ | ✓ | 401 |

CLIENTE puede: `GET citas` (el servicio filtra y devuelve solo las suyas), `GET citas/{id}` (403 si no es suya),
`GET citas/cliente/{suClienteId}` (otro id → 403), `GET pagos` (solo los suyos), `GET pagos/{id}` (403 si no es suyo),
`GET pagos/cita/{citaId}` (lista vacía si la cita no es suya), `GET pagos/estados`. Cualquier otra ruta → 403.

El gateway borra los headers que mande el navegador y reenvía `X-Usuario-Correo`, `X-Usuario-Rol`,
`X-Cliente-Id` (solo CLIENTE) y `X-Barbero-Id` (solo BARBERO).

## Auth (`aut`)
- `POST aut/login` `{"correo": "...", "clave": "..."}` (también acepta `{"nombreUsuario", "contrasena"}`) → 200:
  ```json
  {"accessToken": "eyJ...", "refreshToken": "eyJ...", "expiraEn": 900,
   "usuario": {"id": 5, "nombre": "Cliente Demo", "correo": "cliente@gmail.com", "rol": "CLIENTE", "clienteId": 6, "barberoId": null}}
  ```
  401 `{"mensaje": "Correo o clave incorrectos"}`. Ejemplo BARBERO: `"usuario": {"id": 4, "nombre": "Barbero Duoc", "correo": "barbero@duoc.cl", "rol": "BARBERO", "clienteId": null, "barberoId": 6}`. `clienteId` solo para CLIENTE, `barberoId` solo para BARBERO.
  El access token dura **15 min** (`expiraEn` en segundos); el refresh, 7 días.
- `POST aut/refresh` `{"refreshToken": "..."}` → mismo formato que login (par nuevo). 401 si es inválido o vencido.
  No hay rotación con lista negra: el refresh anterior sigue sirviendo hasta que vence.
- **No existe `aut/logout`**: cerrar sesión = borrar los tokens en el navegador.
- `POST aut/registrar` `{"rut", "nombres", "apellidos", "telefono", "correo", "clave"}` → **201** con el objeto `usuario`
  (mismo formato de arriba, `rol: "CLIENTE"`, `clienteId` de la ficha creada en service-clientes). No entrega token: luego hacer login.
  400 `{"mensaje"}` si faltan datos (clave mínimo 6), 409 si el correo ya existe.
- `GET aut/yo` (Bearer) → objeto `usuario`.
- Cuentas semilla: `admin@duoc.cl`/`admin123` (ADMIN), `barbero@duoc.cl`/`barbero1` (BARBERO, vinculado al barbero
  con email `barbero@duoc.cl`), `cliente@gmail.com`/`cliente1` (CLIENTE; su ficha en clientes se crea en el primer login).
  Siguen existiendo `admin`/`admin123` y `cliente`/`cliente123` del proyecto anterior.

## Catálogo (`servicios`)
- `GET servicios/activos` → `[{"id": 1, "nombre": "Corte de cabello", "descripcion": "...", "duracion": 30, "precio": 5000.00, "activo": true, "categoria": {"id": 1, "nombre": "Cortes"}}]`
- `GET servicios` (HAL, incluye inactivos), `GET servicios/{id}`.
- `POST servicios`, `PUT servicios/{id}` (ADMIN) `{"nombre", "descripcion", "duracion", "precio", "activo", "categoria": {"id": 1}}` → 200; `DELETE servicios/{id}` → 204.
- `GET servicios/categorias` → `[{"id", "nombre"}]`; `GET servicios/categorias/{id}`; `POST servicios/categorias` (ADMIN) `{"nombre"}`.
  **No hay PUT/DELETE de categorías.**

## Barberos (`barberos`)
- `GET barberos/activos` → `[{"id", "rut", "nombres", "apellidos", "telefono", "email", "activo", "especialidad": {"id", "nombre"}}]`
- `GET barberos` (HAL), `GET barberos/{id}`.
- `GET barberos/{id}/horarios` → `[{"id": 1, "diaSemana": "LUNES", "horaInicio": "09:00:00", "horaFin": "18:00:00"}]`
  (`diaSemana`: LUNES, MARTES, MIERCOLES, JUEVES, VIERNES, SABADO, DOMINGO, sin tilde).
- ADMIN: `POST barberos`, `PUT barberos/{id}` (`especialidad: {"id"}` obligatorio), `DELETE barberos/{id}`,
  `POST barberos/{id}/horarios` `{"diaSemana", "horaInicio": "09:00", "horaFin": "18:00"}`, `DELETE barberos/horarios/{horarioId}`.

## Citas (`citas`)
- `GET citas/ocupadas?barberoId=1&fecha=2026-12-05` (público) → `[{"inicio": "10:00", "fin": "10:30"}]` (excluye canceladas; `[]` si no hay).
- Mensajes reales de error al crear: "La fecha y hora deben ser futuras" (400), "El barbero no atiende en ese horario" (400),
  "El barbero ya tiene una cita en ese horario" (409), "El barbero no existe o no está activo" (400), "El servicio no existe o no está activo" (400).
- `POST citas` (CLIENTE / ADMIN) `{"barberoId": 1, "servicioId": 1, "fechaHora": "2026-12-05T10:00:00", "observaciones": "..."}` → **201** cita en estado **"Pendiente"**.
  Para CLIENTE el `clienteId` lo pone el servidor (desde el token); ADMIN debe mandar `clienteId`.
  Reglas: fecha futura (400), barbero y servicio existen y activos (400), dentro del horario del barbero ese día (400
  "El barbero no atiende en ese horario"), sin choque con otra cita no cancelada del mismo barbero usando la duración del servicio (409).
- `GET citas` (HAL), `GET citas/{id}`, `GET citas/cliente/{clienteId}`, `GET citas/barbero/{barberoId}`, `GET citas/estado/{estadoId}`.
- Cita:
  ```json
  {"id": 9, "clienteId": 6, "barberoId": 1, "servicioId": 1, "fechaHora": "2026-12-05T10:00:00", "observaciones": "...",
   "estadoCita": {"id": 1, "nombre": "Pendiente"},
   "datosCliente": {"id": 6, "rut": "...", "nombres": "...", "apellidos": "...", "telefono": "...", "email": "...", "fechaRegistro": "2026-12-01", "tipoCliente": {...}, "_links": {...}},
   "datosBarbero": {"id": 1, "nombres": "...", "apellidos": "...", "...": "...", "_links": {...}},
   "datosServicio": {"id": 1, "nombre": "...", "duracion": 30, "precio": 5000.0, "...": "...", "_links": {...}}}
  ```
  (el estado se llama `estadoCita`, no `estado`; `datos*` pueden venir `null` si ese servicio está apagado).
- Estados (`GET citas/estados`): **"Pendiente"** (recién creada, falta pagar), **"Confirmada"** (pagada), "Completada", "Cancelada".
- ADMIN: `PUT citas/{id}/estado/{estadoId}`, `PUT citas/{id}`, `DELETE citas/{id}`.

## Pagos (`pagos`)
- `POST pagos` (CLIENTE dueño de la cita / ADMIN) `{"citaId": 9, "metodoPagoId": 3, "tarjeta": "4111111111111111"}` → **201** pago.
  (también acepta `"metodoPago": {"id": 3}` en vez de `metodoPagoId`). El **monto lo pone el servidor** (precio del servicio).
  Tarjeta: 16 dígitos (se permiten espacios/guiones). `4000000000000002` → pago con estado **"Rechazado"** (sigue
  siendo 201; la cita queda "Pendiente" y se puede reintentar). Cualquier otra → **"Pagado"** y la cita pasa a **"Confirmada"**.
  Errores: 400 (método o tarjeta inválidos, mensaje "La tarjeta debe tener 16 dígitos"), 403 (cita ajena),
  404 (cita no existe), 409 ("La cita ya está pagada" o "La cita está cancelada").
- Rechazado → observaciones `"Pago rechazado por el emisor. Tarjeta terminada en 0002"`.
- Pago:
  ```json
  {"id": 11, "citaId": 12, "monto": 5000.0, "fechaPago": "2026-12-01T13:35:43.6186653", "observaciones": "Tarjeta terminada en 1111",
   "metodoPago": {"id": 3, "nombre": "Tarjeta de crédito"}, "estadoPago": {"id": 2, "nombre": "Pagado"}, "datosCita": {...cita...}}
  ```
- `GET pagos` (HAL), `GET pagos/{id}`, `GET pagos/cita/{citaId}` (arreglo), `GET pagos/estado/{estadoId}`.
- `GET pagos/metodos` (público) → `[{"id", "nombre"}]` (Efectivo, Tarjeta de débito, Tarjeta de crédito, Transferencia; usar los de tarjeta).
- `GET pagos/estados` → Pendiente, Pagado, Reembolsado, Rechazado.

## Clientes (`clientes`)
- `GET clientes` (HAL, ADMIN), `GET clientes/{id}` (ADMIN o el propio CLIENTE), `PUT clientes/{id}` (ADMIN o el propio; mandar
  el objeto completo con `tipoCliente: {"id"}`), `POST/DELETE` (ADMIN).
- `{"id", "rut", "nombres", "apellidos", "telefono", "email", "fechaRegistro": "YYYY-MM-DD", "tipoCliente": {"id", "nombre"}}`
