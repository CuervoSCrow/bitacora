package com.sistema.bitacora.dto;

import com.sistema.bitacora.dto.espacio.EspacioRequest;
import com.sistema.bitacora.entity.Espacio;
import com.sistema.bitacora.entity.enums.EstadoEspacio;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.assertj.core.api.Assert;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Set;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Pruebas unitarias de las restricciones Bean Validation declaradas en
 * {@link EspacioRequest}.
 *
 * <p>Estrategia:
 * <ul>
 *   <li><b>Test unitario puro</b>: NO levanta Spring, NO usa base de datos.
 *       Solo instancia un {@link Validator} de Jakarta Bean Validation.</li>
 *   <li><b>Milisegundos</b> por test: ideal para correr en cada commit.</li>
 *   <li>Verifica <b>mensajes literales</b>: los mensajes son contrato con el
 *       cliente (el frontend los muestra al usuario).</li>
 *   <li><b>Casos borde</b>: null, vacío, solo espacios, mínimo, máximo,
 *       mínimo-1, máximo+1.</li>
 * </ul>
 *
 * <p>El {@code ValidatorFactory} se crea una sola vez en {@link BeforeAll}
 * y se cierra en {@link AfterAll} para no filtrar recursos entre tests.
 */
@DisplayName("EspacioRequest - validaciones Bean Validation")
class EspacioRequestValidationTest {
    private static ValidatorFactory validatorFactory;
    private static Validator validator;

    @BeforeAll
    static void setUpValidator() {
        validatorFactory = Validation.buildDefaultValidatorFactory();
        validator = validatorFactory.getValidator();
    }

    @AfterAll
    static void closeValidatorFactory() {
        if (validatorFactory != null) {
            validatorFactory.close();
        }
    }
    // =====================================================================
    // Helpers
    // =====================================================================

    /**
     * Builder con valores por defecto VÁLIDOS. Cada test sobrescribe solo
     * el campo que quiere invalidar. Así el test es explícito sobre qué
     * regla está probando.
     */
    private static EspacioRequest.EspacioRequestBuilder validRequestBuilder() {
        return EspacioRequest.builder()
                .nombreEspacio("Sala Principal")
                .ubicacion("Piso 1")
                .capacidad(20)
                .estadoActual(EstadoEspacio.DISPONIBLE)
                .activo(true);
    }

    private static Set<String> violationMessages(EspacioRequest request) {
        return validator.validate(request).stream()
                .map(ConstraintViolation::getMessage)
                .collect(Collectors.toSet());
    }

    private static Set<String> violatedProperties(EspacioRequest request) {
        return validator.validate(request).stream()
                .map((v -> v.getPropertyPath().toString()))
                .collect(Collectors.toSet());
    }

    // =====================================================================
    // Caso feliz
    // =====================================================================
    @Test
    @DisplayName("Un request valido no debe generar violaciones")
    void shouldHaveNoViolations_whenRequestIsValid() {
//        Act
        Set<ConstraintViolation<EspacioRequest>> violations =
                validator.validate(validRequestBuilder().build());
//        Assert
        assertThat(violations)
                .as("Un request con todos los campos válidos no debe violar ninguna regla")
                .isEmpty();
    }

    // =====================================================================
    // nombreEspacio
    // =====================================================================
    @Nested
    @DisplayName("nombreEspacio")
    class nombreEspacioValidation {
        @Test
        @DisplayName("Debe fallar cuando es nulo")
        void showFail_WhenNull() {
//            Arrange
            EspacioRequest request = validRequestBuilder()
                    .nombreEspacio(null)
                    .build();
//            Act + Arrange
            assertThat(violationMessages(request))
                    .containsExactly("El nombre del espacio es obligatorio");

        }

        @Test
        @DisplayName("Debe fallar cuando este vacio")
        void shouldFail_whenEmpty() {
//            Arrange
            EspacioRequest request = validRequestBuilder()
                    .nombreEspacio("")
                    .build();
//            Act + Assert
            assertThat(violationMessages(request))
                    .as("Un String vacío dispara @NotBlank Y @Size simultáneamente")
                    .containsExactlyInAnyOrder(
                            "El nombre del espacio es obligatorio",
                            "El nombre debe tener entre 2 y 100 caracteres"
                    );
        }

        @Test
        @DisplayName("Debe de fallar cuando es solo espacios en blanco")
        void shouldFail_whenBlank() {
//            Arrange
            EspacioRequest request = validRequestBuilder()
                    .nombreEspacio("   ")
                    .build();
//            Act + Assert
            assertThat(violationMessages(request))
                    .as("@NoBlack rechaza cadenas de solo espacios")
                    .contains("El nombre del espacio es obligatorio");
        }

        @Test
        @DisplayName("Debe fallar cuando tiene 1 caracter (min=2)")
        void shouldFail_wheenTooShort() {
            //            Arrange
            EspacioRequest request = validRequestBuilder()
                    .nombreEspacio("A")
                    .build();

//            Act + Assert
            assertThat(violationMessages(request))
                    .contains("El nombre debe tener entre 2 y 100 caracteres");
        }

        @Test
        @DisplayName("Debe fallar cuando tiene 101 caracteres")
        void shouldFail_whenTooLong(){
//            Arrange
            EspacioRequest request = validRequestBuilder()
                    .nombreEspacio("A".repeat(101))
                    .build();
//            Act + Assert
            assertThat(violationMessages(request))
                    .contains("El nombre debe tener entre 2 y 100 caracteres");
        }
    }

    // =====================================================================
    // ubicacion
    // =====================================================================

    @Nested
    @DisplayName("ubicacion")
    class UbicacionVlidation{
        @Test
        @DisplayName("Debe fallar cuando es nula")
        void shouldFail_whenNull(){
//            Arrange
            EspacioRequest request = validRequestBuilder()
                    .ubicacion(null)
                    .build();
//            Act + Assert
            assertThat(violationMessages(request))
                    .containsExactly("La ubicación es obligatoria.");
        }

        @Test
        @DisplayName("Debe fallar cuando este vacia")
        void shouldFail_whenEmpty(){
//            Arrange
            EspacioRequest request = validRequestBuilder()
                    .ubicacion("")
                    .build();
//            Act + Assert
            assertThat(violationMessages(request))
                    .contains("La ubicación es obligatoria.");
        }

        @Test
        @DisplayName("Debe fallar cuando es solo espacios en blanco")
        void shouldFail_whenBlank(){
//            Arrange
            EspacioRequest request = validRequestBuilder()
                    .ubicacion("    ")
                    .build();
//            Act + Assert
            assertThat(violationMessages(request))
                    .contains("La ubicación es obligatoria.");
        }

        @Test
        @DisplayName("Debe fallar al exceder 150 caracteres")
        void shouldFail_whenTooLong(){
//            Arrange
            EspacioRequest request = validRequestBuilder()
                    .ubicacion("A".repeat(151))
                    .build();
//            Act + Assert
            assertThat(violationMessages(request))
                    .contains("La ubicación no puede superar 150 caracteres");
        }

        @Test
        @DisplayName("Debe aceptar exactamente 150 caracteres (borde superior)")
        void shouldAccept_whenExactly150Chars(){
//            Arrange
            EspacioRequest request = validRequestBuilder()
                    .ubicacion("A".repeat(150))
                    .build();
            assertThat(validator.validate(request))
                    .as("El borde superior del @Size es valido")
                    .isEmpty();
        }
    }

    // =====================================================================
    // capacidad
    // =====================================================================
    @Nested
    @DisplayName("capacidad")
    class capacidadValidation{
        @Test
        @DisplayName("Debe fallar cuando es nula")
        void shouldFail_whenNull(){
//            Arrange
            EspacioRequest request = validRequestBuilder()
                    .capacidad(null)
                    .build();
            //        Act - assert
            assertThat(violationMessages(request))
                    .containsExactly("La Capacidad es obligatorio.");
        }

        @ParameterizedTest(name="capacidad={0} debe fallar (min=1)")
        @ValueSource(ints={0,-1,-100})
        @DisplayName("Debe fallar cuando es menor a 1")
        void shouldFail_whenBelowMin(int capacidadInvalida){
//        Arrange
            EspacioRequest request = validRequestBuilder()
                    .capacidad(capacidadInvalida)
                    .build();
//        Act + Arrange
            assertThat(violationMessages(request))
                    .contains("La Capacidad debe ser mayor a 0");
        }

        @ParameterizedTest(name="capacidad={0} debe fallar (max=1000)")
        @ValueSource(ints={1001,5000})
        @DisplayName("Debe falar cuando supere 1000")
        void shouldFail_whenAboveMax(int capacidadInvalida){
//        Arrange
            EspacioRequest request = validRequestBuilder()
                    .capacidad(capacidadInvalida)
                    .build();
//        Act + Assert
            assertThat(violationMessages(request))
                    .contains("La capacidad no puede superar 1000");
        }

        @Test
        @DisplayName("Debe aceptar exactamente 1 (borde inferior)")
        void shouldAccept_whenExactly(){
//        Arrange
            EspacioRequest request = validRequestBuilder()
                    .capacidad(1)
                    .build();
//        Act +Assert
            assertThat(validator.validate(request)).isEmpty();
        }
        @Test
        @DisplayName("Debe aceptar exactamente 1000")
        void shouldAccept_whenExactly1000(){
//        Arrange
            EspacioRequest request = validRequestBuilder()
                    .capacidad(1000)
                    .build();
//        Act + Assert
            assertThat(validator.validate(request)).isEmpty();
        }
    }

    // =====================================================================
    // estadoActual
    // =====================================================================

    @Nested
    @DisplayName("estadoActual")
    class EstadoActualValidation {
        @Test
        @DisplayName("Debe fallar cuando es nulo")
        void shouldFail_whenNull(){
//            Arrange
            EspacioRequest request = validRequestBuilder()
                    .estadoActual(null)
                    .build();
//            Act + Assert
            assertThat(violationMessages(request))
                    .containsExactly("El espacio actual es obligatorio");
        }

        @Test
        @DisplayName("Debe aceptar todos los valores del enum")
        void shouldAcceptAllEnumValues(){
//          Act + Assert
            for(EstadoEspacio estado : EstadoEspacio.values()){
                EspacioRequest request = validRequestBuilder()
                        .estadoActual(estado)
                        .build();
                assertThat(validator.validate(request))
                        .as("El estado %s debe ser valido",estado)
                        .isEmpty();
            }
        }
    }

    // =====================================================================
    // activo
    // =====================================================================
    @Nested
    @DisplayName("activo")
    class ActivoValidation{
        @Test
        @DisplayName("Debe fallar cuando es nulo")
        void shouldFail_whenNull(){
//            Arrange
            EspacioRequest request = validRequestBuilder()
                    .activo(null)
                    .build();
//            Act + Assert
            assertThat(violationMessages(request))
                    .containsExactly("El campo activo es obligatorio.");
        }

        @Test
        @DisplayName("Debe aceptar true")
        void shouldAcceptTrue(){
//            Arrange
            EspacioRequest request = validRequestBuilder()
                    .activo(true)
                    .build();
//            Act + Assert
            assertThat(validator.validate(request)).isEmpty();
        }

        @Test
        @DisplayName("Debe aceptar false")
        void shouldAcceptFalse(){
//            Arrange
            EspacioRequest request = validRequestBuilder()
                    .activo(false)
                    .build();
//            Act + Assert
            assertThat(validator.validate(request)).isEmpty();
        }
    }

    // =====================================================================
    // Múltiples violaciones simultáneas
    // =====================================================================

    @Nested
    @DisplayName("Debe reportar todos los campos inválidos a la vez")
    class MultipleViolations{
        @Test
        @DisplayName("Debe reportar todos los campos inválidos a la vez")
        void shouldReportAllInvalidFields() {
//            Arrange - todos los campos inválidos
            EspacioRequest request = EspacioRequest.builder()
                    .nombreEspacio(null)
                    .ubicacion(null)
                    .capacidad(null)
                    .estadoActual(null)
                    .activo(null)
                    .build();
//            Act
            Set<String> propiedades = violatedProperties(request);
//            Assert
            assertThat(propiedades)
                    .as("Bean Validation evaluá todas las restricciones, " +
                            "no se detiene en la primera")
                    .containsExactlyInAnyOrder(
                            "nombreEspacio",
                            "ubicacion",
                            "capacidad",
                            "estadoActual",
                            "activo"
                    );

        }
    }
}


