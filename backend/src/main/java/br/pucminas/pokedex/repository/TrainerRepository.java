package br.pucminas.pokedex.repository;

import br.pucminas.pokedex.model.Trainer;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface TrainerRepository extends MongoRepository<Trainer, Integer> {

    List<Trainer> findAllByOrderByIdAsc();

    // Treinadores que têm esse Pokémon no time
    List<Trainer> findByPokemonIdsContaining(Integer pokemonId);
}
