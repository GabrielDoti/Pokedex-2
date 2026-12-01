package br.pucminas.pokedex.service;

import br.pucminas.pokedex.model.PokemonType;
import br.pucminas.pokedex.model.Trainer;
import br.pucminas.pokedex.repository.TrainerRepository;
import br.pucminas.pokedex.repository.TypeRepository;
import org.springframework.stereotype.Service;

import java.util.List;

// Consultas de apoio: tipos e treinadores
@Service
public class CatalogService {

    private final TypeRepository typeRepository;
    private final TrainerRepository trainerRepository;

    public CatalogService(TypeRepository typeRepository, TrainerRepository trainerRepository) {
        this.typeRepository = typeRepository;
        this.trainerRepository = trainerRepository;
    }

    public List<PokemonType> listTypes() {
        return typeRepository.findAllByOrderByIdAsc();
    }

    public List<Trainer> listTrainers() {
        return trainerRepository.findAllByOrderByIdAsc();
    }
}
