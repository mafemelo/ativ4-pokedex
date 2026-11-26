package br.com.pokedex.controller;

import br.com.pokedex.model.PokemonType;
import br.com.pokedex.service.TypeService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/types")
public class TypeController {

    private final TypeService typeService;

    public TypeController(TypeService typeService) {
        this.typeService = typeService;
    }

    @GetMapping
    public List<PokemonType> listar() {
        return typeService.listar();
    }
}
