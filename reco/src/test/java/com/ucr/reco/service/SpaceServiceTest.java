package com.ucr.reco.service;
import com.ucr.reco.model.Space;
import com.ucr.reco.repository.SpaceJpaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
// Activa la integracion de Mockito con JUnit 5
@ExtendWith(MockitoExtension.class)
public class SpaceServiceTest {
    // Crea un mock del repositorio (no usa BD real)
    @Mock
    private SpaceJpaRepository repository;

    // Crea una instancia real del servicio e inyecta el mock
    @InjectMocks
    private SpaceService spaceService;

    private Space space;

    // Se ejecuta antes de cada prueba para preparar los datos
    @BeforeEach
    void setUp() {
        space = new Space(1, "Sala A", "Edificio 1", "Creativo", 5000.0);
    }

    // PRUEBA 1: Agregar un espacio exitosamente
    @Test
    void cuandoEspacioNoExiste_debeGuardarloCorrectamente() {
        // Arrange: el espacio no existe en la BD simulada
        when(repository.getByName("Sala A")).thenReturn(null);
        when(repository.save(any(Space.class))).thenReturn(space);

        // Act: se llama al metodo del servicio
        Space resultado = spaceService.add(space);

        // Assert: se verifica que el resultado sea correcto
        assertNotNull(resultado);
        assertEquals("Sala A", resultado.getName());
        assertEquals(5000.0, resultado.getPrice());

        // Verify: se confirma que el repositorio fue invocado
        verify(repository, times(1)).save(any(Space.class));
    }

    // PRUEBA 2: Intentar agregar un espacio con nombre duplicado
    @Test
    void cuandoEspacioYaExiste_debeRetornarNull() {
        // Arrange: el repositorio devuelve un espacio existente
        when(repository.getByName("Sala A")).thenReturn(space);

        // Act
        Space resultado = spaceService.add(space);

        // Assert: el servicio debe devolver null si el nombre ya existe
        assertNull(resultado);

        // Verify: el repositorio NO debe guardar nada
        verify(repository, never()).save(any(Space.class));
    }

    // PRUEBA 3: Agregar un espacio con campos nulos
    @Test
    void cuandoCamposNulos_debeRetornarNull() {
        // Arrange: espacio sin nombre ni location
        Space espacioInvalido = new Space(null, null, null, "Aula", 3000.0);
        when(repository.getByName(null)).thenReturn(null);

        // Act
        Space resultado = spaceService.add(espacioInvalido);

        // Assert
        assertNull(resultado);
        verify(repository, never()).save(any(Space.class));
    }

    // PRUEBA 4: Error inesperado en el repositorio (thenThrow)
    @Test
    void cuandoRepositorioFalla_debeLanzarExcepcion() {
        // Arrange: el repositorio lanza una excepcion al guardar
        when(repository.getByName("Sala A")).thenReturn(null);
        when(repository.save(any(Space.class)))
                .thenThrow(new RuntimeException("Error al conectar con la base de datos"));

        // Act + Assert: se espera que la excepcion se propague
        RuntimeException ex = assertThrows(RuntimeException.class, () -> {
            spaceService.add(space);
        });

        assertEquals("Error al conectar con la base de datos", ex.getMessage());
    }

    // PRUEBA 5: Obtener lista de todos los espacios
    @Test
    void cuandoSeLlamaFindAll_debeRetornarListaDeEspacios() {
        // Arrange
        Space space2 = new Space(2, "Sala B", "Edificio 2", "Aula", 3000.0);
        when(repository.findAll()).thenReturn(Arrays.asList(space, space2));

        // Act
        List<Space> resultado = spaceService.findAll();

        // Assert
        assertNotNull(resultado);
        assertEquals(2, resultado.size());
        verify(repository, times(1)).findAll();
    }

    // PRUEBA 6: Cambiar precio de un espacio existente
    @Test
    void cuandoEspacioExiste_debeCambiarPrecioCorrectamente() {
        // Arrange
        when(repository.findById(1)).thenReturn(Optional.of(space));
        space.setPrice(8000.0);
        when(repository.save(any(Space.class))).thenReturn(space);

        // Act
        Space resultado = spaceService.changePrice(1, 8000.0);

        // Assert
        assertNotNull(resultado);
        assertEquals(8000.0, resultado.getPrice());
        verify(repository, times(1)).save(any(Space.class));
    }

    // PRUEBA 7: Cambiar precio de espacio inexistente
    @Test
    void cuandoEspacioNoExisteParaCambiarPrecio_debeRetornarNull() {
        // Arrange: findById devuelve Optional vacio
        when(repository.findById(99)).thenReturn(Optional.empty());

        // Act
        Space resultado = spaceService.changePrice(99, 8000.0);

        // Assert
        assertNull(resultado);
        verify(repository, never()).save(any(Space.class));
    }

    // PRUEBA 8: Eliminar un espacio existente
    @Test
    void cuandoEspacioExisteParaEliminar_debeEliminarloYRetornarlo() {
        // Arrange
        when(repository.getById(1)).thenReturn(space);
        doNothing().when(repository).deleteById(1);

        // Act
        Space resultado = spaceService.delete(1);

        // Assert
        assertNotNull(resultado);
        assertEquals(1, resultado.getId());
        verify(repository, times(1)).deleteById(1);
    }

}
