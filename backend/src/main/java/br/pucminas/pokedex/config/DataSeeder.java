package br.pucminas.pokedex.config;

import br.pucminas.pokedex.model.Pokemon;
import br.pucminas.pokedex.model.PokemonType;
import br.pucminas.pokedex.model.Trainer;
import br.pucminas.pokedex.repository.PokemonRepository;
import br.pucminas.pokedex.repository.TrainerRepository;
import br.pucminas.pokedex.repository.TypeRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Component;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;

// Popula o MongoDB com os dados do Script_Pokedex.sql na primeira execução
@Component
public class DataSeeder implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final JsonMapper jsonMapper;
    private final PokemonRepository pokemonRepository;
    private final TypeRepository typeRepository;
    private final TrainerRepository trainerRepository;

    public DataSeeder(JsonMapper jsonMapper,
                      PokemonRepository pokemonRepository,
                      TypeRepository typeRepository,
                      TrainerRepository trainerRepository) {
        this.jsonMapper = jsonMapper;
        this.pokemonRepository = pokemonRepository;
        this.typeRepository = typeRepository;
        this.trainerRepository = trainerRepository;
    }

    @Override
    public void run(ApplicationArguments args) throws IOException {
        seed("types", typeRepository, new TypeReference<List<PokemonType>>() {});
        seed("pokemons", pokemonRepository, new TypeReference<List<Pokemon>>() {});
        seed("trainers", trainerRepository, new TypeReference<List<Trainer>>() {});
    }

    // Só insere se a coleção estiver vazia, pra não apagar o que foi cadastrado ou editado
    private <T> void seed(String collection,
                          MongoRepository<T, Integer> repository,
                          TypeReference<List<T>> listType) throws IOException {
        if (repository.count() > 0) {
            return;
        }

        try (InputStream input = new ClassPathResource("data/" + collection + ".json").getInputStream()) {
            List<T> documents = jsonMapper.readValue(input, listType);
            repository.saveAll(documents);
            log.info("Coleção '{}' populada com {} documentos", collection, documents.size());
        }
    }
}
