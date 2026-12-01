package br.pucminas.pokedex.controller;

import br.pucminas.pokedex.model.PokemonType;
import br.pucminas.pokedex.model.Trainer;
import br.pucminas.pokedex.service.CatalogService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
public class CatalogController {

    private final CatalogService catalogService;

    public CatalogController(CatalogService catalogService) {
        this.catalogService = catalogService;
    }

    @GetMapping("/types")
    public List<PokemonType> listTypes() {
        return catalogService.listTypes();
    }

    @GetMapping("/trainers")
    public List<Trainer> listTrainers() {
        return catalogService.listTrainers();
    }
}
