package com.barberia.service_auth.service;

import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;

import com.barberia.service_auth.model.Rol;
import com.barberia.service_auth.model.Usuario;
import com.barberia.service_auth.repository.RolRepository;
import com.barberia.service_auth.repository.UsuarioRepository;

@Service
public class AuthService
{
    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;
    private final RestClient restClient = RestClient.create();

    @Value("${clientes.service.url}")
    private String clientesUrl;

    @Value("${barberos.service.url}")
    private String barberosUrl;

    public AuthService(UsuarioRepository usuarioRepository, RolRepository rolRepository, JwtService jwtService, PasswordEncoder passwordEncoder)
        {
            this.usuarioRepository = usuarioRepository;
            this.rolRepository = rolRepository;
            this.jwtService = jwtService;
            this.passwordEncoder = passwordEncoder;
        }

    public String registrar(Usuario usuario)
    {
        usuario.setContrasena(passwordEncoder.encode(usuario.getContrasena()));
        usuarioRepository.save(usuario);
        return "Usuario registrado";
    }

    public Map<String, Object> registrarCliente(Map<String, String> datos)
    {
        String correo = texto(datos.get("correo"));
        String clave = texto(datos.get("clave"));
        String nombres = texto(datos.get("nombres"));
        String apellidos = texto(datos.get("apellidos"));
        String rut = texto(datos.get("rut"));
        if (correo.isEmpty() || !correo.contains("@") || clave.length() < 6 || nombres.isEmpty() || apellidos.isEmpty() || rut.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                "Faltan datos: rut, nombres, apellidos, correo valido y clave de al menos 6 caracteres");
        }
        if (usuarioRepository.findByCorreoIgnoreCase(correo).isPresent() || usuarioRepository.findByNombreUsuario(correo).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe una cuenta con ese correo");
        }
        Rol clienteRol = rolRepository.findByNombreRol("CLIENTE")
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Rol CLIENTE no existe"));

        Usuario usuario = new Usuario();
        usuario.setNombreUsuario(correo);
        usuario.setCorreo(correo);
        usuario.setNombre(nombres + " " + apellidos);
        usuario.setContrasena(clave);
        usuario.setRoles(new HashSet<>(Set.of(clienteRol)));
        usuario.setClienteId(buscarOCrearCliente(correo, rut, nombres, apellidos, texto(datos.get("telefono"))));
        registrar(usuario);
        return datosUsuario(usuario);
    }

    public String login(String username, String password)
    {
        return (String) loginCompleto(username, password).get("accessToken");
    }

    public Map<String, Object> loginCompleto(String identificador, String clave)
    {
        if (identificador == null || clave == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Correo o clave incorrectos");
        }
        Usuario user = usuarioRepository.findByCorreoIgnoreCase(identificador.trim())
            .or(() -> usuarioRepository.findByNombreUsuario(identificador.trim()))
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Correo o clave incorrectos"));
        if (!passwordEncoder.matches(clave, user.getContrasena())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Correo o clave incorrectos");
        }
        return emitir(user);
    }

    public Map<String, Object> refrescar(String refreshToken)
    {
        Long id;
        try {
            id = jwtService.leerRefresh(refreshToken);
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Refresh token invalido o expirado");
        }
        Usuario user = usuarioRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Refresh token invalido o expirado"));
        return emitir(user);
    }

    public Map<String, Object> yo(String correo)
    {
        Usuario user = usuarioRepository.findByCorreoIgnoreCase(correo == null ? "" : correo)
            .or(() -> usuarioRepository.findByNombreUsuario(correo == null ? "" : correo))
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Sesion invalida"));
        return datosUsuario(user);
    }

    private Map<String, Object> emitir(Usuario user)
    {
        String rol = rolPrincipal(user);
        if ("CLIENTE".equals(rol) && user.getClienteId() == null) {
            String nombre = user.getNombre() == null ? user.getNombreUsuario() : user.getNombre();
            user.setClienteId(buscarOCrearCliente(user.getCorreo(), "SIN-RUT", nombre, "-", ""));
            if (user.getClienteId() != null) usuarioRepository.save(user);
        }
        if ("BARBERO".equals(rol) && user.getBarberoId() == null) {
            user.setBarberoId(buscarBarbero(user.getCorreo()));
            if (user.getBarberoId() != null) usuarioRepository.save(user);
        }
        List<String> roles = user.getRoles().stream().map(Rol::getNombreRol).collect(Collectors.toList());
        Map<String, Object> respuesta = new LinkedHashMap<>();
        respuesta.put("accessToken", jwtService.generarAccess(user.getCorreo(), roles, rol, user.getClienteId(), user.getBarberoId()));
        respuesta.put("refreshToken", jwtService.generarRefresh(user.getId()));
        respuesta.put("expiraEn", JwtService.ACCESS_SEGUNDOS);
        respuesta.put("usuario", datosUsuario(user));
        return respuesta;
    }

    private Map<String, Object> datosUsuario(Usuario user)
    {
        Map<String, Object> u = new LinkedHashMap<>();
        u.put("id", user.getId());
        u.put("nombre", user.getNombre() == null ? user.getNombreUsuario() : user.getNombre());
        u.put("correo", user.getCorreo());
        u.put("rol", rolPrincipal(user));
        u.put("clienteId", user.getClienteId());
        u.put("barberoId", user.getBarberoId());
        return u;
    }

    private String rolPrincipal(Usuario user)
    {
        Set<String> nombres = user.getRoles().stream().map(Rol::getNombreRol).collect(Collectors.toSet());
        if (nombres.contains("ADMIN")) return "ADMIN";
        if (nombres.contains("BARBERO")) return "BARBERO";
        if (nombres.contains("CLIENTE")) return "CLIENTE";
        return nombres.isEmpty() ? null : nombres.iterator().next();
    }

    private Long buscarOCrearCliente(String correo, String rut, String nombres, String apellidos, String telefono)
    {
        try {
            Map<String, Object> existente = restClient.get()
                .uri(clientesUrl + "/clientes/buscar?email={email}", correo)
                .retrieve()
                .onStatus(s -> s.value() == 404, (req, res) -> { })
                .body(new ParameterizedTypeReference<Map<String, Object>>() { });
            if (existente != null && existente.get("id") != null) {
                return ((Number) existente.get("id")).longValue();
            }
            Map<String, Object> ficha = new LinkedHashMap<>();
            ficha.put("rut", rut);
            ficha.put("nombres", nombres);
            ficha.put("apellidos", apellidos);
            ficha.put("telefono", telefono);
            ficha.put("email", correo);
            ficha.put("tipoCliente", Map.of("id", 1));
            Map<String, Object> creado = restClient.post()
                .uri(clientesUrl + "/clientes")
                .contentType(MediaType.APPLICATION_JSON)
                .body(ficha)
                .retrieve()
                .body(new ParameterizedTypeReference<Map<String, Object>>() { });
            return creado == null || creado.get("id") == null ? null : ((Number) creado.get("id")).longValue();
        } catch (Exception e) {
            System.out.println("[AUTH] No se pudo obtener la ficha de cliente de " + correo + ": " + e.getMessage());
            return null;
        }
    }

    private Long buscarBarbero(String correo)
    {
        try {
            List<Map<String, Object>> barberos = restClient.get()
                .uri(barberosUrl + "/barberos/activos")
                .retrieve()
                .body(new ParameterizedTypeReference<List<Map<String, Object>>>() { });
            if (barberos == null) return null;
            return barberos.stream()
                .filter(b -> correo.equalsIgnoreCase(String.valueOf(b.get("email"))))
                .map(b -> ((Number) b.get("id")).longValue())
                .findFirst().orElse(null);
        } catch (Exception e) {
            System.out.println("[AUTH] No se pudo obtener el barbero de " + correo + ": " + e.getMessage());
            return null;
        }
    }

    private String texto(String valor)
    {
        return valor == null ? "" : valor.trim();
    }
}
