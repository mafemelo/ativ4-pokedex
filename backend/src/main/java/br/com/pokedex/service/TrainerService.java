package br.com.pokedex.service;

import br.com.pokedex.model.Trainer;
import br.com.pokedex.repository.TrainerRepository;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

@Service
public class TrainerService {

    private final TrainerRepository trainerRepository;

    public TrainerService(TrainerRepository trainerRepository) {
        this.trainerRepository = trainerRepository;
    }

    public List<Trainer> listar() {
        return trainerRepository.findAll(Sort.by("id"));
    }
}
