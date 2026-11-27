/**
 * Camada de DTOs (Data Transfer Objects).
 *
 * <p>Classes previstas neste pacote:
 * <ul>
 *   <li>{@code UserDTO} — projeção simplificada de {@code User} para entrada/saída na API REST.</li>
 *   <li>{@code AuthorDTO} — projeção enxuta ({@code id}, {@code name}) do autor aninhada dentro de {@code Post} e {@code CommentDTO}.</li>
 *   <li>{@code CommentDTO} — objeto aninhado representando um comentário dentro da lista de comentários de um {@code Post}.</li>
 * </ul>
 */
package com.nelioalves.workshopmongo.dto;
