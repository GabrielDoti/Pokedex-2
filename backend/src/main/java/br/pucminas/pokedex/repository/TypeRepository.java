package br.pucminas.pokedex.repository;

import br.pucminas.pokedex.model.PokemonType;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface TypeRepository extends MongoRepository<PokemonType, Integer> {

    List<PokemonType> findAllByOrderByIdAsc();
}
