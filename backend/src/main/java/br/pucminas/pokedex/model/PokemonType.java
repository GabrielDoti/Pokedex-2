package br.pucminas.pokedex.model;

import org.springframework.data.mongodb.core.mapping.Document;

// Usado na coleção "types" e também dentro de cada Pokémon
@Document(collection = "types")
public record PokemonType(Integer id, String name) {
}
