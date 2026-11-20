# Cómo levantar todo — Tienda Barbería R&H (EP3)

Son 3 piezas y se prenden **en este orden**:

```
1. MySQL (XAMPP)  :3306   ← la base de datos
2. Backend Spring :8080   ← la API REST con JWT (lee/escribe en MySQL)
3. Frontend Next  :3000   ← la tienda y el panel (llama a la API con fetch)
```

Si prendes el frontend sin el backend, la tienda carga pero sin datos (no hay servicios ni login).

---

## 0. Lo que tiene que estar instalado (una sola vez)

| Programa | Para qué | Cómo comprobarlo |
|---|---|---|
| **XAMPP** | MySQL (MariaDB) | Existe `C:\xampp\xampp-control.exe` |
| **JDK 21** | Correr Spring Boot | `java -version` → dice 21 |
| **Node.js 20 o más** | Correr Next.js | `node -v` → v20 o más |
| VS Code | Abrir los proyectos | — |

**Maven no se instala**: el backend trae `mvnw.cmd` (Maven Wrapper), que lo descarga solo la primera vez.

Carpetas:
- Backend: `C:\Users\cuent\proyectos\fullstack2\barberia-rh-backend`
- Frontend: `C:\Users\cuent\proyectos\fullstack2\barberia-rh-tienda`

---

## 1. Prender MySQL

1. Abre **XAMPP Control Panel** (`C:\xampp\xampp-control.exe`).
2. En la fila **MySQL**, presiona **Start**. Se pone verde y muestra el puerto **3306**.
3. Apache **no** hace falta (solo si quieres mirar la base con phpMyAdmin).

No tienes que crear la base ni las tablas: el backend crea la base `barberia_rh` y las 5 tablas solo, y la primera vez carga los datos de prueba.

> **Si ya tenías una base `barberia_rh` de una versión anterior del backend, bórrala antes** (ver "Volver a los datos iniciales" al final). Con una base vieja las compras fallan, porque Hibernate no cambia columnas que ya existen.

---

## 2. Prender el backend (Spring Boot)

1. En VS Code: *File → Open Folder* → `barberia-rh-backend`.
2. Abre una terminal (*Terminal → New Terminal*).
3. Ejecuta:

   ```powershell
   .\mvnw.cmd spring-boot:run
   ```

   (En Git Bash es `./mvnw spring-boot:run`.)

4. La primera vez se demora unos minutos (descarga Maven y las dependencias). Está listo cuando aparece:

   ```
   Tomcat started on port 8080
   Started BarberiaRhBackendApplication in X seconds
   ```

   y, la primera vez, `Carga inicial fin: 3 categorias, 7 productos, 4 usuarios, 2 boletas`.

   Puede salir la advertencia `HHH000511: The 5.5.5 version ... no longer supported`: es normal con el MySQL de XAMPP, no afecta.

5. Compruébalo abriendo en el navegador:
   - **Swagger**: http://localhost:8080/swagger-ui.html
   - Productos: http://localhost:8080/api/v1/productos (debe mostrar 7 servicios en JSON)

**Deja esa terminal abierta**: si la cierras, se apaga el backend.

### Probar la API en Swagger (útil para la presentación)
1. Abre `POST /api/v1/auth/login` → *Try it out* → cuerpo:
   ```json
   { "correo": "admin@duoc.cl", "clave": "admin123" }
   ```
   → *Execute*. Copia el valor de `accessToken`.
2. Arriba a la derecha, botón **Authorize** → pega el token → *Authorize*.
3. Ahora puedes probar las rutas protegidas (crear producto, ver usuarios, etc.).
4. Para mostrar los permisos: haz login con `vendedor@duoc.cl` / `vende123`, autoriza con su token e intenta `POST /api/v1/productos` → responde **403**. Sin token → **401**.

---

## 3. Prender el frontend (Next.js)

1. En VS Code abre **otra ventana** (*File → New Window*) → *Open Folder* → `barberia-rh-tienda`.
2. Abre una terminal.
3. **Solo la primera vez** (o si copiaste la carpeta desde otro PC/WSL):

   ```powershell
   npm install
   ```

4. Levanta la tienda:

   ```powershell
   npm run dev
   ```

5. Abre http://localhost:3000

Ya **no** se usa `npm run api` (json-server): ahora los datos vienen del backend.

---

## 4. Cuentas de prueba

| Correo | Contraseña | Rol | Qué ve |
|---|---|---|---|
| admin@duoc.cl | admin123 | Administrador | Todo el panel |
| vendedor@duoc.cl | vende123 | Vendedor | Solo servicios y órdenes (ver, sin editar) |
| cliente@gmail.com | cliente1 | Cliente | Solo la tienda |

Tarjeta para simular un pago rechazado: `4000 0000 0000 0002`. Cualquier otra de 16 dígitos se aprueba.

---

## 5. Recorrido para la demo (orden sugerido)

El guion completo, minuto a minuto, está en `guia-presentacion-ep3.md`. Resumen:

1. **Swagger**: login, Authorize, mostrar 401 (sin token) y 403 (vendedor creando un servicio).
2. Tienda sin sesión: catálogo, categorías, ofertas, carrito.
3. Carrito → **Comprar ahora** → pide iniciar sesión → login como **cliente** → vuelve al checkout → compra exitosa (el stock baja).
4. **Recargar la página (F5)**: la sesión sigue activa (persistencia de sesión).
5. Compra con la tarjeta `4000 0000 0000 0002` → compra rechazada.
6. Cerrar sesión → login como **vendedor** → solo ve Órdenes y Servicios; intentar entrar a `/admin/usuarios` por URL → sin permiso.
7. Login como **admin** → CRUD de servicios/categorías/usuarios, cambiar estado de una orden.

**Ojo:** el backend permite una sola sesión renovable por usuario. En Swagger y en el navegador usa **cuentas distintas**; si no, cuando una renueve el token (a los 15 min) la otra tendrá que volver a entrar.

---

## 6. Apagar todo

1. Terminal del frontend: `Ctrl + C`.
2. Terminal del backend: `Ctrl + C` (si pregunta "¿Terminar el trabajo por lotes?", responde `S`).
3. XAMPP: **Stop** en MySQL.

Los datos quedan guardados en MySQL: la próxima vez que lo prendas siguen ahí.

---

## 7. Problemas comunes

| Síntoma | Causa | Solución |
|---|---|---|
| XAMPP: MySQL no prende, "port 3306 in use" | Hay otro MySQL corriendo | Cierra el otro MySQL (servicio de Windows) o reinicia el PC |
| Backend: `Communications link failure` / `Connection refused` | MySQL está apagado | Prende MySQL en XAMPP y vuelve a correr el backend |
| Backend: `Port 8080 was already in use` | Quedó otro backend prendido | Ciérralo (Ctrl+C en su terminal) o en PowerShell: `Get-NetTCPConnection -LocalPort 8080` para ver el proceso |
| `'mvnw.cmd' no se reconoce` | La terminal no está en la carpeta del backend | `cd C:\Users\cuent\proyectos\fullstack2\barberia-rh-backend` |
| `JAVA_HOME is not set` o versión distinta de 21 | Falta JDK 21 | Instala Temurin 21 (adoptium.net) y abre una terminal nueva |
| La tienda carga sin servicios / "No se pudo conectar" | El backend está apagado | Prende el backend (paso 2) |
| El login dice que la clave es incorrecta | Usuario mal escrito, o la base tiene otros datos | Revisa la tabla de cuentas; o reinicia los datos (abajo) |
| Error de CORS en la consola del navegador | El frontend no está en `localhost:3000` | Ábrelo en http://localhost:3000 (no con la IP ni otro puerto) |
| `npm run dev` falla raro después de copiar la carpeta | `node_modules` de otro sistema | Borra la carpeta `node_modules` y ejecuta `npm install` |

### Volver a los datos iniciales
1. Con XAMPP: Start en **Apache** y **MySQL** → abre http://localhost/phpmyadmin
2. Selecciona la base `barberia_rh` → pestaña **Operaciones** → **Eliminar la base de datos**.
3. Vuelve a correr el backend: crea la base de nuevo y carga los datos de prueba.

(O en una terminal: `C:\xampp\mysql\bin\mysql.exe -u root -e "DROP DATABASE barberia_rh"`.)

---

## 8. Correr las pruebas

- Backend (JUnit, usa H2 en memoria, no necesita XAMPP): en la carpeta del backend → `.\mvnw.cmd test`
- Frontend (Jasmine + Karma, necesita Google Chrome): en la carpeta del frontend → `npm test`
