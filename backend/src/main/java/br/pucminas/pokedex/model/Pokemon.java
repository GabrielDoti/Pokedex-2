package br.pucminas.pokedex.model;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.List;

@Document(collection = "pokemons")
public class Pokemon {

    // Número na Pokédex (vira o _id no MongoDB)
    @Id
    @Positive(message = "O número deve ser maior que zero")
    private Integer id;

    @NotBlank(message = "O nome é obrigatório")
    @Size(max = 40, message = "O nome deve ter no máximo 40 caracteres")
    private String name;

    @NotNull(message = "Os atributos são obrigatórios")
    @Valid
    private Stats stats;

    @NotEmpty(message = "Informe pelo menos um tipo")
    @Size(max = 2, message = "Um Pokémon pode ter no máximo 2 tipos")
    private List<@NotNull PokemonType> types;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Stats getStats() {
        return stats;
    }

    public void setStats(Stats stats) {
        this.stats = stats;
    }

    public List<PokemonType> getTypes() {
        return types;
    }

    public void setTypes(List<PokemonType> types) {
        this.types = types;
    }
}
