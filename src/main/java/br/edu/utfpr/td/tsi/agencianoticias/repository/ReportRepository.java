package br.edu.utfpr.td.tsi.agencianoticias.repository;

import org.springframework.data.mongodb.repository.MongoRepository;

import br.edu.utfpr.td.tsi.agencianoticias.model.Journalist;
import br.edu.utfpr.td.tsi.agencianoticias.model.Report;
import br.edu.utfpr.td.tsi.agencianoticias.model.Subject;

import java.time.LocalDate;
import java.util.List;

public interface ReportRepository extends MongoRepository<Report, String> {
    List<Report> findByJournalistAndSubjectsAndCreationDate(Journalist journalist, Subject subject, LocalDate date);
    List<Report> findByJournalist(Journalist journalist);
    List<Report> findBySubjects(Subject subject);
    List<Report> findByStatus(Report.Status status);
    List<Report> findByContent(String content);
}