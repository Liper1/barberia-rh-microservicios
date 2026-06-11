package com.barberia.service_clientes.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import com.barberia.service_clientes.model.Cliente;
import com.barberia.service_clientes.repository.ClienteRepository;
import com.barberia.service_clientes.repository.TipoClienteRepository;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class) // Usamos Mockito para simular objetos
class ClienteServiceTest
{
    @Mock
    private ClienteRepository clienteRepository; // Simulamos el repositorio

    @Mock
    private TipoClienteRepository tipoClienteRepository; // Simulamos el repositorio de tipos

    @InjectMocks
    private ClienteService clienteService; // Inyectamos los mocks en el servicio real

    @Test
    @DisplayName("Debería guardar un cliente correctamente y asignar fecha de registro")
    void guardarClienteTest()
    {
        // --- 1. PREPARACIÓN (Arrange) ---
        Cliente cliente = new Cliente();
        cliente.setNombres("Carlos");
        cliente.setApellidos("Soto");
        cliente.setRut("11222333-4");

        // Como no queremos usar una base de datos real, le decimos a Mockito:
        // "Cuando alguien llame a save() con cualquier Cliente, devuélvelo con ID 1"
        when(clienteRepository.save(any(Cliente.class))).thenAnswer(invocation -> {
            Cliente c = invocation.getArgument(0);
            c.setId(1L);
            return c;
        });

        // --- 2. EJECUCIÓN (Act) ---
        Cliente resultado = clienteService.guardar(cliente);

        // --- 3. VERIFICACIÓN (Assert) ---
        assertNotNull(resultado); // El servicio no devolvió un nulo
        assertEquals(1L, resultado.getId()); // El ID es el que configuramos en el simulacro
        assertEquals("Carlos", resultado.getNombres()); // Los datos no se alteraron en el camino
        // El servicio debe asignar la fecha de registro automáticamente si viene nula
        assertEquals(LocalDate.now(), resultado.getFechaRegistro());
        // Verificamos que el repositorio fue llamado exactamente 1 vez
        verify(clienteRepository, times(1)).save(cliente);
    }

    @Test
    @DisplayName("Debería buscar un cliente por su ID")
    void buscarPorIdTest()
    {
        // --- 1. PREPARACIÓN ---
        Cliente cliente = new Cliente();
        cliente.setId(5L);
        cliente.setNombres("Andrea");

        // Simulamos que el cliente con ID 5 existe en la base de datos
        when(clienteRepository.findById(5L)).thenReturn(Optional.of(cliente));

        // --- 2. EJECUCIÓN ---
        Optional<Cliente> resultado = clienteService.buscarPorId(5L);

        // --- 3. VERIFICACIÓN ---
        assertTrue(resultado.isPresent(), "El cliente debe existir");
        assertEquals("Andrea", resultado.get().getNombres());
        verify(clienteRepository, times(1)).findById(5L);
    }

    @Test
    @DisplayName("Debería listar todos los clientes")
    void listarTodosTest()
    {
        // --- 1. PREPARACIÓN ---
        Cliente cliente1 = new Cliente();
        cliente1.setNombres("Carlos");
        Cliente cliente2 = new Cliente();
        cliente2.setNombres("Andrea");

        when(clienteRepository.findAll()).thenReturn(List.of(cliente1, cliente2));

        // --- 2. EJECUCIÓN ---
        List<Cliente> resultado = clienteService.listarTodos();

        // --- 3. VERIFICACIÓN ---
        assertEquals(2, resultado.size(), "Deben retornarse los 2 clientes simulados");
        verify(clienteRepository, times(1)).findAll();
    }
}
