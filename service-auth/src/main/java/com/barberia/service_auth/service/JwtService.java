package com.barberia.service_auth.service;

import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;

@Service
public class JwtService
{
    public static final long ACCESS_SEGUNDOS = 15 * 60;
    public static final long REFRESH_SEGUNDOS = 7 * 24 * 60 * 60;

    @Value("${jwt.secret}")
    private String secreto;

    public String generarToken(String username, List<String> roles)
    {
        return generarAccess(username, roles, roles.isEmpty() ? null : roles.get(0), null, null);
    }

    public String generarAccess(String correo, List<String> roles, String rol, Long clienteId, Long barberoId)
    {
        return Jwts.builder()
            .setSubject(correo)
            .claim("roles", roles)
            .claim("rol", rol)
            .claim("clienteId", clienteId)
            .claim("barberoId", barberoId)
            .claim("tipo", "access")
            .setIssuedAt(new Date())
            .setExpiration(new Date(System.currentTimeMillis() + ACCESS_SEGUNDOS * 1000))
            .signWith(Keys.hmacShaKeyFor(secreto.getBytes()), SignatureAlgorithm.HS256)
            .compact();
    }

    public String generarRefresh(Long usuarioId)
    {
        return Jwts.builder()
            .setSubject(String.valueOf(usuarioId))
            .claim("tipo", "refresh")
            .setIssuedAt(new Date())
            .setExpiration(new Date(System.currentTimeMillis() + REFRESH_SEGUNDOS * 1000))
            .signWith(Keys.hmacShaKeyFor(secreto.getBytes()), SignatureAlgorithm.HS256)
            .compact();
    }

    public Long leerRefresh(String token)
    {
        Claims claims = Jwts.parserBuilder()
            .setSigningKey(Keys.hmacShaKeyFor(secreto.getBytes()))
            .build()
            .parseClaimsJws(token)
            .getBody();
        if (!"refresh".equals(claims.get("tipo", String.class))) {
            throw new IllegalArgumentException("No es refresh token");
        }
        return Long.valueOf(claims.getSubject());
    }
}
