package br.edu.utfpr.td.tsi.agencianoticias.service;

import br.edu.utfpr.td.tsi.agencianoticias.dto.ReportFilterDTO;
import br.edu.utfpr.td.tsi.agencianoticias.model.Journalist;
import br.edu.utfpr.td.tsi.agencianoticias.model.Report;
import br.edu.utfpr.td.tsi.agencianoticias.model.Subject;
import br.edu.utfpr.td.tsi.agencianoticias.repository.ReportRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class ReportService {
    private final ReportRepository reportRepository;
    private final JournalistService journalistService;
    private final SubjectService subjectService;
    private final IndexadorReport indexadorReport;

    @Autowired
    public ReportService(ReportRepository reportRepository, JournalistService journalistService, SubjectService subjectService,  IndexadorReport indexadorReport) {
        this.reportRepository = reportRepository;
        this.journalistService = journalistService;
        this.subjectService = subjectService;
        this.indexadorReport = indexadorReport;
    }

    public List<Report> findAll() {
        System.out.println("Fetching all reports...");
        List<Report> reports = reportRepository.findAll();
        reports = reports.stream()
                .filter(report -> report.getId() != null && report.getJournalist() != null)
                .collect(Collectors.toList());
        System.out.println("Filtered reports: " + reports.size());
        return reports;
    }

    public Optional<Report> findById(String id) {
        System.out.println("Fetching report by ID: " + id);
        return reportRepository.findById(id);
    }

    public Report save(Report report) throws Exception {
        System.out.println("Saving report: " + report);
        if (report.getJournalist() == null || report.getJournalist().getId() == null) {
            throw new Exception("Jornalista é obrigatório.");
        }
        if (report.getStatus() == null) {
            throw new Exception("Situação é obrigatória.");
        }
        if (report.getTitle() == null || report.getTitle().trim().isEmpty()) {
            throw new Exception("Título é obrigatório.");
        }
        if (report.getContent() == null || report.getContent().trim().isEmpty()) {
            throw new Exception("Conteúdo é obrigatório.");
        }
        if (report.getCreationDate() == null) {
            throw new Exception("Data de criação é obrigatória.");
        }
        // Valida que a data não é futura
        if (report.getCreationDate().isAfter(LocalDate.now())) {
            throw new Exception("A data de criação não pode ser futura.");
        }

        // Resolve e valida o jornalista
        Journalist journalist = journalistService.findById(report.getJournalist().getId())
                .orElseThrow(() -> new Exception("Jornalista não encontrado no banco de dados."));
        report.setJournalist(journalist);

        // Resolve e valida os assuntos
        List<Subject> subjects = new ArrayList<>();
        if (report.getSubjects() != null) {
            for (Subject subject : report.getSubjects()) {
                if (subject != null && subject.getId() != null) {
                    Subject resolvedSubject = subjectService.findById(subject.getId())
                            .orElseThrow(() -> new Exception("Assunto não encontrado: " + subject.getId()));
                    if (resolvedSubject.getName() == null || resolvedSubject.getName().trim().isEmpty()) {
                        throw new Exception("Assunto inválido: nome não pode ser nulo ou vazio.");
                    }
                    subjects.add(resolvedSubject);
                }
            }
            if (subjects.size() > 3) {
                throw new Exception("Uma reportagem pode ter no máximo 3 assuntos. Por favor, selecione até 3 assuntos.");
            }
        }
        report.setSubjects(subjects);

        // Verifica limite de 2 reportagens por assunto por dia
        LocalDate date = report.getCreationDate();
        for (Subject subject : subjects) {
            long count = reportRepository.findByJournalistAndSubjectsAndCreationDate(journalist, subject, date).size();
            if (count >= 2) {
                throw new Exception("Limite de 2 reportagens por assunto atingido para o dia " + date + ".");
            }
        }

       
        if (report.getId() != null && !reportRepository.existsById(report.getId())) {
            report.setId(null);
        }

        Report savedReport = reportRepository.save(report);
        System.out.println("Saved report: " + savedReport);
        return savedReport;
    }

    public List<Report> findByFilter(ReportFilterDTO filter) {
        System.out.println("Filtering reports with: " + filter);
        List<Report> reports = new ArrayList<>();

        if (filter.getJournalistId() != null && !filter.getJournalistId().isEmpty()) {
            Journalist journalist = journalistService.findById(filter.getJournalistId()).orElse(null);
            if (journalist != null) {
                reports.addAll(reportRepository.findByJournalist(journalist));
            }
        }

        if (filter.getSubjectId() != null && !filter.getSubjectId().isEmpty()) {
            Subject subject = subjectService.findById(filter.getSubjectId()).orElse(null);
            if (subject != null) {
                if (reports.isEmpty()) {
                    reports.addAll(reportRepository.findBySubjects(subject));
                } else {
                    reports.retainAll(reportRepository.findBySubjects(subject));
                }
            }
        }

        if (filter.getStatus() != null) {
            if (reports.isEmpty()) {
                reports.addAll(reportRepository.findByStatus(filter.getStatus()));
            } else {
                reports.retainAll(reportRepository.findByStatus(filter.getStatus()));
            }
        }

        reports = reports.stream()
                .filter(report -> report.getId() != null && report.getJournalist() != null)
                .collect(Collectors.toList());
        return reports.isEmpty() ? findAll() : reports;
    }
    
    public List<Report> listarTodosBuscaIndexada(String termo) {
    	 System.out.println("fala tu");
    	List<Report> reports = new ArrayList<Report>();

    	List<String> ids = indexadorReport.procurar("conteudo", termo);
    	for (String idReport : ids) {
    		reports.add(reportRepository.findById(idReport).orElse(null));
    	}
    	return reports;
    }

}