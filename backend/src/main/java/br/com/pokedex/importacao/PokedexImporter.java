package br.com.pokedex.importacao;

import br.com.pokedex.model.Pokemon;
import br.com.pokedex.model.PokemonType;
import br.com.pokedex.model.Stats;
import br.com.pokedex.model.Trainer;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class PokedexImporter {

    private final SqlInsertParser parser = new SqlInsertParser();

    public DadosImportados importar(String sql) {
        Map<String, List<Map<String, String>>> tabelas = parser.ler(sql);

        Map<Integer, PokemonType> tipos = new LinkedHashMap<>();
        for (Map<String, String> linha : linhas(tabelas, "types")) {
            int id = numero(linha, "ID_Type");
            tipos.put(id, new PokemonType(id, linha.get("Type")));
        }

        Map<Integer, Pokemon> pokemons = new LinkedHashMap<>();
        for (Map<String, String> linha : linhas(tabelas, "pokemon")) {
            Pokemon pokemon = new Pokemon();
            pokemon.setId(numero(linha, "ID_Pokemon"));
            pokemon.setName(linha.get("Pokemon"));
            pokemon.setStats(new Stats(
                    numero(linha, "HP"),
                    numero(linha, "Attack"),
                    numero(linha, "Defense"),
                    numero(linha, "Special_Attack"),
                    numero(linha, "Special_Defense"),
                    numero(linha, "Speed")));
            pokemons.put(pokemon.getId(), pokemon);
        }

        for (Map<String, String> linha : linhas(tabelas, "rel_pokemon_type")) {
            Pokemon pokemon = pokemons.get(numero(linha, "ID_Pokemon"));
            PokemonType tipo = tipos.get(numero(linha, "ID_Type"));
            if (pokemon != null && tipo != null) {
                pokemon.getTypes().add(new PokemonType(tipo.getId(), tipo.getName()));
            }
        }

        PokemonType semTipo = tipos.getOrDefault(0, new PokemonType(0, "Typeless"));
        for (Pokemon pokemon : pokemons.values()) {
            if (pokemon.getTypes().isEmpty()) {
                pokemon.getTypes().add(new PokemonType(semTipo.getId(), semTipo.getName()));
            }
        }

        Map<Integer, Trainer> treinadores = new LinkedHashMap<>();
        for (Map<String, String> linha : linhas(tabelas, "trainers")) {
            Trainer treinador = new Trainer();
            treinador.setId(numero(linha, "ID_Trainer"));
            treinador.setName(linha.get("Trainer"));
            treinador.setBadges(numero(linha, "Badges"));
            treinadores.put(treinador.getId(), treinador);
        }

        for (Map<String, String> linha : linhas(tabelas, "rel_trainer_pokemon")) {
            Trainer treinador = treinadores.get(numero(linha, "ID_Trainer"));
            if (treinador != null) {
                treinador.getPokemonIds().add(numero(linha, "ID_Pokemon"));
            }
        }

        return new DadosImportados(
                new ArrayList<>(tipos.values()),
                new ArrayList<>(pokemons.values()),
                new ArrayList<>(treinadores.values()));
    }

    private List<Map<String, String>> linhas(Map<String, List<Map<String, String>>> tabelas, String tabela) {
        List<Map<String, String>> linhas = tabelas.get(tabela);
        if (linhas == null) {
            throw new IllegalStateException("Tabela não encontrada no script: " + tabela);
        }
        return linhas;
    }

    private int numero(Map<String, String> linha, String coluna) {
        return Integer.parseInt(linha.get(coluna));
    }
}
