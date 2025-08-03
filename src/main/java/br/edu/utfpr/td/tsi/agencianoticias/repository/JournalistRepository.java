package br.edu.utfpr.td.tsi.agencianoticias.repository;

import br.edu.utfpr.td.tsi.agencianoticias.model.Journalist;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface JournalistRepository extends MongoRepository<Journalist, String> {
}