/**
 * Camada de domínio (entidades/documentos do MongoDB).
 *
 * <p>Classes previstas neste pacote:
 * <ul>
 *   <li>{@code User} — coleção {@code user} ({@code @Document(collection = "user")}),
 *       com referência lazy para seus posts ({@code @DBRef(lazy = true)}).</li>
 *   <li>{@code Post} — coleção {@code post} ({@code @Document}),
 *       com autor projetado via {@code AuthorDTO} e comentários aninhados ({@code List<CommentDTO>}).</li>
 * </ul>
 */
package com.nelioalves.workshopmongo.domain;
