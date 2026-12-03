package com.sistema.bitacora.service;

import com.sistema.bitacora.dto.espacio.EspacioRequest;
import com.sistema.bitacora.dto.espacio.EspacioResponse;
import com.sistema.bitacora.entity.Espacio;
import com.sistema.bitacora.entity.enums.EstadoEspacio;
import com.sistema.bitacora.repository.EspacioRepository;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.Optional;

import static com.sistema.bitacora.support.EspacioTestDataBuilder.anEspacio;
import static org.assertj.core.api.Assertions.assertThat;

/**
 * Pruebas de integración de {@link EspacioServiceImpl}.
 *
 * <p>A diferencia de {@code @DataJpaTest}, este test levanta el contexto
 * completo de Spring (servicios, repositorios, converters, validators) y
 * prueba el flujo DTO → servicio → repositorio → BD → DTO.
 *
 * <p>{@code @Transactional} garantiza rollback por test, aislando el estado
 * entre pruebas (mismo efecto que {@code @DataJpaTest} pero explícito).
 *
 * <p>Lo que se prueba:
 * <ul>
 *   <li>Caminos felices de cada método.</li>
 *   <li>Excepciones de negocio ({@code InvalidOperationException},
 *       {@code ResourceNotFoundException}).</li>
 *   <li>Validaciones del servicio ({@code ResponseStatusException} para
 *       {@code activo=null}).</li>
 *   <li>Comportamiento real de H2 con el converter y las constraints.</li>
 * </ul>
 */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
@DisplayName("EspacioServiceImpl - Pruebas de Integracion")
public class EspacioServiceImplIntegrationTest {
    @Autowired
    private EspacioService espacioService;
    @Autowired
    private EspacioRepository espacioRepository;

    private Espacio espacioSemilla;

    @BeforeEach
    void setUp(){
        // Dataset determinista: 3 espacios, uno de ellos inactivo
        espacioSemilla = espacioRepository.save(
                anEspacio()
                        .withNombreEspacio("Sala A")
                        .withUbicacion("Piso 1")
                        .withCapacidad(20)
                        .withEstadoActual(EstadoEspacio.DISPONIBLE)
                        .withActivo(true)
                        .build());

        espacioRepository.save(anEspacio()
                .withNombreEspacio("Sala B")
                .withUbicacion("Piso 1")
                .withCapacidad(15)
                .withEstadoActual(EstadoEspacio.OCUPADO)
                .withActivo(true)
                .build());

        espacioRepository.save(anEspacio()
                .withNombreEspacio("Laboratorio C")
                .withUbicacion("Piso 2")
                .withCapacidad(30)
                .withEstadoActual(EstadoEspacio.DISPONIBLE)
                .withActivo(false)
                .build());
    }
//    Helper: construye un espacio request valido por defecto
    private static EspacioRequest.EspacioRequestBuilder validRequestBuilder(){
        return EspacioRequest.builder()
                .nombreEspacio("Sala Nueva")
                .ubicacion("Piso 4")
                .capacidad(25)
                .estadoActual(EstadoEspacio.DISPONIBLE)
                .activo(true);
    }
    // =====================================================================
    // findEspacioById
    // =====================================================================
    @Nested
    @DisplayName("findEspacioById(Long)")
    class FindEspacioById{
        @Test
        @DisplayName("Debe retornar el DTO cuando el id exista")
        void shouldReturnDto_whenIdExists(){
//            Act
            Optional< EspacioResponse> resultado =
                    espacioService.findEspacioById(espacioSemilla.getId());

//            Assert
            assertThat(resultado).isPresent();
            assertThat(resultado.get().getNombreEspacio()).isEqualTo("Sala A");
            assertThat(resultado.get().getEstadoActual()).isEqualTo(EstadoEspacio.DISPONIBLE);
        }

        @Test
        @DisplayName("Debe retornar vacio cuando el id no existe")
        void shouldReturnEmpty_whenIdNotExists(){
//            Act
            Optional<EspacioResponse> resultado =
                    espacioService.findEspacioById(999_999L);
//            Assert
            assertThat(resultado).isEmpty();
        }
    }
    // =====================================================================
    // findEspacioByNombre
    // =====================================================================
    @Nested
    @DisplayName("findEspacioByNombre(String)")
    class findEspacioByNombre{
        @Test
        @DisplayName("Debe retornar el DTO cuando el nombre existe")
        void shoulReturnDto_whenNombreExists(){
//            Act
            Optional<EspacioResponse> resultado =
                    espacioService.findEspacioByNombre("Sala A");
//            Assert
            assertThat(resultado).isPresent();
            assertThat(resultado.get().getNombreEspacio()).isEqualTo("Sala A");
        }
    }
}
