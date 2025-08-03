package br.edu.utfpr.td.tsi.agencianoticias.service;

import br.edu.utfpr.td.tsi.agencianoticias.model.Journalist;
import br.edu.utfpr.td.tsi.agencianoticias.repository.JournalistRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class JournalistService {
    private final JournalistRepository journalistRepository;

    @Autowired
    public JournalistService(JournalistRepository journalistRepository) {
        this.journalistRepository = journalistRepository;
    }

    public List<Journalist> findAll() {
        return journalistRepository.findAll();
    }

    public Optional<Journalist> findById(String id) {
        return journalistRepository.findById(id);
    }

    public Journalist save(Journalist journalist) {
        if (journalist.getId() != null && !journalistRepository.existsById(journalist.getId())) {
            journalist.setId(null); 
        }
        return journalistRepository.save(journalist);
    }
}