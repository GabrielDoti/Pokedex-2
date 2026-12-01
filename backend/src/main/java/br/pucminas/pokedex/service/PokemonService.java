package br.pucminas.pokedex.service;

import br.pucminas.pokedex.model.Pokemon;
import br.pucminas.pokedex.model.PokemonType;
import br.pucminas.pokedex.model.Trainer;
import br.pucminas.pokedex.repository.PokemonRepository;
import br.pucminas.pokedex.repository.TrainerRepository;
import br.pucminas.pokedex.repository.TypeRepository;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class PokemonService {

    private final PokemonRepository pokemonRepository;
    private final TypeRepository typeRepository;
    private final TrainerRepository trainerRepository;

    public PokemonService(PokemonRepository pokemonRepository,
                          TypeRepository typeRepository,
                          TrainerRepository trainerRepository) {
        this.pokemonRepository = pokemonRepository;
        this.typeRepository = typeRepository;
        this.trainerRepository = trainerRepository;
    }

    // Lista todos, com filtro opcional por nome e/ou tipo
    public List<Pokemon> list(String name, String type) {
        boolean hasName = name != null && !name.isBlank();
        boolean hasType = type != null && !type.isBlank();

        if (hasName && hasType) {
            return pokemonRepository
                    .findByNameContainingIgnoreCaseAndTypesNameIgnoreCaseOrderByIdAsc(name.trim(), type.trim());
        }
        if (hasName) {
            return pokemonRepository.findByNameContainingIgnoreCaseOrderByIdAsc(name.trim());
        }
        if (hasType) {
            return pokemonRepository.findByTypesNameIgnoreCaseOrderByIdAsc(type.trim());
        }
        return pokemonRepository.findAllByOrderByIdAsc();
    }

    public Pokemon findById(Integer id) {
        return pokemonRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Pokémon " + id + " não encontrado"));
    }

    public Pokemon create(Pokemon pokemon) {
        // Sem número informado, usa o próximo disponível
        if (pokemon.getId() == null) {
            int lastId = pokemonRepository.findTopByOrderByIdDesc().map(Pokemon::getId).orElse(0);
            pokemon.setId(lastId + 1);
        }

        prepare(pokemon);

        try {
            // insert (e não save) pra nunca sobrescrever um Pokémon que já existe
            return pokemonRepository.insert(pokemon);
        } catch (DuplicateKeyException e) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Já existe um Pokémon com o número " + pokemon.getId());
        }
    }

    public Pokemon update(Integer id, Pokemon pokemon) {
        findById(id); // retorna 404 se não existir

        pokemon.setId(id); // vale o número da URL
        prepare(pokemon);

        return pokemonRepository.save(pokemon);
    }

    public void delete(Integer id) {
        Pokemon pokemon = findById(id);
        pokemonRepository.delete(pokemon);

        // Tira o Pokémon removido do time dos treinadores
        for (Trainer trainer : trainerRepository.findByPokemonIdsContaining(id)) {
            List<Integer> team = trainer.pokemonIds().stream()
                    .filter(pokemonId -> !pokemonId.equals(id))
                    .toList();

            trainerRepository.save(new Trainer(trainer.id(), trainer.name(), trainer.badges(), team));
        }
    }

    // Limpa o nome e troca os tipos recebidos pelos tipos cadastrados no banco
    private void prepare(Pokemon pokemon) {
        pokemon.setName(pokemon.getName().trim());

        List<PokemonType> registered = typeRepository.findAll();

        List<PokemonType> types = pokemon.getTypes().stream()
                .map(received -> registered.stream()
                        .filter(type -> type.name().equalsIgnoreCase(received.name()))
                        .findFirst()
                        .orElseThrow(() -> new ResponseStatusException(
                                HttpStatus.BAD_REQUEST, "Tipo inválido: " + received.name())))
                .distinct()
                .toList();

        pokemon.setTypes(types);
    }
}
