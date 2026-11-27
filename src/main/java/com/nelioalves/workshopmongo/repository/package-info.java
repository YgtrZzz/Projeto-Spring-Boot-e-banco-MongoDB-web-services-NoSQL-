/**
 * Camada de acesso a dados (Spring Data MongoDB).
 *
 * <p>Interfaces previstas neste pacote (estendendo {@code MongoRepository<T, String>}):
 * <ul>
 *   <li>{@code UserRepository} — operações CRUD na coleção {@code user}.</li>
 *   <li>{@code PostRepository} — operações CRUD e consultas personalizadas ({@code findByTitleContainingIgnoreCase},
 *       {@code searchTitle} com {@code @Query} e {@code $regex}, e {@code fullSearch} com múltiplos critérios).</li>
 * </ul>
 */
package com.nelioalves.workshopmongo.repository;
