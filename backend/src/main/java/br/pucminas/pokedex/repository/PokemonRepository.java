package br.pucminas.pokedex.repository;

import br.pucminas.pokedex.model.Pokemon;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

// O Spring Data cria as consultas a partir do nome dos métodos
public interface PokemonRepository extends MongoRepository<Pokemon, Integer> {

    List<Pokemon> findAllByOrderByIdAsc();

    List<Pokemon> findByNameContainingIgnoreCaseOrderByIdAsc(String name);

    List<Pokemon> findByTypesNameIgnoreCaseOrderByIdAsc(String type);

    List<Pokemon> findByNameContainingIgnoreCaseAndTypesNameIgnoreCaseOrderByIdAsc(String name, String type);

    // Pokémon com o maior número (usado pra gerar o próximo)
    Optional<Pokemon> findTopByOrderByIdDesc();
}
