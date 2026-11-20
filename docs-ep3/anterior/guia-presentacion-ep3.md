# Guía de presentación — EP3 DSY1104 (Barbería RH)

Para: Felipe Riquelme Montt. Trabajo individual.
Formato: **15 minutos de presentación + 5 minutos de preguntas individuales** sobre comprensión técnica y los cambios en GitHub.

Material de apoyo:
- `guia-estudio-backend.md`: backend, JWT, 25 preguntas.
- `guia-estudio-frontend.md`: integración, sesión, permisos, 20 preguntas.
- `como-levantar-todo.md`: instalar, levantar y apagar todo.

Rúbrica (60% de la nota es esta presentación):

| Indicador | Peso | Qué tienen que ver |
|---|---|---|
| IE3.1.2 Backend con BD, lógica y modelos | 12% | Entidades, relaciones, reglas de negocio, datos en MySQL |
| IE3.2.3 API REST Spring Boot, CRUD y Swagger | 12% | Endpoints, verbos, códigos HTTP, Swagger funcionando |
| IE3.2.4 Integración backend-frontend y flujo de datos | 10% | La tienda usando la API de verdad |
| IE3.3.4 Autenticación con roles y JWT | 10% | Login, token, 401 vs 403, roles |
| IE3.3.5 Gestión de sesiones en el frontend | 8% | Sesión que sobrevive al F5, renovación, logout |
| IE3.3.6 Restricciones de acceso en el frontend | 8% | Menús y páginas según el rol |

Los dos indicadores de 12% van primero y con más tiempo.

---

## 1. Antes de presentar (el día anterior y 30 minutos antes)

### El día anterior
1. Ensaya la demo completa **dos veces** con reloj. Si pasas de 15 minutos, usa los recortes de la sección 2.
2. Graba un video de respaldo de la demo (3 a 4 minutos, con la grabadora de Windows `Win + Alt + R` o la de Xbox Game Bar). Es tu plan B si algo falla en vivo.
3. Revisa que `npm install` ya esté hecho en el frontend y que Maven ya haya descargado sus dependencias (la primera vez necesita internet).

### 30 minutos antes
1. XAMPP: **Start** en MySQL y en Apache (Apache solo para phpMyAdmin).
2. **Base limpia**, para que los números coincidan con lo que vas a decir (boletas 10001 y 10002, stocks iniciales):
   ```powershell
   C:\xampp\mysql\bin\mysql.exe -u root -e "DROP DATABASE IF EXISTS barberia_rh"
   ```
3. Backend: `.\mvnw.cmd spring-boot:run` en `barberia-rh-backend`. Espera `Started BarberiaRhBackendApplication` y `Carga inicial fin: 3 categorias, 7 productos, 4 usuarios, 2 boletas`. Verás un **WARN** de la clave JWT de desarrollo: es esperado (sección 6).
4. Frontend: `npm run dev` en `barberia-rh-tienda`. Revisa que diga `localhost:3000` (si dice 3001, ver plan B).
5. Deja abiertas estas pestañas, en este orden:
   1. `http://localhost:8080/swagger-ui.html`
   2. `http://localhost:3000` (con DevTools listo: F12)
   3. `http://localhost/phpmyadmin` → base `barberia_rh`
6. VS Code con estos archivos ya abiertos en pestañas:
   - Backend: `modelo/Boleta.java`, `modelo/Producto.java`, `servicio/BoletaServicio.java`, `seguridad/JwtFiltro.java`, `controlador/BoletaControlador.java`, `servicio/AuthServicio.java`.
   - Frontend: `data/api.js`, `data/sesion.js`, `lib/permisos.js`, `components/admin/ProtegerPanel.js`.
7. Zoom del navegador y de VS Code al 125% o 150% para que se lea en el proyector.
8. Un bloc de notas con los textos para copiar (sección 3, "Textos para pegar").
9. Cierra lo que no uses (otras pestañas, notificaciones, WhatsApp Web).

### Regla importante: cuentas distintas en Swagger y en el navegador
El backend guarda **una versión de token por usuario**, no por dispositivo. Si usas la misma cuenta en Swagger y en la tienda, y en Swagger haces `refresh` o `logout`, la sesión de la tienda deja de poder renovarse y te saca al login en plena demo.

| Dónde | Cuenta |
|---|---|
| Swagger | `javiera@gmail.com` / `javi1234` (Cliente) |
| Tienda (navegador) | `cliente@gmail.com` / `cliente1`, luego `vendedor@duoc.cl` / `vende123`, luego `admin@duoc.cl` / `admin123` |

---

## 2. Guion minuto a minuto (15:00)

Cada bloque dice: qué indicador cubre, qué mostrar en pantalla y frases sugeridas. Las frases son una guía: dilo con tus palabras.

### 0:00 – 1:00 · Apertura (contexto)
**Pantalla:** README del backend o un dibujo simple de las 3 piezas.
```
Next.js :3000  ──HTTP + JSON + Bearer──>  Spring Boot :8080  ──JPA──>  MySQL :3306
```
**Decir:**
- "Mi proyecto es la tienda de la Barbería R&H. En la EP2 los datos venían de json-server. En esta entrega hice un backend en Spring Boot con MySQL y conecté la tienda Next.js a esa API."
- "Hay tres roles: Administrador, Vendedor y Cliente. La seguridad usa JWT."
- "Voy a mostrar primero el backend y la base, después Swagger con la seguridad, después la tienda con cada rol y al final los datos en MySQL."

### 1:00 – 3:30 · IE3.1.2 Backend, base de datos y lógica (12%)
**Pantalla:** VS Code.
1. `modelo/Boleta.java` y `modelo/Producto.java` (30 s): tablas y relaciones.
   - "Son 5 tablas: usuario, categoria, producto, boleta y detalle_boleta. Una categoría tiene muchos servicios; una boleta tiene muchos detalles."
   - "El detalle guarda el nombre y el precio del momento de la compra. Si mañana sube el precio, la boleta antigua no cambia."
   - "El número de boleta es 10000 más el id que da MySQL. Así dos compras al mismo tiempo nunca sacan el mismo número."
2. `servicio/BoletaServicio.java`, método `crear` (líneas 93-149) (90 s): la regla más importante.
   - "La compra no recibe precios ni total, solo producto y cantidad. El precio sale de la base."
   - "Bloqueo las filas de los productos con `SELECT ... FOR UPDATE`. Si dos personas compran el último cupo, la segunda espera y su boleta queda Rechazada. Nunca se vende el mismo cupo dos veces."
   - "Todo es una transacción: si algo falla, no se descuenta nada."
   - "Hay un tope de 99 por servicio y la suma usa `Math.addExact` para que un número gigante no dé la vuelta."
3. `Producto.java`, `@Version` (20 s):
   - "Si el admin tiene el formulario abierto y alguien compra entre medio, al guardar recibe 409 en vez de pisar el stock."

### 3:30 – 6:00 · IE3.2.3 API REST, CRUD y Swagger (12%)
**Pantalla:** Swagger.
1. Recorre los grupos (Autenticación, Productos, Categorías, Usuarios, Boletas) (40 s).
   - "Todas las rutas están en `/api/v1`. Uso los verbos REST: GET lee, POST crea y responde 201 con `Location`, PUT reemplaza, PATCH cambia solo el estado de una boleta, DELETE borra y responde 204."
2. `GET /api/v1/productos` → *Try it out* → *Execute* (20 s). "El catálogo es público."
3. Error de validación con `POST /api/v1/auth/registro` y el cuerpo con RUN inválido (texto en la sección 3) (40 s).
   - Muestra el **400** con `errores.run`.
   - "Todos los errores salen con el mismo formato gracias a un `@RestControllerAdvice`: 400 datos inválidos, 401 sin sesión, 403 sin permiso, 404 no existe, 409 conflicto."
4. Abre `ManejadorErrores.java` 10 segundos si te sobra tiempo.
5. Muestra las descripciones de `POST /boletas` y `PATCH /boletas/{id}` (30 s): "Documenté en Swagger las reglas: tope de 99, compra rechazada responde 201, rechazar devuelve stock."

### 6:00 – 8:00 · IE3.3.4 Autenticación con roles y JWT (10%)
**Pantalla:** Swagger (cuenta Javiera) y luego VS Code.
1. `POST /api/v1/auth/login` con Javiera → muestra `accessToken`, `refreshToken`, `expiraEn: 900`, `usuario` sin clave (30 s).
   - "El access dura 15 minutos y va en cada petición. El refresh dura 7 días y solo sirve para renovar."
2. **Authorize** → pega el `accessToken` (15 s).
3. `GET /api/v1/boletas` → solo la boleta 10002 (15 s). "Un cliente solo ve sus boletas; el id sale del token, no de la URL."
4. `GET /api/v1/usuarios` → **403** (15 s). "Sé quién eres, pero tu rol no puede."
5. Authorize → **Logout** → `GET /api/v1/boletas` → **401** (15 s). "No sé quién eres."
6. VS Code (30 s): `JwtFiltro.java` (lee el Bearer y deja el rol) y un `@PreAuthorize` en `BoletaControlador.java`.
   - "Hay tres niveles: rutas públicas en la configuración, rol con `@PreAuthorize`, y reglas sobre los datos en el servicio."
   - "El refresh rota: cada uno sirve una vez. El logout y el cambio de clave invalidan todos los refresh del usuario."
7. (Opcional, solo si vas a tiempo) `POST /api/v1/auth/refresh` dos veces con el mismo refresh: primero 200, después 401 "La sesión ya no es válida".

### 8:00 – 10:30 · IE3.2.4 Integración y flujo de datos (10%)
**Pantalla:** tienda + DevTools (pestaña Network).
1. Sin sesión: agrega un servicio al carrito → abre el carrito → **Comprar ahora** → el checkout pide iniciar sesión (20 s). "El carrito vive en el navegador; para pagar hace falta cuenta."
2. **Iniciar sesión** como `cliente@gmail.com` / `cliente1` → vuelve solo al checkout (`?volver=/checkout`) con el formulario precargado desde `GET /auth/yo` (20 s).
3. Paga con `4111 1111 1111 1111` → **compra exitosa** (30 s).
   - En Network, abre el `POST boletas`: muestra el header `Authorization: Bearer ...` y el *payload* con solo `productoId` y `cantidad`. "El frontend no manda precios. El backend calcula todo y responde 201 con la boleta."
4. Agrega otro servicio y paga con `4000 0000 0000 0002` → **compra rechazada** con el motivo (30 s). "El backend guarda la boleta como Rechazada y no descuenta stock."
5. VS Code `data/api.js` (40 s):
   - "Todas las llamadas pasan por `pedir()`. Pone la URL base, agrega el token y devuelve siempre `{ ok, estado, datos, mensaje, errores }`. Los mensajes de error vienen del backend."

### 10:30 – 12:00 · IE3.3.5 Sesión en el frontend (8%)
**Pantalla:** tienda + DevTools (pestaña Application → Local Storage).
1. **F5**: sigues dentro (15 s). "La sesión se restaura desde localStorage."
2. Muestra `accessToken`, `refreshToken` y `usuario` (sin clave) en Local Storage (20 s).
3. VS Code `data/sesion.js`, `tokenVencido` (30 s):
   - "Leo el `exp` del JWT. Si venció, antes de llamar renuevo con el refresh. El backend me entrega un refresh nuevo y yo lo guardo."
   - "Si tres llamadas necesitan renovar a la vez, comparten una sola renovación. Si otra pestaña ya renovó, uso el token que dejó en localStorage."
   - "Solo cierro la sesión si el backend dice 401 o 403 al renovar. Si el servidor no responde, la conservo."
4. **Cerrar sesión** en la barra (15 s). En Network se ve `POST auth/logout` con **204**. "El logout avisa al backend, que invalida los refresh, y después borro localStorage."

### 12:00 – 13:45 · IE3.3.6 Restricciones de acceso en el frontend (8%)
**Pantalla:** tienda y panel.
1. Entra como `vendedor@duoc.cl` / `vende123` (40 s):
   - Llega directo a **Órdenes** (no tiene dashboard).
   - El menú solo muestra Órdenes y Servicios.
   - En una orden no aparece el selector de estado; en Servicios no hay botones de editar ni eliminar.
   - Escribe `localhost:3000/admin/usuarios` en la barra → "sin permiso".
   - "Todo sale de una tabla en `lib/permisos.js`. Pero no es la única barrera: si el vendedor llama a la API, el backend responde 403."
2. Cerrar sesión → entra como `admin@duoc.cl` / `admin123` (60 s):
   - **Servicios → Nuevo**: crea un servicio (categoría Cortes). Edítale el precio. Elimínalo (se puede porque no está en ninguna boleta). "CRUD completo contra la API."
   - **Órdenes**: abre la boleta pagada del cliente y cámbiala a **Rechazada**. "El backend bloquea la boleta y devuelve los cupos al stock."
   - (Si sobra tiempo) **Usuarios → editar tu propia cuenta**: el tipo está bloqueado. "Un admin no puede quitarse el rol ni dejar el sistema sin administradores."

### 13:45 – 14:30 · IE3.1.2 cierre: los datos quedaron en MySQL
**Pantalla:** phpMyAdmin → `barberia_rh` → pestaña **SQL** (consultas en la sección 3).
- La boleta nueva (Pagada, ahora Rechazada) y la rechazada, con su número 10000 + id.
- El stock y la `version` del producto.
- La clave de los usuarios guardada como hash BCrypt (`$2a$10$...`) y `version_token`.
- "Los datos no están en el navegador: quedaron en MySQL. Si reinicio todo, siguen ahí."

### 14:30 – 15:00 · Cierre
- "El backend tiene 60 métodos de prueba con JUnit, Mockito y MockMvc; el frontend, 122 casos con Karma y Jasmine."
- "Limitaciones que conozco: los tokens están en localStorage, la clave JWT de desarrollo está en el repositorio y el pago es simulado. Las tengo identificadas y sé cómo se mejorarían."
- "Gracias. Quedo atento a las preguntas."

### Si vas atrasado, recorta en este orden
1. El refresh doble en Swagger (6:00, paso 7).
2. Editar la propia cuenta del admin.
3. `ManejadorErrores.java` en VS Code.
4. La compra rechazada (solo menciónala).
Nunca recortes: Swagger con 401/403, la compra exitosa, el F5, el vendedor restringido y phpMyAdmin.

---

## 3. Demo en vivo paso a paso (para tener al lado)

### Textos para pegar (bloc de notas)
Login en Swagger:
```json
{"correo":"javiera@gmail.com","clave":"javi1234"}
```
Registro con RUN inválido (debe dar 400 con `errores.run`; no crea usuario):
```json
{"run":"11111111-2","nombre":"Demo","apellidos":"Prueba Presentación","correo":"demo.ep3@gmail.com","clave":"demo1","region":"Valparaíso","comuna":"Viña del Mar","direccion":"Calle 1"}
```
Refresh (pega el `refreshToken` de Javiera):
```json
{"refreshToken":"PEGAR_AQUI"}
```
Tarjetas: aprobada `4111 1111 1111 1111`; rechazada `4000 0000 0000 0002`.

Consultas para phpMyAdmin:
```sql
SELECT id, numero, fecha, estado, motivo, total, usuario_id FROM boleta ORDER BY id DESC;
SELECT boleta_id, nombre, precio, cantidad FROM detalle_boleta ORDER BY id DESC;
SELECT id, codigo, nombre, stock, version FROM producto ORDER BY id;
SELECT id, correo, tipo, LEFT(clave, 20) AS hash_clave, version_token FROM usuario;
```

### Orden de la demo
| # | Dónde | Qué hacer | Qué debe pasar |
|---|---|---|---|
| 1 | Swagger | `POST /auth/login` con Javiera | 200 con tokens y usuario sin clave |
| 2 | Swagger | Authorize con el `accessToken` | Candados cerrados |
| 3 | Swagger | `GET /boletas` | Solo la boleta 10002 |
| 4 | Swagger | `GET /usuarios` | 403 "No tienes permiso para realizar esta acción." |
| 5 | Swagger | Authorize → Logout → `GET /boletas` | 401 "Debes iniciar sesión para acceder a este recurso." |
| 6 | Swagger | `POST /auth/registro` con RUN inválido | 400 con `errores.run` |
| 7 | Tienda | Sin sesión: agregar al carrito → Carrito → Comprar ahora | Pide iniciar sesión; el carrito se mantiene |
| 8 | Tienda | Login `cliente@gmail.com` | Vuelve al checkout con datos precargados |
| 9 | Tienda | Pagar con 4111... | Compra exitosa; carrito vacío |
| 10 | Tienda | Otro servicio, pagar con 4000...0002 | Página de compra rechazada con motivo |
| 11 | Tienda | F5 | Sigue con sesión |
| 12 | DevTools | Application → Local Storage | `accessToken`, `refreshToken`, `usuario` |
| 13 | Tienda | Cerrar sesión | Network: `POST auth/logout` 204 |
| 14 | Tienda | Login `vendedor@duoc.cl` | Llega a Órdenes; menú con 2 opciones |
| 15 | Tienda | Abrir una orden y Servicios | Sin selector de estado; sin editar/eliminar |
| 16 | Tienda | Escribir `/admin/usuarios` | "Sin permiso" |
| 17 | Tienda | Cerrar sesión → login `admin@duoc.cl` | Dashboard completo |
| 18 | Panel | Crear, editar y eliminar un servicio | 201, 200, 204 (se ve en la lista) |
| 19 | Panel | Orden pagada del cliente → Rechazada | Estado cambia, motivo "Rechazada por el administrador." |
| 20 | phpMyAdmin | Las 4 consultas | Boletas nuevas, stock devuelto, hashes BCrypt |

---

## 4. Plan B si algo falla en vivo

Regla general: **no te quedes en silencio arreglando.** Di qué pasó en una frase ("el puerto quedó ocupado de la prueba anterior"), arréglalo si toma menos de un minuto y, si no, pasa al video de respaldo y sigue explicando el código.

| Síntoma | Causa probable | Qué hacer |
|---|---|---|
| Backend: `Communications link failure` | MySQL apagado | XAMPP → Start en MySQL y vuelve a correr el backend |
| Backend: `Port 8080 was already in use` | Quedó otro backend prendido | Busca qué proceso usa el puerto (comandos abajo). Si es `java` de tu backend, detenlo y vuelve a correrlo |
| Backend arranca, pero las compras dan error 500 o 409 raro | Base creada con una versión anterior | `C:\xampp\mysql\bin\mysql.exe -u root -e "DROP DATABASE barberia_rh"`, detén el backend (Ctrl+C) y arráncalo de nuevo (crea la base y carga los datos) |
| Login dice "Correo o contraseña incorrectos" con las cuentas de prueba | La base tiene otros datos | Mismo `DROP DATABASE` y reiniciar el backend |
| Backend: `WeakKeyException` | Definiste `JWT_SECRETO` con menos de 32 caracteres | Cierra esa terminal o borra la variable y abre una terminal nueva |
| Frontend arranca en `localhost:3001` | El puerto 3000 está ocupado | El backend solo acepta CORS desde 3000. Cierra el otro proceso (mismo método con `-LocalPort 3000`; si es `node` de este proyecto, detenlo) y vuelve a `npm run dev` |
| Tienda con aviso rojo "No se pudo conectar con el backend" | Backend apagado o caído | Mira la terminal del backend; vuelve a levantarlo |
| En plena demo te manda al login | Usaste la misma cuenta en otro lado (Swagger u otra pestaña con otra sesión) | Vuelve a entrar. Conviértelo en explicación: "es la rotación del refresh: una sesión renovable por usuario" |
| Swagger responde 401 a todo | Pasaron más de 15 minutos desde el login de Swagger | Vuelve a hacer login y Authorize |
| phpMyAdmin no abre | Apache apagado | XAMPP → Start en Apache. Si no alcanza, muestra los mismos datos con `GET /productos/{id}` en Swagger |
| Nada funciona | — | Video de respaldo + explica el código en VS Code. Di qué pasó con honestidad |

Ver qué proceso ocupa un puerto (PowerShell; cambia 8080 por 3000 para el frontend):
```powershell
Get-NetTCPConnection -LocalPort 8080 -State Listen | Select-Object OwningProcess
Get-Process -Id 12345          # reemplaza 12345 por el número que salió arriba
Stop-Process -Id 12345         # solo si es tu backend (java) o tu frontend (node)
```
No detengas procesos que no reconozcas.

---

## 5. Checklist antes de entregar

### Repositorios
- [ ] **Hacer público el repo del backend.** Al 30-11-2026 está **privado** (el del frontend ya es público). Opción por terminal:
  ```powershell
  gh repo edit Liper1/barberia-rh-backend --visibility public --accept-visibility-change-consequences
  ```
  O en GitHub: repositorio → **Settings** → abajo, **Danger Zone** → **Change repository visibility** → Public.
- [ ] Comprobar que los dos se ven sin sesión: abre los enlaces en una ventana de incógnito, o `gh repo view Liper1/barberia-rh-backend --json visibility`.
- [ ] Todo subido: en cada carpeta, `git status` limpio y `git log origin/main..main` vacío. Si falta algo, `git push`.
- [ ] Los README tienen el enlace al otro repositorio y las instrucciones para levantar.

### Comprimir sin `node_modules`, `.next` ni `target`
La forma más segura es `git archive`: arma el zip **solo con lo que está en el último commit**, así nunca incluye carpetas ignoradas.
```powershell
cd C:\Users\cuent\proyectos\fullstack2\barberia-rh-backend
git archive --format=zip --prefix=barberia-rh-backend/ -o ..\entrega-ep3\barberia-rh-backend.zip HEAD

cd C:\Users\cuent\proyectos\fullstack2\barberia-rh-tienda
git archive --format=zip --prefix=barberia-rh-tienda/ -o ..\entrega-ep3\barberia-rh-tienda.zip HEAD
```
- [ ] Antes, `git status` debe estar limpio (lo que no esté en un commit no entra al zip).
- [ ] Abre cada zip y revisa: **no** debe tener `node_modules`, `.next`, `target` ni `.git`. Debe pesar pocos MB.
- [ ] Si el docente pide el historial dentro del zip (`.git`), usa otro método; el historial ya está en GitHub.
- Alternativa manual: copia la carpeta, borra `node_modules`, `.next` y `target` en la copia, y comprime con clic derecho → *Comprimir en archivo ZIP*.

### Documentos (en `entrega-ep3/`)
Al terminar esta guía (30-11-2026) ya estaban `ERS - Felipe Riquelme V3.docx`/`.pdf`, `Documentacion APIs - Felipe Riquelme.xlsx` y la carpeta `capturas`; faltaban el manual y el documento de integración. Revisa que estén todos, con el nombre que pide el docente:
- [ ] ERS versión 3.
- [ ] Manual (de usuario o técnico, según lo pedido).
- [ ] Planilla `.xlsx` de las APIs (endpoints, método, rol, códigos de respuesta).
- [ ] Documento de integración backend-frontend.
- [ ] Los dos zip de código.
- [ ] Enlaces a los dos repositorios.
- Estas guías de estudio son para ti; no son parte de la entrega.

### Último día
- [ ] Ensayo completo con reloj.
- [ ] Video de respaldo grabado.
- [ ] Revisada la política de uso de IA (sección 6).

---

## 6. Sección honesta: los commits y el uso de IA

### Lo que muestra el historial
- **Backend**: 26 commits, todos del 30-11-2026, entre las 21:59 y las 23:14. Los primeros 16 están en 18 minutos.
- **Frontend (EP3)**: 13 commits del 30-11-2026. Seis quedaron registrados entre las 22:40:07 y las 22:40:09 (2 segundos) y otros seis entre las 23:08:32 y las 23:08:34.
- Todos los mensajes tienen el mismo estilo.

Cualquier docente que abra GitHub lo nota en segundos. Ese ritmo no es el de una persona escribiendo y probando código: muestra que el proyecto se hizo en pocas horas y con ayuda de un asistente de IA.

### Qué te recomiendo
1. **Revisa antes la política de Duoc y del docente sobre uso de IA** en esta evaluación (instrucciones de la EP3, el programa de la asignatura o pregúntale al docente). Si piden declararlo, decláralo tú antes de que te pregunten.
2. **Si te preguntan, di la verdad.** Por ejemplo: "Usé un asistente de IA para generar buena parte del código y los commits. Lo revisé y lo probé, y lo puedo explicar. Pregúntame por cualquier parte."
3. **Demuestra comprensión**, que es lo que evalúa la ronda de preguntas. Para eso están las dos guías de estudio: tienes que poder explicar sin leer la rotación del refresh, el `FOR UPDATE` de la compra, el `@Version`, `pedir()` en `api.js` y `lib/permisos.js`.
4. Practica explicar un archivo elegido al azar y hacer un cambio pequeño si te lo piden (por ejemplo, dónde cambiarías el tope de 99 en el backend y en el frontend).

### Qué NO hacer
- No inventes una historia de trabajo de varias semanas.
- No reescribas el historial ni las fechas (`git rebase`, `git commit --date`, `git push --force`). Además de ser deshonesto, se nota y empeora todo.
- No digas que lo escribiste todo a mano si no fue así.

### Preguntas sobre GitHub que pueden salir
- *"¿Por qué hay tantos commits en tan poco tiempo?"* → respuesta honesta de arriba.
- *"Explícame este commit."* → usa las tablas de commits de las dos guías (backend sección 11, frontend sección 9).
- *"¿Qué cambió después de la primera versión del backend?"* → los 10 arreglos: número de boleta por id, `@Version`, bloqueo de la boleta y devolución de stock al eliminar, tope de 99, rotación y logout, aviso de la clave de desarrollo, reglas de admins, correos normalizados, `@DynamicUpdate`.

---

## 7. Limitaciones conocidas y cómo explicarlas

Decirlas tú, con calma, suma puntos: muestra que entiendes el sistema. Fórmula: **qué es → por qué pasa → cómo se mejoraría.**

| Limitación | Cómo explicarla |
|---|---|
| **Tokens en localStorage (XSS)** | "Cualquier JavaScript de la página puede leer localStorage. Si hubiera un XSS, podrían robar los tokens. Lo elegí porque es simple y el backend es stateless con Bearer. La mejora es guardar el refresh en una cookie `httpOnly` y el access solo en memoria." |
| **Una sola sesión renovable por usuario** | "La versión del token es por usuario, no por dispositivo. Si entro con la misma cuenta en dos navegadores, el primero que renueve deja sin sesión al otro. La mejora es guardar una fila por sesión o por dispositivo." |
| **Clave JWT de desarrollo** | "Si no se define `JWT_SECRETO`, el backend usa una clave que está en el repositorio y avisa con un WARN al arrancar. Con esa clave cualquiera podría firmar un token de administrador. En producción se define la variable de entorno y no se sube al repo." |
| **Pago simulado** | "Solo reviso que la tarjeta tenga 16 dígitos; la `4000 0000 0000 0002` siempre se rechaza. No hay pasarela real, y la tarjeta no se guarda." |
| **Cambiar la propia clave obliga a reingresar** | "Al cambiar la clave subo la versión del token: se cierran todas las sesiones, también la mía. Sigo dentro hasta que vence el access, máximo 15 minutos, y después me pide entrar de nuevo. Es a propósito: si alguien me robó la sesión, queda fuera." |
| **"Al menos un admin" sin bloqueo** | "Antes de quitarle el rol a un admin cuento cuántos hay. Ese conteo no bloquea filas: si dos admins se quitan el rol mutuamente en el mismo instante, podrían quedar cero. Se arreglaría bloqueando las filas de administradores al contar." |
| **El access token no se puede revocar** | "El logout invalida los refresh, pero el access sigue sirviendo hasta 15 minutos, porque no se guarda en la base. Por eso dura poco." |
| **`ddl-auto=update` sin migraciones** | "Hibernate crea las tablas, pero no cambia columnas existentes; con una base vieja hay que borrarla. En producción usaría Flyway o Liquibase." |
| **Concurrencia probada en secuencia** | "Las pruebas usan H2 en memoria y revisan la lógica paso a paso. No probé dos compras realmente simultáneas sobre MySQL." |

---

## 8. Ronda de preguntas (5 minutos): cómo responder

- Escucha la pregunta completa. Si no la entiendes, pide que la repita.
- Responde en 3 pasos: **qué** hace, **dónde** está (archivo), **por qué** así. Ejemplo: "La rotación está en `AuthServicio.refrescar`. Hace un UPDATE condicional sobre `version_token`. Así un refresh usado dos veces solo gana una vez."
- Si te piden mostrarlo, abre el archivo. Ya los tienes en pestañas.
- Si no sabes algo, dilo: "No lo sé con seguridad; creo que es X porque Y." Es mejor que inventar.
- Las 10 más probables (respuestas en las guías):
  1. ¿Diferencia entre 401 y 403? (backend, pregunta 15)
  2. ¿Por qué el total se calcula en el servidor? (backend, 4)
  3. ¿Qué pasa si dos compran el último cupo? (backend, 7)
  4. ¿Cómo funciona la rotación del refresh? (backend, 11)
  5. ¿Por qué localStorage y no cookies? (frontend, 1)
  6. ¿Qué pasa si alguien edita el tipo en localStorage? (frontend, 2)
  7. ¿Cómo sabes que el token venció? (frontend, 3)
  8. ¿Por qué el vendedor no ve el dashboard? (frontend, 5)
  9. ¿Qué es `@Version`? (backend, 9)
  10. ¿Por qué tantos commits en tan poco tiempo? (esta guía, sección 6)

---

## 9. Hoja rápida (imprimir o tener a la vista)

| Qué | Valor |
|---|---|
| Swagger | `http://localhost:8080/swagger-ui.html` |
| Tienda | `http://localhost:3000` |
| phpMyAdmin | `http://localhost/phpmyadmin` → `barberia_rh` |
| Admin | `admin@duoc.cl` / `admin123` |
| Vendedor | `vendedor@duoc.cl` / `vende123` |
| Cliente (tienda) | `cliente@gmail.com` / `cliente1` |
| Cliente (Swagger) | `javiera@gmail.com` / `javi1234` |
| Tarjeta aprobada | `4111 1111 1111 1111` |
| Tarjeta rechazada | `4000 0000 0000 0002` |
| Borrar la base | `C:\xampp\mysql\bin\mysql.exe -u root -e "DROP DATABASE barberia_rh"` |
| Backend | `.\mvnw.cmd spring-boot:run` |
| Frontend | `npm run dev` |
| Access / refresh | 15 minutos / 7 días |
| Tope por servicio | 99 |
| Número de boleta | 10000 + id |
