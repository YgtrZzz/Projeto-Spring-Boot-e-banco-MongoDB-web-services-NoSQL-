/**
 * Tratamento global de exceções HTTP na camada REST.
 *
 * <p>Classes previstas neste pacote:
 * <ul>
 *   <li>{@code StandardError} — corpo JSON padronizado de resposta de erro ({@code timestamp}, {@code status},
 *       {@code error}, {@code message}, {@code path}).</li>
 *   <li>{@code ResourceExceptionHandler} — anotada com {@code @ControllerAdvice}, intercepta
 *       {@code ObjectNotFoundException} e retorna HTTP 404 (Not Found) usando {@code jakarta.servlet.http.HttpServletRequest}.</li>
 * </ul>
 */
package com.nelioalves.workshopmongo.resources.exception;
