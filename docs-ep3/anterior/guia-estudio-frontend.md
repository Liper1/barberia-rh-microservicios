# Guía de estudio — Frontend Barbería RH (EP3, DSY1104)

Para: Felipe. Objetivo: que puedas explicar cómo la tienda Next.js habla con el backend, cómo guarda y renueva la sesión, y cómo limita lo que ve cada rol.

Proyecto: `C:\Users\cuent\proyectos\fullstack2\barberia-rh-tienda`
Repositorio: `https://github.com/Liper1/barberia-rh-tienda` (público)

Cubre los indicadores IE3.2.4 (integración), IE3.3.5 (sesiones en el frontend) e IE3.3.6 (restricciones de acceso en el frontend). Lo del backend está en `guia-estudio-backend.md`.

Todas las citas (`archivo:línea`) se revisaron contra el último commit (`20e5805`, 30-11-2026 23:14). No corrí la app ni las pruebas al escribir esta guía.

---

## 0. El frontend en 30 segundos

> "La tienda es Next.js. En la EP2 los datos venían de json-server y el login comparaba la clave en el navegador. Ahora todo pasa por la API Spring Boot. Hay un solo archivo que hace las llamadas, `data/api.js`: pone la URL base, agrega el token `Bearer` y convierte cualquier respuesta en `{ ok, estado, datos, mensaje, errores }`. La sesión se guarda en `localStorage` (los dos tokens y los datos básicos del usuario), así sobrevive a un F5. Antes de cada llamada se revisa si el access token venció; si venció, se renueva con el refresh, que el backend rota. Lo que ve cada rol está en una tabla, `lib/permisos.js`, que usan el menú, los botones y las guardias de página. Pero el frontend no es la barrera real: el backend responde 403 aunque alguien se salte la pantalla."

---

## 1. Mapa de archivos

| Carpeta / archivo | Qué hace |
|---|---|
| `data/api.js` | **Único lugar que llama a `fetch`.** URL base, Bearer, renovación del token, formato de respuesta |
| `data/sesion.js` | Guarda, lee y borra la sesión en `localStorage`. Lee el `exp` del JWT |
| `data/auth.js` | Login, registro, `auth/yo`, logout (`salir`) y `rutaDeVuelta` |
| `data/carrito.js` | Carrito en `localStorage`, tope de 99, sincronización con el catálogo |
| `data/productos.js`, `categorias.js`, `usuarios.js`, `ordenes.js` | Una función por endpoint (`obtenerProductos`, `crearOrden`, ...) |
| `lib/permisos.js` | Tabla rol → acciones y la función `puede` |
| `app/admin/layout.js` | Envuelve todo `/admin` en `ProtegerPanel` |
| `components/admin/ProtegerPanel.js` | Guardia del panel: sin sesión → login; Cliente → "sin permiso" |
| `components/admin/SoloAdministrador.js` | Guardia por página: muestra el contenido solo si el rol tiene la acción |
| `components/admin/MenuLateral.js` | Menú del panel filtrado por `puede` + botón "Cerrar sesión" |
| `app/(tienda)/checkout/page.js` | Sincroniza el carrito, exige sesión y rol que pueda comprar, envía la compra |
| `tests/` | Pruebas Karma + Jasmine; `tests/mocks/apiFalsa.js` imita al backend |

Regla para explicarlo: **los componentes nunca llaman a `fetch` directo.** Llaman a una función de `data/`, que llama a `pedir()` de `data/api.js`.

---

## 2. `data/api.js`: cómo se centralizan las llamadas

### URL base (línea 4)
```js
export const URL_API = process.env.NEXT_PUBLIC_API_URL || "http://localhost:8080/api/v1/";
```
- Por defecto apunta al backend local. Se puede cambiar con la variable `NEXT_PUBLIC_API_URL` (las variables `NEXT_PUBLIC_` quedan dentro del código del navegador al compilar; hay que reiniciar `npm run dev` para que tome un cambio).
- Antes (EP2) era `http://localhost:4000/` (json-server).

### Qué rutas llevan token (línea 7)
```js
const RUTAS_SIN_TOKEN = ["auth/login", "auth/refresh", "auth/registro"];
```
Todas las demás llevan el token si hay sesión. Las públicas del catálogo (`GET productos`) también lo llevan si existe; al backend le da igual.

### El fetch (`hacerFetch`, líneas 16-30)
```js
const opciones = { method: metodo, headers: { "Content-Type": "application/json" } };
const token = obtenerAccessToken();
if (conToken && token !== null) {
  opciones.headers.Authorization = "Bearer " + token;
}
...
try {
  return await fetch(URL_API + ruta, opciones);
} catch (error) {
  return null;      // servidor apagado o sin red
}
```
- `Authorization: Bearer <accessToken>` es lo que lee `JwtFiltro` en el backend.
- Si `fetch` falla por red (backend apagado), devuelve `null` en vez de lanzar un error.

### Formato único de respuesta (`leerRespuesta`, líneas 119-142)
Todas las llamadas devuelven el mismo objeto:
```js
{ ok, estado, datos, mensaje, errores }
```
| Caso | `ok` | `estado` | `datos` | `mensaje` | `errores` |
|---|---|---|---|---|---|
| Éxito (200, 201, 204) | `true` | código HTTP | JSON del backend (o `null` si 204 sin cuerpo) | `""` | `{}` |
| Error del backend (400, 401, 403, 404, 409...) | `false` | código HTTP | `null` | `mensaje` del `ErrorRespuesta` del backend | `errores` por campo del backend |
| Backend apagado | `false` | `0` | `null` | "No se pudo conectar con el servidor. Revisa que el backend esté encendido." | `{}` |

Detalles:
- Lee el cuerpo como texto y luego intenta `JSON.parse`. Así una respuesta 204 vacía (DELETE, logout) no rompe (líneas 124-131).
- El `mensaje` y los `errores` vienen tal cual del `ManejadorErrores` del backend. El frontend no inventa los textos de error.

### Ayudas para los formularios
- `textoDelError(resultado)` (líneas 191-203): arma "mensaje: detalle1 detalle2" para mostrar arriba del formulario, sin repetir el mismo texto.
- `erroresPorCampo(resultado)` (líneas 207-214): el backend manda `"cliente.correo"` o `"items[0].cantidad"`; se queda con la última parte (`"correo"`) para marcar en rojo ese campo.
- `leer(ruta)` y `leerLista(ruta)` (líneas 172-183): para lecturas simples, devuelven los datos o `null`/`[]`.
- `apiDisponible()` (líneas 185-188): la barra de navegación la usa para mostrar el aviso rojo "No se pudo conectar con el backend".

### La función principal: `pedir` (líneas 147-169)
```js
export async function pedir(ruta, metodo = "GET", datos) {
  const conToken = !RUTAS_SIN_TOKEN.includes(ruta);
  const haySesion = obtenerRefreshToken() !== null;

  // 1. Si el access ya venció, renovar ANTES de llamar
  if (conToken && haySesion && tokenVencido(obtenerAccessToken())) {
    const corte = await renovarOCortar(ruta);
    if (corte !== null) return corte;
  }

  let respuesta = await hacerFetch(ruta, metodo, datos, conToken);

  // 2. Si igual el backend dijo 401, renovar UNA vez y repetir
  if (conToken && haySesion && respuesta !== null && respuesta.status === 401) {
    const corte = await renovarOCortar(ruta);
    if (corte !== null) return corte;
    respuesta = await hacerFetch(ruta, metodo, datos, conToken);
  }

  return await leerRespuesta(respuesta);
}
```
- Paso 1 evita una llamada que de seguro fallaría.
- Paso 2 cubre lo que el paso 1 no ve (por ejemplo, el reloj del PC adelantado o atrasado). Se reintenta **una sola vez** para no entrar en un ciclo.
- Un **403 no renueva ni cierra la sesión**: el usuario sí está autenticado, solo no tiene permiso. Se devuelve el error y la pantalla lo muestra.
- Sin sesión, un 401 se devuelve tal cual (no hay nada que renovar).

---

## 3. Flujo de sesión completo

```
 [Login]  POST auth/login ──> backend: { accessToken, refreshToken, usuario }
    │
    ▼
 guardarSesion(): localStorage = accessToken, refreshToken, usuario {id,nombre,apellidos,correo,tipo}
    │
    ▼
 [F5 / volver mañana]  obtenerSesion(): lee localStorage; si el refresh venció (7 días) borra todo
    │
    ▼
 [cada llamada] pedir(): ¿access vencido? (exp del JWT, con 10 s de margen)
    │ sí
    ▼
 renovarUnaVez() ──> POST auth/refresh { refreshToken }
    │                    ├─ 200: guarda los tokens NUEVOS (el refresh rotó) y sigue
    │                    ├─ 401/403: ¿otra pestaña ya renovó? reintenta con el de localStorage;
    │                    │           si no, cerrarSesion() y /login?volver=<página actual>
    │                    └─ sin red o 5xx: conserva la sesión y devuelve estado 0
    ▼
 [Cerrar sesión] salir(): POST auth/logout (el backend invalida los refresh) y borra localStorage
```

### 3.1 Login (`data/auth.js:8-14`)
```js
const resultado = await pedir("auth/login", "POST", { correo: correo.trim().toLowerCase(), clave: clave });
if (resultado.ok) {
  guardarSesion(resultado.datos);
}
```
- La clave **solo** viaja al backend. En la EP2 el navegador descargaba los usuarios de json-server y comparaba la clave en JavaScript; eso se eliminó en el commit `f9ff1c8`.
- Después del login, `app/(tienda)/login/page.js:15-21`: si viene `?volver=` válido, vuelve ahí; si no, Admin va a `/admin`, Vendedor a `/admin/ordenes` (`inicioDelPanel`) y Cliente a `/`.

### 3.2 Guardar (`data/sesion.js:14-23`)
```js
localStorage.setItem("accessToken", respuesta.accessToken);
localStorage.setItem("refreshToken", respuesta.refreshToken);
localStorage.setItem("usuario", JSON.stringify({ id, nombre, apellidos, correo, tipo }));
avisarCambioSesion();      // evento "cambio-sesion" para que la barra se actualice
```
Nunca se guarda la contraseña. El objeto `usuario` es solo para **mostrar** (nombre en la barra, qué menú dibujar).

### 3.3 Restaurar al recargar (`data/sesion.js:66-82`)
```js
const texto = localStorage.getItem("usuario");
const refresh = obtenerRefreshToken();
if (texto === null || refresh === null || tokenVencido(refresh)) {
  borrarDatos();
  return null;
}
return JSON.parse(texto);
```
- `localStorage` sobrevive al F5 y a cerrar el navegador. Por eso al recargar sigues dentro.
- Si el **refresh** ya venció (7 días), la sesión ya no se puede renovar y se borra.
- Ojo: esto no consulta al backend. Si hiciste logout en otro lado, la pantalla te muestra "dentro" hasta la primera llamada que necesite renovar; ahí el backend responde 401 y el frontend cierra la sesión.
- `typeof window === "undefined"` (línea 67): en el servidor de Next.js no existe `localStorage`; ahí se devuelve `null`.

### 3.4 Detectar el vencimiento (`data/sesion.js:37-54`)
```js
export function leerPayload(token) {
  const parte = token.split(".")[1].replace(/-/g, "+").replace(/_/g, "/");
  return JSON.parse(atob(parte));        // Base64URL -> JSON
}
export function tokenVencido(token) {
  const payload = leerPayload(token);
  if (payload === null || !payload.exp) return true;
  return payload.exp * 1000 <= Date.now() + 10000;
}
```
- El JWT no está cifrado: el navegador puede leer el `exp` (segundos desde 1970). Se multiplica por 1000 porque `Date.now()` está en milisegundos.
- 10 segundos de margen: si quedan 5 segundos, mejor renovar antes de que venza a mitad de camino.
- **No revisa la firma**. No puede (no tiene la clave secreta) y no debe: eso lo hace el backend.

### 3.5 Renovar con rotación (`data/api.js:37-115`)

**`pedirRefresh` (líneas 37-50)** devuelve uno de tres resultados:
| Respuesta del backend | Resultado | Qué hace el frontend |
|---|---|---|
| 200 | `"ok"` | Guarda **los dos tokens nuevos** (el refresh viejo ya no sirve) |
| 401 o 403 | `"rechazado"` | El refresh ya no sirve: hay que cerrar la sesión |
| Sin red o 5xx (u otro error) | `"sin-conexion"` | **No** cierra la sesión: devuelve estado 0 para intentar después |

Por qué esa distinción: si el backend está caído un momento, no tiene sentido sacar al usuario. Solo se cierra la sesión cuando el backend **dice** que el refresh no vale (401/403). Probado en `tests/datos/sesion.spec.js:137-155`.

**`renovarUnaVez` (líneas 80-89)**: si tres componentes llaman a la API al mismo tiempo con el token vencido, sin esto harían tres `auth/refresh` con el **mismo** refresh. Con la rotación, el primero gana y los otros dos reciben 401 y cerrarían la sesión. Solución: una variable `renovacionEnCurso` guarda la promesa; los que llegan después esperan esa misma promesa en vez de lanzar otra.
```js
let renovacionEnCurso = null;
function renovarUnaVez() {
  if (renovacionEnCurso === null) {
    renovacionEnCurso = renovarToken().finally(() => { renovacionEnCurso = null; });
  }
  return renovacionEnCurso;
}
```

**Otra pestaña (`renovarToken`, líneas 58-76)**: `renovarUnaVez` funciona dentro de una pestaña. Pero `localStorage` es **compartido** entre pestañas del mismo sitio, y cada pestaña tiene su propio JavaScript. Si dos pestañas renuevan casi a la vez:
1. Pestaña A usa el refresh R0 → el backend lo rota → A guarda R1.
2. Pestaña B también usó R0 → el backend responde 401 (ya se usó).
3. B no se rinde: mira `localStorage`. Si ya hay otro refresh (R1), reintenta con ese.
4. Si todavía no está (A no alcanzó a guardarlo), espera 800 ms (`ESPERA_OTRA_PESTANA_MS`, línea 52) y vuelve a mirar.
5. Si después de eso no hay uno nuevo, sí cierra la sesión.
Probado en `tests/datos/sesion.spec.js:112-135`. Límite honesto: si la otra pestaña tarda más de 800 ms en guardar, esta pestaña cierra la sesión y hay que volver a entrar.

**`renovarOCortar` y `sesionExpirada` (líneas 91-115)**: si el resultado es `"rechazado"`, borra la sesión y manda a `/login?volver=<ruta actual>`, para que al entrar de nuevo vuelvas a la misma página. En el logout no redirige (el botón ya se encarga).

### 3.6 Cerrar sesión (`data/auth.js:29-34`)
```js
export async function salir() {
  if (obtenerAccessToken() !== null) {
    await pedir("auth/logout", "POST");
  }
  cerrarSesion();
}
```
- Avisa al backend: `POST auth/logout` sube `version_token` y **todos** los refresh de ese usuario dejan de servir. Si alguien copió tu refresh, ya no le sirve.
- Si el access estaba vencido, `pedir` primero renueva y luego hace el logout.
- Si el backend no responde, igual borra el `localStorage` (probado en `sesion.spec.js:171-179`).
- Lo usan `MenuLateral.js:35-38` (vuelve a `/login`) y `BarraNavegacion.js:48-51` (vuelve a `/`).
- Está en `auth.js` y no en `sesion.js` para no crear una dependencia circular (`api.js` importa de `sesion.js`).

### 3.7 Qué pasa en la demo cuando pasan 15 minutos
No pasa nada visible: la siguiente llamada ve el `exp` vencido, renueva en silencio y sigue. Solo verías el login si el refresh fue revocado (logout en otra parte, cambio de clave, o la misma cuenta renovó en otro navegador).

---

## 4. Carrito y checkout

### Carrito en `localStorage` (`data/carrito.js`)
- El backend **no tiene carrito**. Se guarda en el navegador con la clave `"carrito"` (línea 8). Cada ítem: `{ id, productoId, nombre, precio, imagen, cantidad }`.
- Se mantiene al recargar y aunque no haya sesión. Al iniciar sesión para pagar, el carrito sigue ahí.
- `obtenerCarrito` (líneas 13-23) devuelve `[]` si lo guardado no es una lista válida (alguien lo editó a mano).
- Cada cambio dispara el evento `cambio-carrito` para que la barra actualice el contador.

### Tope de 99 (`MAXIMO_POR_SERVICIO`, línea 11)
- El backend acepta de 1 a 99 unidades por servicio (`@Max(99)` y la suma en `BoletaServicio`). El frontend usa el mismo número para no dejar armar un carrito que el backend rechazaría.
- `agregarAlCarrito` (líneas 41-63): no suma si ya llegó al stock o a 99. Si el servicio no tiene cupos, no lo agrega.
- `cambiarCantidad` (líneas 65-76): `Math.min(cantidad, 99)`; con 0 quita el ítem.
- La página del carrito muestra el aviso "Se pueden comprar hasta 99 unidades de cada servicio." (`app/(tienda)/carrito/page.js:34-37`).

### El precio del carrito es solo para mostrar
El backend calcula el precio y el total de nuevo. Pero si el carrito tiene un precio viejo, el cliente vería un total distinto al cobrado. Por eso existe `sincronizarCarrito`.

### `sincronizarCarrito` (`data/carrito.js:100-128`)
Se llama al abrir el checkout (`app/(tienda)/checkout/page.js:22-26`) con el catálogo actual del backend:
- Si un servicio ya no existe → lo quita y avisa "ya no está disponible".
- Si el precio cambió (por ejemplo, terminó una oferta) → corrige el precio y avisa "El precio de X cambió a $...".
- Corrige nombre e imagen y vuelve a aplicar el tope de 99.
- Si no se pudo leer el catálogo (backend caído), no toca el carrito.

### Checkout (`app/(tienda)/checkout/page.js`)
1. Sincroniza el carrito (líneas 22-26).
2. Si hay sesión, precarga el formulario con `GET auth/yo` (líneas 30-43).
3. Sin sesión: muestra "Para pagar necesitas iniciar sesión. Tu carrito se mantiene." con enlaces a `/login?volver=/checkout` y `/registro?volver=/checkout` (líneas 97-108).
4. Con sesión de Vendedor: "Tu cuenta de Vendedor no puede realizar compras" (líneas 110-117), porque `Vendedor` no tiene la acción `comprar`. El backend también le respondería 403.
5. Al confirmar (líneas 51-80) llama a `crearOrden` (`data/ordenes.js:30-36`), que envía **solo** `productoId` y `cantidad` de cada ítem, los datos del cliente y la tarjeta. Nada de precios ni total.
6. El backend responde **201** tanto si se pagó como si se rechazó. El frontend mira `boleta.estado`: `"Pagada"` → vacía el carrito y va a `/compra/exitosa/{id}`; si no → `/compra/error/{id}` (el carrito no se vacía, para reintentar).
7. Si el backend responde un error (400 por datos, 401, 409...), `confirmar` devuelve el resultado y el formulario muestra el mensaje y marca los campos.
8. `procesando` (líneas 52-55) evita que un doble clic mande dos compras.

---

## 5. Permisos: `lib/permisos.js`

### La tabla (líneas 5-24)
| Acción | Administrador | Vendedor | Cliente |
|---|---|---|---|
| `verPanel` | sí | sí | no |
| `verDashboard` | sí | no | no |
| `verPerfil` | sí | no | no |
| `verOrdenes` | sí | sí | no |
| `cambiarEstadoOrden` | sí | no | no |
| `verProductos` | sí | sí | no |
| `editarProductos` | sí | no | no |
| `verCriticos` | sí | no | no |
| `verReportes` | sí | no | no |
| `gestionarCategorias` | sí | no | no |
| `gestionarUsuarios` | sí | no | no |
| `comprar` | sí | no | sí |

```js
export function puede(sesion, accion) {          // líneas 26-31
  if (!sesion || !PERMISOS[sesion.tipo]) return false;
  return PERMISOS[sesion.tipo].includes(accion);
}
export function inicioDelPanel(sesion) {         // líneas 34-36
  return puede(sesion, "verDashboard") ? "/admin" : "/admin/ordenes";
}
```
- Sin sesión o con un tipo desconocido → `false` para todo. Si alguien escribe `"tipo": "Superadmin"` en `localStorage`, no gana nada.
- Ventaja de tenerla en un solo lugar: si mañana el Vendedor puede ver reportes, se cambia **una línea** y se actualizan el menú, los botones y las guardias. Antes (EP2) había `soloAdmin: true` en el menú y el dashboard, y `esVendedor` en la lista de servicios (commit `9698c31` lo reemplazó).
- Esta tabla **coincide** con los `@PreAuthorize` del backend (Vendedor solo lee boletas y productos; Admin y Cliente compran).

### Dónde se usa `puede`
| Lugar | Archivo:línea | Qué hace |
|---|---|---|
| Menú del panel | `components/admin/MenuLateral.js:8-16` y `:23` | Cada enlace tiene un `permiso`; si `puede` da `false`, no se dibuja |
| Accesos del dashboard | `components/admin/Dashboard.js:65` | Mismo filtro para las tarjetas de acceso |
| Guardia de todo `/admin` | `components/admin/ProtegerPanel.js:31` | Sin `verPanel` (Cliente) → `SinPermiso` + "Volver a la tienda" |
| Guardia por página | `components/admin/SoloAdministrador.js:24` | Sin la acción → `SinPermiso` |
| Botones Editar/Eliminar servicio | `components/admin/ListaProductosAdmin.js:46`, `:67`, `:86` | Solo con `editarProductos` |
| Enlaces a críticos y reportes | `components/admin/ListaProductosAdmin.js:93`, `:98` | Solo con `verCriticos` / `verReportes` |
| Botón Editar en el detalle | `components/admin/DetalleProductoAdmin.js:63` | Solo con `editarProductos` |
| Selector de estado de la orden | `components/admin/BoletaOrden.js:123` | Solo con `cambiarEstadoOrden` |
| Checkout | `app/(tienda)/checkout/page.js:110` | Solo con `comprar` |
| Entrar al panel / barra | `data/sesion.js:97-99` (`puedeEntrarAlPanel`) | Muestra el enlace al panel en la barra y decide adónde ir tras el login |

### `ProtegerPanel` (todo `/admin`)
`app/admin/layout.js` envuelve todas las páginas del panel en `ProtegerPanel`:
- Lee la sesión en un `useEffect` (líneas 15-25). Mientras tanto muestra "Cargando…".
- Sin sesión → `/login?volver=<ruta actual>` (líneas 20-22).
- Con sesión pero sin `verPanel` (un Cliente) → `SinPermiso` (líneas 31-40).
- Con permiso → dibuja `MenuLateral` y la página.

### `SoloAdministrador` (páginas solo de admin)
Se usa así en cada página: `<SoloAdministrador accion="gestionarUsuarios">...</SoloAdministrador>`. Está en categorías (lista, nueva, editar), usuarios (lista, nuevo, detalle, editar, historial), servicios (nuevo, editar, críticos, reportes), reportes y perfil. Si un Vendedor escribe `/admin/usuarios` en la barra de direcciones, ve "sin permiso". Las páginas de órdenes y la lista/detalle de servicios **no** la usan, porque el Vendedor sí puede verlas.

### Por qué el Vendedor no ve el dashboard
- No tiene `verDashboard`. `Dashboard.js:29-32` lo redirige con `window.location.replace(inicioDelPanel(...))` a `/admin/ordenes` (`replace` para que el botón "atrás" no lo devuelva al dashboard).
- El login ya lo manda directo a `/admin/ordenes` (`login/page.js:20`).
- Razón técnica: el dashboard cuenta usuarios con `GET /usuarios`, que en el backend es solo `ADMIN` (403 para el Vendedor). Razón de negocio: el Vendedor solo atiende órdenes y consulta servicios.

### Reglas del backend reflejadas en la pantalla
- **Tipo propio bloqueado**: al editar su propia cuenta, el admin ve el selector de tipo deshabilitado y el texto "No puedes cambiar el tipo de tu propia cuenta." (`EditarUsuario.js:51`, `FormularioUsuario.js:150` y `:157`). El backend igual responde 409 si alguien lo intenta por la API.
- **Versión al editar un servicio**: `EditarProducto.js:38` envía `{ ...datos, version: producto.version }`. Si otra persona (o una compra) cambió el servicio mientras el formulario estaba abierto, el backend responde 409 y el formulario muestra "El servicio fue modificado por otra persona. Recarga y vuelve a intentar.".
- **Motivo de rechazo** visible en el detalle de la orden (`BoletaOrden.js`, commit `a88d5ca`).
- **Precios enteros**: `FormularioProducto.js` rechaza decimales, porque el backend usa `Integer`.

---

## 6. `rutaDeVuelta` y la redirección abierta

### El problema
`/login?volver=/checkout` es cómodo: al entrar, vuelves al checkout. Pero si el código hiciera `window.location.href = volver` sin revisar, alguien podría mandar por correo un enlace real de la tienda como:
```
http://localhost:3000/login?volver=https://sitio-falso.com
```
La víctima ve la tienda verdadera, escribe su clave y termina en un sitio falso que imita la tienda (por ejemplo, "clave incorrecta, vuelve a escribirla"). Eso se llama **redirección abierta** (*open redirect*).

### La solución (`data/auth.js:38-51`)
```js
export function rutaDeVuelta(texto) {
  if (!texto) return null;
  try {
    const url = new URL(texto, window.location.origin);
    if (url.origin !== window.location.origin) return null;
    return url.pathname + url.search;
  } catch (error) {
    return null;
  }
}
```
- Arma la URL completa **como lo haría el navegador** y compara el origen (protocolo + dominio + puerto).
- La versión anterior solo revisaba "empieza con `/` y no con `//`". Eso dejaba pasar trucos como `/\evil.com` o `/<tab>/evil.com`, que el navegador interpreta como otro sitio. Comparar el origen los cubre todos (commit `235d201`).
- Devuelve solo `pathname + search`, nunca una URL absoluta.
- Probado en `tests/datos/sesion.spec.js:181-197`: acepta `/checkout` y `/admin/ordenes?estado=Pagada`; rechaza `//evil.com`, `/\evil.com`, `/\t/evil.com`, `https://evil.com/checkout`, `javascript:alert(1)` y la cadena vacía.
- Se usa en el login (`login/page.js:15`) y en el registro (`registro/page.js:29`).

---

## 7. El frontend no es la única barrera

Todo lo de la sección 5 decide **qué se muestra**. No es seguridad. El código del frontend corre en el navegador del usuario: lo puede leer, editar o saltarse (DevTools, Postman, curl).

| Si alguien... | El frontend | El backend |
|---|---|---|
| Edita `"tipo": "Administrador"` en el `usuario` de `localStorage` | Le dibuja el menú de admin | Lee el rol del **JWT firmado**, que sigue diciendo Cliente → **403** en `/usuarios`, `/productos` (POST/PUT/DELETE), `PATCH /boletas`... Las pantallas quedan vacías o con error |
| Edita el `tipo` dentro del access token | Nada | La firma no coincide → **401**. El frontend renueva con el refresh y recibe un token correcto (con el tipo real) |
| Llama a la API con Postman siendo Vendedor | No interviene | `@PreAuthorize("hasRole('ADMIN')")` → **403** |
| Pide la boleta de otro cliente | No interviene | `BoletaServicio.obtener` compara el dueño → **403** |
| Manda precio 1 en la compra | No interviene | El DTO no tiene campo precio; el total se calcula en el servidor |

Frase para la presentación: "El frontend oculta lo que el rol no puede hacer para que la experiencia sea clara. La seguridad real está en el backend: aunque alguien se salte la pantalla, recibe 403."

---

## 8. Pruebas: Karma + Jasmine

### Cómo están armadas
- Comando: `npm test` → `karma start karma.conf.js`. Necesita Google Chrome (corre `ChromeHeadless`, sin ventana).
- **Jasmine** es el framework de pruebas (`describe`, `it`, `expect`, `spyOn`). **Karma** es quien abre el navegador, carga las pruebas y muestra el resultado.
- `karma.conf.js`: empaqueta las pruebas con webpack + Babel (para entender JSX e `import`), define `process.env.NEXT_PUBLIC_API_URL` como `undefined` (en el navegador no existe `process`), reemplaza `next/link` por un mock, y mide cobertura con istanbul (`coverage/`). Las pruebas corren en orden fijo (`random: false`).
- Son 22 archivos `.spec.js` con 122 casos `it(...)`: 13 de componentes (`tests/componentes/`) y 9 de datos (`tests/datos/`).
- Los componentes se prueban con `@testing-library/react` (render y clic como lo haría un usuario).

### El mock `tests/mocks/apiFalsa.js`
No se puede depender del backend real en las pruebas (tendría que estar encendido, con MySQL, y los datos cambiarían). Entonces:
- `crearApiFalsa()` (línea 194) crea una base en memoria desde `datos-iniciales.json` y hace `spyOn(window, "fetch").and.callFake(responder)` (línea 345). Desde ahí, cada `fetch` de `data/api.js` lo responde la API falsa, no la red.
- Imita el **contrato** del backend: URL `http://localhost:8080/api/v1/`, ids numéricos, JWT con `uso`, `exp` y `ver`, refresh que **rota** y logout que lo invalida, 401 sin token, 403 por rol, 409 por versión vieja o falta de cupos, y la compra que calcula el total "en el servidor".
- `crearTokenFalso(usuario, uso, segundos, version)` (líneas 22-26) arma un JWT de mentira (la firma es el texto `"firma"`); solo importa el payload, porque el frontend nunca revisa firmas. Con `segundos` negativos se crea un token ya vencido.
- `entrarComo(db, correo)` (línea 91) deja una sesión iniciada sin pasar por el formulario.
- `navegacion.irA` (`data/api.js:10-14`) está en un objeto para poder reemplazarlo en las pruebas: dentro de Karma no se puede cambiar de página.

Lo que prueban (ejemplos):
- `api.spec.js`: URL base; sin sesión no manda `Authorization`; con sesión manda `Bearer`; propaga estado y mensaje del backend; 204 sin cuerpo; servidor apagado → estado 0.
- `sesion.spec.js`: login guarda tokens y nunca la clave; F5 restaura; refresh vencido borra; `tokenVencido`; rotación; otra pestaña; sin red no cierra la sesión; logout llama al backend y borra aunque falle; `rutaDeVuelta`; renueva antes si el access venció; renueva UNA vez ante 401; si el refresh es rechazado → `/login?volver=`.
- `carrito.spec.js`: localStorage, tope de stock y de 99, `sincronizarCarrito`.
- `ordenes.spec.js`: la compra envía solo `productoId`, `cantidad` y tarjeta; boleta Rechazada con motivo; 409 al reactivar; 403 del Vendedor.
- `permisos.spec.js` y `MenuLateral.spec.js`: qué ve cada rol.

Límite honesto: la API falsa prueba **lo que el frontend envía y cómo usa las respuestas**. Las reglas reales (bloqueos, BCrypt, firmas) se prueban en el backend. Si el backend cambia su contrato y el mock no, las pruebas del frontend seguirían pasando.

---

## 9. Los 13 commits de la EP3 en el frontend

Los anteriores a `cc6c77a` son de la EP2. Todos los de la EP3 son del 30-11-2026.

| # | Hash | Hora | Mensaje | Qué cambió y por qué |
|---|---|---|---|---|
| 1 | `f9ff1c8` | 22:40:07 | sesion con jwt | Reescribe `data/api.js` (URL 8080, Bearer, `pedir`, renovación ante vencimiento o 401) y `data/sesion.js` (tokens en `localStorage`, `leerPayload`, `tokenVencido`). Crea `data/auth.js` y `lib/permisos.js`. Login y registro ahora usan el backend; antes la clave se comparaba en el navegador. |
| 2 | `7cc27aa` | 22:40:08 | conecto con el backend | Cada archivo de `data/` llama a su endpoint. `ordenes.js` pasa de 103 a 36 líneas: se borran `moverStock`, `siguienteNumero` y la lógica de stock, que ahora hace el backend. Se quita `pagoAprobado` de `lib/validaciones.js` (el pago lo simula el backend). Los formularios muestran los errores del backend. |
| 3 | `c23750b` | 22:40:08 | carrito en localstorage | El carrito deja de ser un recurso de json-server y pasa a `localStorage` (el backend no tiene carrito). El checkout exige sesión y manda a `/login?volver=/checkout`. |
| 4 | `9698c31` | 22:40:08 | permisos del vendedor | Menú, dashboard, lista y detalle de servicios y órdenes usan `puede`. `ProtegerPanel` distingue "sin sesión" (login) de "sin permiso" (Cliente). `SoloAdministrador` se agrega a perfil, servicios nuevo/editar, críticos y reportes. |
| 5 | `cfe1ea9` | 22:40:09 | arreglo los tests | `apiFalsa.js` pasa a imitar al backend Spring (JWT, 401/403, ids numéricos). Pruebas nuevas: `api.spec.js`, `sesion.spec.js`, `permisos.spec.js`, `MenuLateral.spec.js`, `usuarios-categorias.spec.js`. |
| 6 | `15b9cdc` | 22:40:09 | saco json-server | Borra `datos_prueba.json` (ahora vive en el backend), los scripts `api` y `reiniciar-datos` y la dependencia `json-server`. |
| 7 | `235d201` | 23:08:32 | logout y refresh rotativo | Guarda el refresh **nuevo** en cada renovación; `renovarUnaVez`; distingue "rechazado" de "sin conexión"; `salir()` llama a `auth/logout`; `rutaDeVuelta` compara el origen. |
| 8 | `f447ede` | 23:08:33 | limite de 99 en el carrito | `MAXIMO_POR_SERVICIO = 99`, aviso en la página del carrito y `sincronizarCarrito` en el checkout. |
| 9 | `967272a` | 23:08:33 | version al editar servicios | `EditarProducto` manda `version` (409 si alguien cambió el servicio); `FormularioProducto` rechaza decimales. |
| 10 | `a88d5ca` | 23:08:34 | no se puede cambiar el propio rol | Selector de tipo deshabilitado en la propia cuenta; motivo visible en el detalle de la orden. |
| 11 | `f4f780b` | 23:08:34 | tests nuevos | La API falsa rota el refresh y maneja `ver` y `version`; pruebas nuevas para esos casos. |
| 12 | `a78d66e` | 23:08:34 | actualizo readme | Documentación. |
| 13 | `20e5805` | 23:14:21 | fix sesion con varias pestañas | Agrega la espera de 800 ms antes de rendirse cuando otra pestaña rotó el refresh. |


**Ojo con las horas.** Los commits 1 a 6 quedaron registrados en 2 segundos (22:40:07 a 22:40:09), y los 7 a 12 también (23:08:32 a 23:08:34). Eso no es un ritmo humano de trabajo: muestra que se registraron de una vez. Si preguntan, di la verdad (ver la sección honesta de `guia-presentacion-ep3.md`) y demuestra que entiendes cada cambio con esta tabla.

---

## 10. 20 preguntas probables (con respuesta)

**1. ¿Por qué `localStorage` y no cookies?**
Porque es simple y cumple lo que pide la evaluación: la sesión sobrevive al F5, la comparten las pestañas y el backend es stateless con `Authorization: Bearer`, así que no necesita cookies. Como el navegador no manda el token solo, no hay riesgo de CSRF. La desventaja: cualquier JavaScript de la página puede leer `localStorage`, así que un ataque XSS podría robar los tokens. Lo más seguro sería guardar el refresh en una cookie `httpOnly` + `SameSite` y el access solo en memoria, pero eso exige protección CSRF y CORS con credenciales en el backend. Lo dejé como mejora.

**2. ¿Qué pasa si alguien edita el `tipo` en `localStorage`?**
Ve el menú de administrador, porque el frontend lo usa solo para dibujar. Pero cada llamada lleva el JWT firmado, que dice su tipo real. El backend responde 403 y las pantallas quedan vacías o con error. Y si edita el JWT, la firma no coincide y es 401.

**3. ¿Cómo sabes que el token venció?**
Leo el payload del JWT (es Base64, no cifrado) y comparo `exp × 1000` con `Date.now()`, con 10 segundos de margen (`sesion.js:48-54`). Y por si el reloj del PC está mal, si el backend igual responde 401, renuevo una vez y repito.

**4. ¿Qué pasa si dos pestañas renuevan a la vez?**
El backend deja ganar solo a una (UPDATE condicional). La que pierde recibe 401, pero antes de cerrar la sesión mira `localStorage`: si la otra pestaña ya guardó un refresh nuevo, reintenta con ese. Si no está, espera 800 ms y vuelve a mirar. Dentro de una misma pestaña, `renovarUnaVez` hace que todas las llamadas compartan una sola renovación.

**5. ¿Por qué el vendedor no ve el dashboard?**
Porque su rol no tiene `verDashboard` en `lib/permisos.js`. El login lo manda a `/admin/ordenes` y, si escribe `/admin`, `Dashboard.js` lo redirige. Además el dashboard usa `GET /usuarios`, que el backend solo permite al admin.

**6. ¿Dónde se pone el token en cada llamada?**
En un solo lugar: `hacerFetch` en `data/api.js:19-21` agrega `Authorization: Bearer <accessToken>`. Ningún componente llama a `fetch` directo.

**7. ¿Qué formato tienen las respuestas y por qué?**
`{ ok, estado, datos, mensaje, errores }` (`api.js:119-142`). Así cada pantalla revisa `ok` y muestra `mensaje`, sin repetir `try/catch` ni leer códigos HTTP en todos lados. `estado: 0` significa que el backend no respondió.

**8. ¿Cuándo se cierra la sesión sola?**
Solo cuando el backend dice que el refresh no vale (401 o 403 en `auth/refresh`), o cuando el refresh pasó sus 7 días. Si el backend no responde o da 5xx, la sesión se conserva y se muestra "intenta de nuevo".

**9. ¿Por qué un 403 normal no cierra la sesión?**
Porque 403 significa "sé quién eres, pero no puedes". El token está bien; cerrar la sesión no arreglaría nada. Se muestra el mensaje.

**10. ¿Qué hace el botón "Cerrar sesión"?**
Llama a `POST /auth/logout` con el token (el backend sube `version_token` y mata todos los refresh del usuario) y luego borra `localStorage`. Si el backend no responde, igual borra lo local.

**11. Después del logout, ¿el access token sigue sirviendo?**
Sí, hasta 15 minutos, porque el backend no guarda los access. Pero el frontend ya lo borró, y el refresh ya no sirve, así que no se puede renovar.

**12. ¿Qué es `rutaDeVuelta` y qué evita?**
Valida el `?volver=` del login. Arma la URL con `new URL(texto, origin)` y solo acepta si el origen es el mismo sitio. Evita la redirección abierta: que un enlace real de la tienda te mande, después del login, a un sitio falso.

**13. ¿Dónde está el carrito y por qué ahí?**
En `localStorage`, porque el backend no tiene carrito y así se mantiene sin sesión y al recargar. El precio guardado es solo para mostrar: el backend recalcula todo.

**14. ¿Por qué el tope de 99 está en el frontend y en el backend?**
En el frontend, para que el cliente no arme un carrito que va a ser rechazado. En el backend, porque es la regla de verdad: alguien podría mandar 1.000 con Postman.

**15. ¿Qué hace `sincronizarCarrito`?**
Al abrir el checkout, compara el carrito con el catálogo actual: quita servicios que ya no existen y corrige precios, avisando al usuario. Así el total que ve es el que se va a cobrar.

**16. ¿Cómo sabe el checkout si la compra se aprobó?**
El backend responde 201 con la boleta. Si `estado` es `"Pagada"`, vacía el carrito y va a `/compra/exitosa/{id}`; si es `"Rechazada"`, va a `/compra/error/{id}` y conserva el carrito.

**17. ¿Qué es `ProtegerPanel` y qué es `SoloAdministrador`?**
`ProtegerPanel` envuelve todo `/admin` (desde `app/admin/layout.js`): sin sesión → login; Cliente → "sin permiso". `SoloAdministrador` envuelve cada página que solo el admin puede ver (usuarios, categorías, reportes...). Los dos usan `puede`.

**18. ¿Por qué una tabla de permisos y no `if (tipo === "Administrador")` en cada componente?**
Para tener la regla en un solo lugar. Si cambia lo que puede un rol, se edita una línea y cambian a la vez el menú, los botones y las guardias. Y se puede probar sola (`permisos.spec.js`).

**19. ¿Qué es `apiFalsa.js` y por qué no usar el backend real en las pruebas?**
Es un reemplazo de `fetch` que responde como el backend. Así las pruebas no dependen de que Spring y MySQL estén encendidos, siempre parten de los mismos datos y son rápidas. Prueban lo que el frontend envía y cómo reacciona a cada respuesta.

**20. Si el frontend oculta todo, ¿para qué el backend revisa de nuevo?**
Porque el frontend corre en el navegador del usuario y se puede saltar. La seguridad real tiene que estar donde el usuario no puede tocar: en el servidor. El frontend oculta para que la experiencia sea clara; el backend decide.

Preguntas extra:
- *¿Qué pasa si el admin tiene abierto el formulario de un servicio y alguien compra?* Al guardar, el backend responde 409 por la versión y el formulario pide recargar. Así no se pisa el stock.
- *¿Por qué `navegacion.irA` está en un objeto?* Para poder reemplazarlo en las pruebas; dentro de Karma no se puede cambiar de página.
- *¿El frontend valida algo?* Sí: RUN, correo, largo de clave, tarjeta de 16 dígitos, precios enteros. Es para avisar rápido. El backend vuelve a validar todo.

---

## 11. Limitaciones del frontend (para decirlas antes de que pregunten)

- **Tokens en `localStorage`**: si la página tuviera un XSS, el atacante podría leerlos.
- **La sesión restaurada no se confirma con el backend al cargar**: si hubo logout en otro lado, lo notas en la primera llamada que necesite renovar.
- **Otras pestañas no se enteran al instante** de un login o logout (el evento `cambio-sesion` es solo de la pestaña actual; no se escucha el evento `storage`). Se corrige al navegar o recargar.
- **Espera de 800 ms entre pestañas**: si la otra pestaña tarda más en guardar el token, esta cierra la sesión.
- **Una sesión renovable por usuario** (regla del backend): la misma cuenta en dos navegadores termina sacando a uno.
- **Cambiar la propia clave** obliga a volver a entrar cuando vence el access (máx. 15 min).
- **No hay botón para eliminar boletas** en el panel; existe `eliminarOrden` en `data/ordenes.js`, pero solo se usa desde Swagger.
