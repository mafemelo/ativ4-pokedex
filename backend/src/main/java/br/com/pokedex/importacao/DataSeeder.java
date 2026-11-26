package br.com.pokedex.importacao;

import br.com.pokedex.repository.PokemonRepository;
import br.com.pokedex.repository.TrainerRepository;
import br.com.pokedex.repository.TypeRepository;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

@Component
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final PokemonRepository pokemonRepository;
    private final TrainerRepository trainerRepository;
    private final TypeRepository typeRepository;

    public DataSeeder(PokemonRepository pokemonRepository, TrainerRepository trainerRepository,
                      TypeRepository typeRepository) {
        this.pokemonRepository = pokemonRepository;
        this.trainerRepository = trainerRepository;
        this.typeRepository = typeRepository;
    }

    @Override
    public void run(String... args) throws IOException {
        long total = pokemonRepository.count();
        if (total > 0) {
            log.info("Banco já populado com {} Pokémon. Importação ignorada.", total);
            return;
        }

        String sql;
        try (InputStream entrada = new ClassPathResource("Script_Pokedex.sql").getInputStream()) {
            sql = new String(entrada.readAllBytes(), StandardCharsets.UTF_8);
        }

        DadosImportados dados = new PokedexImporter().importar(sql);
        typeRepository.saveAll(dados.tipos());
        pokemonRepository.saveAll(dados.pokemons());
        trainerRepository.saveAll(dados.treinadores());

        log.info("Importação concluída: {} Pokémon, {} tipos e {} treinadores.",
                dados.pokemons().size(), dados.tipos().size(), dados.treinadores().size());
    }
}
