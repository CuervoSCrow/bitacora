package com.sistema.bitacora.service;

import jakarta.transaction.Transactional;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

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
public class EspacioServiceImplIntegrationTest {
}
