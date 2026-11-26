package br.com.pokedex.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import br.com.pokedex.exception.PokemonNaoEncontradoException;
import br.com.pokedex.model.Pokemon;
import br.com.pokedex.model.PokemonType;
import br.com.pokedex.model.Stats;
import br.com.pokedex.model.Trainer;
import br.com.pokedex.repository.PokemonRepository;
import br.com.pokedex.repository.TrainerRepository;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class PokemonServiceTest {

    @Mock
    private PokemonRepository pokemonRepository;

    @Mock
    private TrainerRepository trainerRepository;

    @InjectMocks
    private PokemonService service;

    @Test
    void criarUsaOProximoIdDisponivel() {
        when(pokemonRepository.findTopByOrderByIdDesc()).thenReturn(Optional.of(pokemon(151, "Mew")));
        when(pokemonRepository.save(any(Pokemon.class))).thenAnswer(chamada -> chamada.getArgument(0));

        Pokemon criado = service.criar(pokemon(null, "Novo"));

        assertEquals(152, criado.getId());
    }

    @Test
    void criarComBancoVazioComecaNoIdUm() {
        when(pokemonRepository.findTopByOrderByIdDesc()).thenReturn(Optional.empty());
        when(pokemonRepository.save(any(Pokemon.class))).thenAnswer(chamada -> chamada.getArgument(0));

        assertEquals(1, service.criar(pokemon(null, "Primeiro")).getId());
    }

    @Test
    void criarSemTiposAplicaTypeless() {
        when(pokemonRepository.findTopByOrderByIdDesc()).thenReturn(Optional.empty());
        when(pokemonRepository.save(any(Pokemon.class))).thenAnswer(chamada -> chamada.getArgument(0));

        Pokemon criado = service.criar(pokemon(null, "Sem tipo"));

        assertEquals(1, criado.getTypes().size());
        assertEquals("Typeless", criado.getTypes().get(0).getName());
    }

    @Test
    void atualizarMantemOIdDaUrl() {
        when(pokemonRepository.findById(25)).thenReturn(Optional.of(pokemon(25, "Pikachu")));
        when(pokemonRepository.save(any(Pokemon.class))).thenAnswer(chamada -> chamada.getArgument(0));

        Pokemon atualizado = service.atualizar(25, pokemon(999, "Pikachu editado"));

        assertEquals(25, atualizado.getId());
        assertEquals("Pikachu editado", atualizado.getName());
    }

    @Test
    void buscarInexistenteLancaExcecao() {
        when(pokemonRepository.findById(999)).thenReturn(Optional.empty());

        assertThrows(PokemonNaoEncontradoException.class, () -> service.buscar(999));
    }

    @Test
    void excluirRemoveOPokemonDasEquipesDosTreinadores() {
        Trainer ash = new Trainer();
        ash.setId(1);
        ash.setPokemonIds(new ArrayList<>(List.of(25, 3, 25)));

        when(pokemonRepository.findById(25)).thenReturn(Optional.of(pokemon(25, "Pikachu")));
        when(trainerRepository.findAll()).thenReturn(List.of(ash));

        service.excluir(25);

        verify(pokemonRepository).deleteById(25);
        verify(trainerRepository).save(ash);
        assertEquals(List.of(3), ash.getPokemonIds());
    }

    private Pokemon pokemon(Integer id, String nome) {
        Pokemon pokemon = new Pokemon();
        pokemon.setId(id);
        pokemon.setName(nome);
        pokemon.setStats(new Stats(50, 50, 50, 50, 50, 50));
        pokemon.setTypes(new ArrayList<PokemonType>());
        return pokemon;
    }
}
