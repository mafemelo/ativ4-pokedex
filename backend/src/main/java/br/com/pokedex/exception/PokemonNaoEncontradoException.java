package br.com.pokedex.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.NOT_FOUND)
public class PokemonNaoEncontradoException extends RuntimeException {

    public PokemonNaoEncontradoException(Integer id) {
        super("Pokémon não encontrado: " + id);
    }
}
