package com.sistema.bitacora.service;

import com.sistema.bitacora.dto.espacio.EspacioRequest;
import com.sistema.bitacora.dto.espacio.EspacioResponse;
import com.sistema.bitacora.entity.Espacio;
import com.sistema.bitacora.entity.enums.EstadoEspacio;
import com.sistema.bitacora.exception.InvalidOperationException;
import com.sistema.bitacora.exception.ResourceNotFoundException;
import com.sistema.bitacora.repository.EspacioRepository;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Sort;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static com.sistema.bitacora.support.EspacioTestDataBuilder.anEspacio;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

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
        @Test
        @DisplayName("Debe retornar vacio cuando el nombre no existe")
        void shouldReturnEmpty_whenNombreNotExists(){
//            Act
            Optional<EspacioResponse> resultado =
                    espacioService.findEspacioByNombre("Sala Inexistente");
//            Assert
            assertThat(resultado).isEmpty();
        }
    }

    // =====================================================================
    // findAllEspacio
    // =====================================================================

    @Nested
    @DisplayName("findAllEspacio()")
    class FindAllEspacio{
        @Test
        @DisplayName("Debe retornar todos los espacios ordenados por nombre acendente")
        void shouldReturnAllOrderByNombreAsc(){
//            Act
            List<EspacioResponse> resultado = espacioService.findAllEspacio();
//            Assert
            assertThat(resultado)
                    .hasSize(3)
                    .extracting(EspacioResponse::getNombreEspacio)
                    .containsExactly("Laboratorio C","Sala A","Sala B");
        }

        @Test
        @DisplayName("Debe retornar lista vacia cuando no hay datos")
        void shouldReturnEmpty_whenNoData(){
//            Arrange
            espacioRepository.deleteAll();
//            Act
            List<EspacioResponse> resultado =  espacioService.findAllEspacio();
//            Assert
            assertThat(resultado)
                    .isEmpty();
        }
    }
    // =====================================================================
    // findByNombreContainingIgnoreCase
    // =====================================================================

    @Nested
    @DisplayName("findByNombreContainingIgnoreCase(String)")
    class FindByNombreContainingIgnoreCase{
        @Test
        @DisplayName("Debe retornar coincidencias parciales ignorando mayúsculas")
        void shouldReturnPartialMatchesIgnoringCase(){
//            Act
            List<EspacioResponse> resultado = espacioService.findByNombreContainingIgnoreCase("sala");

//            Assert
            assertThat(resultado)
                    .hasSize(2)
                    .extracting(EspacioResponse::getNombreEspacio)
                    .containsExactly("Sala A","Sala B");
        }
        @Test
        @DisplayName("Debe retornar vacio cuando no hay coincidencias")
        void shouldReturnEmpty_whenNoMatches(){
//            Act
            List<EspacioResponse> resultado = espacioService.findByNombreContainingIgnoreCase("xyz");
//            Assert
            assertThat(resultado).isEmpty();
        }
    }

    // =====================================================================
    // createEspacio
    // =====================================================================
    @Nested
    @DisplayName("createEspacio(EspacioRequest")
    class CreateEspacio{
        @Test
        @DisplayName("Debe persistir y devolver el DTO cuando el nombre es unico")
        void shouldPersistAndReturnDto_whenNombreIsUnique(){
//            Arrange
            EspacioRequest request = validRequestBuilder()
                    .nombreEspacio("Sala Nueva Unica")
                    .build();
//            Act
            EspacioResponse response=espacioService.createEspacio(request);
//            Assert
            assertThat(response).isNotNull();
            assertThat(response.getId()).isNotNull();
            assertThat(response.getNombreEspacio()).isEqualTo("Sala Nueva Unica");
            assertThat(response.getEstadoActual()).isEqualTo(EstadoEspacio.DISPONIBLE);
            assertThat(response.isActivo()).isTrue();
//            Verificacion en BD
            assertThat(espacioRepository.findById(response.getId()))
                    .as("El espacio debe estar persistido en BD")
                    .isPresent();
        }
        @Test
        @DisplayName("Debe Lanzar InvalidOperationException cuando el nombre ya existe")
        void shouldThrowInvalidOperation_whenNombreAlreadyExists(){
//            Arrange
            EspacioRequest request = validRequestBuilder()
                    .nombreEspacio("Sala A")
                    .build();
//            Act +Assert
            assertThatThrownBy(()->espacioService.createEspacio(request))
                    .isInstanceOf(InvalidOperationException.class)
                    .hasMessageContaining("Ya existe el espacio con el nombre 'Sala A'");
        }
    }

    // =====================================================================
    // updateEspacio
    // =====================================================================
    @Nested
    @DisplayName("updateEspacio(Long,EspacioRequest")
    class UpdateEspacio{
        @Test
        @DisplayName("Debe actualizar y retornar el DTO cuando " +
                "el ID existe y el nombre esta libre")
        void shouldUpdateAndReturn_whenValid(){
//            Arrange
            Long id = espacioSemilla.getId();
            EspacioRequest request = validRequestBuilder()
                    .nombreEspacio("Sala A Modificada")
                    .ubicacion("Piso 10")
                    .capacidad(99)
                    .estadoActual(EstadoEspacio.MANTENIMIENTO)
                    .activo(false)
                    .build();
//            Act
            EspacioResponse response = espacioService.updateEspacio(id,request);
//            Assert
            assertThat(response.getId()).isEqualTo(id);
            assertThat(response.getNombreEspacio()).isEqualTo("Sala A Modificada");
            assertThat(response.getUbicacion()).isEqualTo("Piso 10");
            assertThat(response.getCapacidad()).isEqualTo(99);
            assertThat(response.getEstadoActual()).isEqualTo(EstadoEspacio.MANTENIMIENTO);
            assertThat(response.isActivo()).isFalse();
        }
        @Test
        @DisplayName("Debe lanzar ResourceNotFoundException cuando el ID no existe ")
        void shouldThrowResourceNotFound_whenIdDoesNotExist(){
//            Arrange
            EspacioRequest request = validRequestBuilder().build();
//            Act + Assert
            assertThatThrownBy(()->espacioService.updateEspacio(999_999L,request))
                    .isInstanceOf(ResourceNotFoundException.class)
                    .hasMessageContaining("el espacio no existe");
        }
        @Test
        @DisplayName("Debe lanzar InvalidOperationException cuando " +
                "el nuevo nombre pertenece a otro espacio")
        void shouldThrowInvalidOperationException_whenNombreBelongsToAnotherEspacio(){
//            Arrange - intentamos renombrar "Sala A" a "Sala B" (ya existe)
            Long isSalaA = espacioSemilla.getId();
            EspacioRequest request = validRequestBuilder()
                    .nombreEspacio("Sala B")
                    .build();
//            Act +Assert
            assertThatThrownBy(()->espacioService.updateEspacio(isSalaA,request))
                    .isInstanceOf(InvalidOperationException.class)
                    .hasMessageContaining("el nombre del espacio ya existe");
        }
        @Test
        @DisplayName("Debe permitir actualizar manteniendo el mismo nombre (mismo ID)")
        void shouldAllUpdate_whenKeepingSameNombre(){
//            Arrange
            Long id = espacioSemilla.getId();
            EspacioRequest request = validRequestBuilder()
                    .nombreEspacio("Sala A")
                    .ubicacion("Piso 20")
                    .capacidad(50)
                    .build();
//            Act
            EspacioResponse response = espacioService.updateEspacio(id,request);

//            Assert
            assertThat(response.getNombreEspacio()).isEqualTo("Sala A");
            assertThat(response.getUbicacion()).isEqualTo("Piso 20");
            assertThat(response.getCapacidad()).isEqualTo(50);
        }
    }

    // =====================================================================
    // cambiarActivo
    // =====================================================================
    @Nested
    @DisplayName("cambiarActivo(Long,Boolean)")
    class CambiarActivo{
        @Test
        @DisplayName("Debe cambiar activo de True a False")
        void shouldDeactivate_whenActivoIsTrue(){
//            Arrange
            Long id = espacioSemilla.getId();

//            Act
            EspacioResponse response = espacioService.cambiarActivo(id,false);
//            Assert
            assertThat(response.isActivo()).isFalse();
//            Verificacion en BD
            assertThat(espacioRepository.findById(id))
                    .isPresent()
                    .get()
                    .extracting(Espacio::getActivo)
                    .isEqualTo(false);
        }
//        @Test
//        @DisplayName("Debe cambiar activo de false a true")
//        void shouldActivo_whenActivoIsFalse(){
////            Arrange - 'Laboratorio C' esta inactivo en el dataset
//            Long idLaboratorio = espacioRepository.findByNombreContainingIgnoreCase(
//                    "Laboratorio C", Sort.)
//                    .orElseThrow()
//                    .getId();
//            // Act
//            EspacioResponse response = espacioService.cambiarActivo(idLaboratorio, true);
//
//            // Assert
//            assertThat(response.isActivo()).isTrue();
//
//        }
        @Test
        @DisplayName("Debe lanzar ResponseStatusException 400 cuando activo es null")
        void shouldThrowBadRequest_whenActivoIsNull(){
//            Act + assert
            assertThatThrownBy(()->espacioService.cambiarActivo(espacioSemilla.getId(),null))
                    .isInstanceOf(ResponseStatusException.class)
                    .hasMessageContaining("Debes indicar si el espacio estara activo");
        }
        @Test
        @DisplayName("Debe Lanzar ResourceNotFoundException cuando el Id no existe")
        void shouldThrowResourceNotFound_whenIdDoesNotExist(){
//            Act + Assert
            assertThatThrownBy(()->espacioService.cambiarActivo(999_999L,true))
                    .isInstanceOf(ResourceNotFoundException.class)
                    .hasMessageContaining("el espacio no existe");
        }
    }
}
