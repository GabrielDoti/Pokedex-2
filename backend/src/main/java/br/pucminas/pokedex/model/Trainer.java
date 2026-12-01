package br.pucminas.pokedex.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.List;

@Document(collection = "trainers")
public record Trainer(
        @Id Integer id,
        String name,
        Integer badges,
        // Referências para os documentos da coleção "pokemons"
        List<Integer> pokemonIds
) {
}
