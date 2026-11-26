package br.com.pokedex.importacao;

import static org.junit.jupiter.api.Assertions.assertEquals;

import br.com.pokedex.model.Pokemon;
import br.com.pokedex.model.Trainer;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.ClassPathResource;

class PokedexImporterTest {

    private static DadosImportados dados;

    @BeforeAll
    static void lerScript() throws IOException {
        try (InputStream entrada = new ClassPathResource("Script_Pokedex.sql").getInputStream()) {
            String sql = new String(entrada.readAllBytes(), StandardCharsets.UTF_8);
            dados = new PokedexImporter().importar(sql);
        }
    }

    @Test
    void importaTodosOsRegistrosDoScript() {
        assertEquals(151, dados.pokemons().size());
        assertEquals(18, dados.tipos().size());
        assertEquals(12, dados.treinadores().size());
    }

    @Test
    void pikachuTemAtributosETipo() {
        Pokemon pikachu = pokemon(25);

        assertEquals("Pikachu", pikachu.getName());
        assertEquals(35, pikachu.getStats().getHp());
        assertEquals(90, pikachu.getStats().getSpeed());
        assertEquals(1, pikachu.getTypes().size());
        assertEquals("Electric", pikachu.getTypes().get(0).getName());
    }

    @Test
    void pokemonComDoisTiposMantemAOrdemDoScript() {
        Pokemon bulbasaur = pokemon(1);

        assertEquals("Grass", bulbasaur.getTypes().get(0).getName());
        assertEquals("Poison", bulbasaur.getTypes().get(1).getName());
    }

    @Test
    void pokemonSemTipoNoScriptViraTypeless() {
        Pokemon mew = pokemon(151);

        assertEquals("Mew", mew.getName());
        assertEquals(1, mew.getTypes().size());
        assertEquals("Typeless", mew.getTypes().get(0).getName());
    }

    @Test
    void nomeComAspasSimplesEImportadoCorretamente() {
        assertEquals("Farfetch'd", pokemon(83).getName());
    }

    @Test
    void treinadorMantemAOrdemEAsRepeticoesDosPokemon() {
        Trainer koga = treinador(6);

        assertEquals("Koga", koga.getName());
        assertEquals(5, koga.getBadges());
        assertEquals(List.of(48, 48, 48, 49), koga.getPokemonIds());
    }

    private Pokemon pokemon(int id) {
        return dados.pokemons().stream().filter(p -> p.getId() == id).findFirst().orElseThrow();
    }

    private Trainer treinador(int id) {
        return dados.treinadores().stream().filter(t -> t.getId() == id).findFirst().orElseThrow();
    }
}
