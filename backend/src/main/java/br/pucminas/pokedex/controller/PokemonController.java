package br.pucminas.pokedex.controller;

import br.pucminas.pokedex.model.Pokemon;
import br.pucminas.pokedex.service.PokemonService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/pokemons")
public class PokemonController {

    private final PokemonService pokemonService;

    public PokemonController(PokemonService pokemonService) {
        this.pokemonService = pokemonService;
    }

    // GET /api/pokemons  (aceita ?name=char e ?type=fire)
    @GetMapping
    public List<Pokemon> list(@RequestParam(name = "name", required = false) String name,
                              @RequestParam(name = "type", required = false) String type) {
        return pokemonService.list(name, type);
    }

    @GetMapping("/{id}")
    public Pokemon findById(@PathVariable("id") Integer id) {
        return pokemonService.findById(id);
    }

    @PostMapping
    public ResponseEntity<Pokemon> create(@Valid @RequestBody Pokemon pokemon) {
        Pokemon created = pokemonService.create(pokemon);

        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.getId())
                .toUri();

        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    public Pokemon update(@PathVariable("id") Integer id, @Valid @RequestBody Pokemon pokemon) {
        return pokemonService.update(id, pokemon);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable("id") Integer id) {
        pokemonService.delete(id);
    }
}
