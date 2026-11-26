package br.com.pokedex.service;

import br.com.pokedex.exception.PokemonNaoEncontradoException;
import br.com.pokedex.model.Pokemon;
import br.com.pokedex.model.PokemonType;
import br.com.pokedex.model.Trainer;
import br.com.pokedex.repository.PokemonRepository;
import br.com.pokedex.repository.TrainerRepository;
import java.util.ArrayList;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

@Service
public class PokemonService {

    private final PokemonRepository pokemonRepository;
    private final TrainerRepository trainerRepository;

    public PokemonService(PokemonRepository pokemonRepository, TrainerRepository trainerRepository) {
        this.pokemonRepository = pokemonRepository;
        this.trainerRepository = trainerRepository;
    }

    public List<Pokemon> listar() {
        return pokemonRepository.findAll(Sort.by("id"));
    }

    public Pokemon buscar(Integer id) {
        return pokemonRepository.findById(id).orElseThrow(() -> new PokemonNaoEncontradoException(id));
    }

    public Pokemon criar(Pokemon pokemon) {
        int proximoId = pokemonRepository.findTopByOrderByIdDesc().map(ultimo -> ultimo.getId() + 1).orElse(1);
        pokemon.setId(proximoId);
        pokemon.setTypes(tiposOuTypeless(pokemon.getTypes()));
        return pokemonRepository.save(pokemon);
    }

    public Pokemon atualizar(Integer id, Pokemon dados) {
        buscar(id);
        dados.setId(id);
        dados.setTypes(tiposOuTypeless(dados.getTypes()));
        return pokemonRepository.save(dados);
    }

    public void excluir(Integer id) {
        buscar(id);
        pokemonRepository.deleteById(id);
        for (Trainer treinador : trainerRepository.findAll()) {
            if (treinador.getPokemonIds().removeIf(idDoPokemon -> idDoPokemon.equals(id))) {
                trainerRepository.save(treinador);
            }
        }
    }

    private List<PokemonType> tiposOuTypeless(List<PokemonType> tipos) {
        if (tipos == null || tipos.isEmpty()) {
            List<PokemonType> semTipo = new ArrayList<>();
            semTipo.add(new PokemonType(0, "Typeless"));
            return semTipo;
        }
        return tipos;
    }
}
