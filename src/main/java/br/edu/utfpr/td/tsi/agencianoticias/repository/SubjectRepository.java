package br.edu.utfpr.td.tsi.agencianoticias.repository;

import br.edu.utfpr.td.tsi.agencianoticias.model.Subject;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface SubjectRepository extends MongoRepository<Subject, String> {
}