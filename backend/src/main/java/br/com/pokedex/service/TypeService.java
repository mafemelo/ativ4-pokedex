package br.com.pokedex.service;

import br.com.pokedex.model.PokemonType;
import br.com.pokedex.repository.TypeRepository;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

@Service
public class TypeService {

    private final TypeRepository typeRepository;

    public TypeService(TypeRepository typeRepository) {
        this.typeRepository = typeRepository;
    }

    public List<PokemonType> listar() {
        return typeRepository.findAll(Sort.by("id"));
    }
}
