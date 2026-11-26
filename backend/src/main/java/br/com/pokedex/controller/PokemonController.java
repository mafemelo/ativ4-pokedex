package br.com.pokedex.controller;

import br.com.pokedex.model.Pokemon;
import br.com.pokedex.service.PokemonService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/pokemons")
public class PokemonController {

    private final PokemonService pokemonService;

    public PokemonController(PokemonService pokemonService) {
        this.pokemonService = pokemonService;
    }

    @GetMapping
    public List<Pokemon> listar() {
        return pokemonService.listar();
    }

    @GetMapping("/{id}")
    public Pokemon buscar(@PathVariable Integer id) {
        return pokemonService.buscar(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Pokemon criar(@Valid @RequestBody Pokemon pokemon) {
        return pokemonService.criar(pokemon);
    }

    @PutMapping("/{id}")
    public Pokemon atualizar(@PathVariable Integer id, @Valid @RequestBody Pokemon pokemon) {
        return pokemonService.atualizar(id, pokemon);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable Integer id) {
        pokemonService.excluir(id);
    }
}
