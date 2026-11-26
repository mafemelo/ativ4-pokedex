package br.com.pokedex.importacao;

import br.com.pokedex.model.Pokemon;
import br.com.pokedex.model.PokemonType;
import br.com.pokedex.model.Trainer;
import java.util.List;

public record DadosImportados(List<PokemonType> tipos, List<Pokemon> pokemons, List<Trainer> treinadores) {
}
