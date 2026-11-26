package br.com.pokedex.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.pokedex.exception.PokemonNaoEncontradoException;
import br.com.pokedex.model.Pokemon;
import br.com.pokedex.model.PokemonType;
import br.com.pokedex.model.Stats;
import br.com.pokedex.service.PokemonService;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(PokemonController.class)
class PokemonControllerTest {

    private static final String JSON_VALIDO = """
            {
              "name": "Novo",
              "stats": {"hp": 50, "attack": 50, "defense": 50, "specialAttack": 50, "specialDefense": 50, "speed": 50},
              "types": [{"id": 1, "name": "Normal"}]
            }
            """;

    private static final String JSON_SEM_NOME = """
            {
              "name": "",
              "stats": {"hp": 50, "attack": 50, "defense": 50, "specialAttack": 50, "specialDefense": 50, "speed": 50},
              "types": []
            }
            """;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PokemonService pokemonService;

    @Test
    void listaOsPokemon() throws Exception {
        when(pokemonService.listar()).thenReturn(List.of(pokemon(25, "Pikachu")));

        mockMvc.perform(get("/api/pokemons"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(25))
                .andExpect(jsonPath("$[0].name").value("Pikachu"))
                .andExpect(jsonPath("$[0].stats.specialAttack").value(50))
                .andExpect(jsonPath("$[0].types[0].name").value("Normal"));
    }

    @Test
    void buscaInexistenteRetorna404() throws Exception {
        when(pokemonService.buscar(999)).thenThrow(new PokemonNaoEncontradoException(999));

        mockMvc.perform(get("/api/pokemons/999")).andExpect(status().isNotFound());
    }

    @Test
    void cadastraComDadosValidos() throws Exception {
        when(pokemonService.criar(any(Pokemon.class))).thenReturn(pokemon(152, "Novo"));

        mockMvc.perform(post("/api/pokemons").contentType(MediaType.APPLICATION_JSON).content(JSON_VALIDO))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(152));
    }

    @Test
    void cadastroSemNomeRetorna400() throws Exception {
        mockMvc.perform(post("/api/pokemons").contentType(MediaType.APPLICATION_JSON).content(JSON_SEM_NOME))
                .andExpect(status().isBadRequest());
    }

    @Test
    void excluiPokemon() throws Exception {
        mockMvc.perform(delete("/api/pokemons/25")).andExpect(status().isNoContent());
    }

    private Pokemon pokemon(Integer id, String nome) {
        Pokemon pokemon = new Pokemon();
        pokemon.setId(id);
        pokemon.setName(nome);
        pokemon.setStats(new Stats(50, 50, 50, 50, 50, 50));
        List<PokemonType> tipos = new ArrayList<>();
        tipos.add(new PokemonType(1, "Normal"));
        pokemon.setTypes(tipos);
        return pokemon;
    }
}
