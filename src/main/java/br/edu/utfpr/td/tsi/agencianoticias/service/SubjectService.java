package br.edu.utfpr.td.tsi.agencianoticias.service;

import br.edu.utfpr.td.tsi.agencianoticias.model.Subject;
import br.edu.utfpr.td.tsi.agencianoticias.repository.SubjectRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class SubjectService {
    private final SubjectRepository subjectRepository;

    @Autowired
    public SubjectService(SubjectRepository subjectRepository) {
        this.subjectRepository = subjectRepository;
    }

    public List<Subject> findAll() {
        return subjectRepository.findAll();
    }

    public Optional<Subject> findById(String id) {
        return subjectRepository.findById(id);
    }

    public Subject save(Subject subject) {
        if (subject.getId() != null && subjectRepository.existsById(subject.getId())) {
            subject.setId(null);
        }
        return subjectRepository.save(subject);
    }
}