package com.barberia.gateway.filter;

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

/**
 * Filtro global del gateway que valida el token JWT emitido por service-auth.
 *
 * Reglas de acceso:
 *  - Rutas publicas (login, registro y Swagger): pasan sin token.
 *  - Resto de rutas: exigen cabecera "Authorization: Bearer <token>" valida.
 *  - Permisos por rol:
 *      * GET (lectura)            -> cualquier usuario autenticado
 *      * POST/PUT/DELETE (escritura) -> solo usuarios con rol ADMIN
 */
@Component
public class JwtAuthenticationFilter implements GlobalFilter, Ordered {

    @Value("${jwt.secret}")
    private String secreto;

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        String path = request.getURI().getPath();

        // Dejar pasar rutas publicas y las peticiones OPTIONS (preflight CORS)
        if (esRutaPublica(path) || request.getMethod() == HttpMethod.OPTIONS) {
            return chain.filter(exchange);
        }

        // Debe venir la cabecera Authorization con formato Bearer
        String authHeader = request.getHeaders().getFirst("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return rechazar(exchange, HttpStatus.UNAUTHORIZED,
                    "Falta el token. Envia la cabecera 'Authorization: Bearer <token>'");
        }

        String token = authHeader.substring(7);

        try {
            // Valida la firma y la expiracion del token
            Claims claims = Jwts.parserBuilder()
                    .setSigningKey(Keys.hmacShaKeyFor(secreto.getBytes()))
                    .build()
                    .parseClaimsJws(token)
                    .getBody();

            @SuppressWarnings("unchecked")
            List<String> roles = claims.get("roles", List.class);
            if (roles == null) {
                roles = List.of();
            }

            // Autorizacion por permisos: escritura solo para ADMIN
            HttpMethod metodo = request.getMethod();
            boolean esEscritura = metodo == HttpMethod.POST
                    || metodo == HttpMethod.PUT
                    || metodo == HttpMethod.DELETE
                    || metodo == HttpMethod.PATCH;

            if (esEscritura && !roles.contains("ADMIN")) {
                return rechazar(exchange, HttpStatus.FORBIDDEN,
                        "No tienes permisos para esta operacion (se requiere rol ADMIN)");
            }

            // Token valido: propaga usuario y roles a los microservicios por si los necesitan
            ServerHttpRequest requestConUsuario = request.mutate()
                    .header("X-Usuario", claims.getSubject())
                    .header("X-Roles", String.join(",", roles))
                    .build();

            return chain.filter(exchange.mutate().request(requestConUsuario).build());

        } catch (Exception e) {
            return rechazar(exchange, HttpStatus.UNAUTHORIZED, "Token invalido o expirado");
        }
    }

    /** Rutas que no requieren token. */
    private boolean esRutaPublica(String path) {
        return path.startsWith("/aut/")
                || path.contains("/v3/api-docs")
                || path.startsWith("/swagger-ui")
                || path.equals("/swagger-ui.html")
                || path.startsWith("/webjars");
    }

    /** Corta la peticion devolviendo un JSON con el error. */
    private Mono<Void> rechazar(ServerWebExchange exchange, HttpStatus status, String mensaje) {
        exchange.getResponse().setStatusCode(status);
        exchange.getResponse().getHeaders().setContentType(MediaType.APPLICATION_JSON);
        String body = "{\"error\": \"" + mensaje + "\"}";
        DataBuffer buffer = exchange.getResponse()
                .bufferFactory()
                .wrap(body.getBytes());
        return exchange.getResponse().writeWith(Mono.just(buffer));
    }

    @Override
    public int getOrder() {
        // Se ejecuta antes del enrutamiento
        return -1;
    }
}
