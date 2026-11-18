package com.barberia.gateway.filter;

import java.nio.charset.StandardCharsets;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import reactor.core.publisher.Mono;

@Component
public class JwtAuthenticationFilter implements GlobalFilter, Ordered {

    @Value("${jwt.secret}")
    private String secreto;

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest original = exchange.getRequest();
        ServerHttpRequest request = original.mutate()
                .headers(h -> {
                    h.remove("X-Usuario");
                    h.remove("X-Roles");
                    h.remove("X-Usuario-Correo");
                    h.remove("X-Usuario-Rol");
                    h.remove("X-Cliente-Id");
                    h.remove("X-Barbero-Id");
                })
                .build();
        ServerWebExchange limpio = exchange.mutate().request(request).build();

        String path = request.getURI().getPath();
        if (path.startsWith("/api/v1/")) {
            path = path.substring(7);
        }
        HttpMethod metodo = request.getMethod();

        // Dejar pasar rutas publicas y las peticiones OPTIONS (preflight CORS)
        if (metodo == HttpMethod.OPTIONS || esRutaPublica(path, metodo)) {
            return chain.filter(limpio);
        }

        // Debe venir la cabecera Authorization con formato Bearer
        String authHeader = request.getHeaders().getFirst("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return rechazar(limpio, HttpStatus.UNAUTHORIZED,
                    "Falta el token. Envia la cabecera 'Authorization: Bearer <token>'");
        }

        Claims claims;
        try {
            claims = Jwts.parserBuilder()
                    .setSigningKey(Keys.hmacShaKeyFor(secreto.getBytes()))
                    .build()
                    .parseClaimsJws(authHeader.substring(7))
                    .getBody();
        } catch (Exception e) {
            return rechazar(limpio, HttpStatus.UNAUTHORIZED, "Token invalido o expirado");
        }
        if ("refresh".equals(claims.get("tipo", String.class))) {
            return rechazar(limpio, HttpStatus.UNAUTHORIZED, "Token invalido o expirado");
        }

        String rol = claims.get("rol", String.class);
        if (rol == null) {
            @SuppressWarnings("unchecked")
            List<String> roles = claims.get("roles", List.class);
            rol = roles == null || roles.isEmpty() ? "" : roles.get(0);
        }
        String clienteId = claims.get("clienteId") == null ? "0" : String.valueOf(claims.get("clienteId"));
        String barberoId = claims.get("barberoId") == null ? "0" : String.valueOf(claims.get("barberoId"));

        if (!permitido(rol, metodo, path, clienteId)) {
            return rechazar(limpio, HttpStatus.FORBIDDEN, "No tienes permisos para esta operacion");
        }

        ServerHttpRequest.Builder conUsuario = request.mutate()
                .header("X-Usuario", claims.getSubject())
                .header("X-Roles", rol)
                .header("X-Usuario-Correo", claims.getSubject())
                .header("X-Usuario-Rol", rol);
        if ("CLIENTE".equals(rol)) {
            conUsuario.header("X-Cliente-Id", clienteId);
        }
        if ("BARBERO".equals(rol)) {
            conUsuario.header("X-Barbero-Id", barberoId);
        }
        return chain.filter(limpio.mutate().request(conUsuario.build()).build());
    }

    /** Rutas que no requieren token. */
    private boolean esRutaPublica(String path, HttpMethod metodo) {
        if (path.equals("/aut/login") || path.equals("/aut/registrar") || path.equals("/aut/refresh")
                || path.contains("/v3/api-docs")
                || path.startsWith("/swagger-ui")
                || path.equals("/swagger-ui.html")
                || path.startsWith("/webjars")) {
            return true;
        }
        if (metodo != HttpMethod.GET) {
            return false;
        }
        return path.equals("/servicios") || path.startsWith("/servicios/")
                || path.equals("/barberos") || path.startsWith("/barberos/")
                || path.equals("/citas/ocupadas")
                || path.equals("/citas/estados")
                || path.equals("/pagos/metodos");
    }

    private boolean permitido(String rol, HttpMethod metodo, String path, String clienteId) {
        if (path.equals("/aut/yo")) {
            return metodo == HttpMethod.GET;
        }
        if ("ADMIN".equals(rol)) {
            return true;
        }
        if ("BARBERO".equals(rol)) {
            return metodo == HttpMethod.GET && (empiezaCon(path, "/servicios") || empiezaCon(path, "/barberos")
                    || empiezaCon(path, "/citas") || empiezaCon(path, "/pagos"));
        }
        if ("CLIENTE".equals(rol)) {
            if (metodo == HttpMethod.POST) {
                return path.equals("/citas") || path.equals("/pagos");
            }
            if (metodo == HttpMethod.PUT) {
                return path.equals("/clientes/" + clienteId);
            }
            if (metodo == HttpMethod.GET) {
                return path.equals("/citas") || path.equals("/pagos")
                        || path.matches("/citas/\\d+") || path.matches("/pagos/\\d+")
                        || path.matches("/pagos/cita/\\d+")
                        || path.equals("/pagos/estados")
                        || path.equals("/citas/cliente/" + clienteId)
                        || path.equals("/clientes/" + clienteId);
            }
        }
        return false;
    }

    private boolean empiezaCon(String path, String base) {
        return path.equals(base) || path.startsWith(base + "/");
    }

    /** Corta la peticion devolviendo un JSON con el error. */
    private Mono<Void> rechazar(ServerWebExchange exchange, HttpStatus status, String mensaje) {
        exchange.getResponse().setStatusCode(status);
        exchange.getResponse().getHeaders().setContentType(MediaType.APPLICATION_JSON);
        String body = "{\"mensaje\": \"" + mensaje + "\"}";
        DataBuffer buffer = exchange.getResponse()
                .bufferFactory()
                .wrap(body.getBytes(StandardCharsets.UTF_8));
        return exchange.getResponse().writeWith(Mono.just(buffer));
    }

    @Override
    public int getOrder() {
        // Se ejecuta antes del enrutamiento
        return -1;
    }
}
