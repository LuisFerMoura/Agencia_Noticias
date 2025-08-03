package br.edu.utfpr.td.tsi.agencianoticias.controller;

import br.edu.utfpr.td.tsi.agencianoticias.dto.ReportFilterDTO;
import br.edu.utfpr.td.tsi.agencianoticias.model.Journalist;
import br.edu.utfpr.td.tsi.agencianoticias.model.Report;
import br.edu.utfpr.td.tsi.agencianoticias.model.Subject;
import br.edu.utfpr.td.tsi.agencianoticias.service.JournalistService;
import br.edu.utfpr.td.tsi.agencianoticias.service.ReportService;
import br.edu.utfpr.td.tsi.agencianoticias.service.SubjectService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/reports")
public class ReportController {
    private final ReportService reportService;
    private final JournalistService journalistService;
    private final SubjectService subjectService;

    @Autowired
    public ReportController(ReportService reportService, JournalistService journalistService, SubjectService subjectService) {
        this.reportService = reportService;
        this.journalistService = journalistService;
        this.subjectService = subjectService;
    }

    @GetMapping("/")
    public String home() {
        System.out.println("Accessing home page");
        return "index";
    }

    @GetMapping
    public String list(Model model) {
        System.out.println("Loading reports list...");
        try {
            List<Report> reports = reportService.findAll();
            reports = reports.stream()
                    .filter(report -> report.getId() != null && report.getJournalist() != null)
                    .collect(Collectors.toList());
            System.out.println("Reports found: " + reports.size());
            reports.forEach(report -> System.out.println("Report: " + report.getId() + ", Journalist: " +
                    (report.getJournalist() != null ? report.getJournalist().getName() : "null") + ", Subjects: " +
                    (report.getSubjects() != null ? report.getSubjects().size() : "null")));
            model.addAttribute("reports", reports);
            model.addAttribute("filter", new ReportFilterDTO());
            List<Journalist> journalists = journalistService.findAll();
            List<Subject> subjects = subjectService.findAll();
            System.out.println("Journalists: " + (journalists != null ? journalists.size() : "null"));
            System.out.println("Subjects: " + (subjects != null ? subjects.size() : "null"));
            model.addAttribute("journalists", journalists != null ? journalists : new ArrayList<>());
            model.addAttribute("subjects", subjects != null ? subjects : new ArrayList<>());
            model.addAttribute("statuses", Report.Status.values());
            return "reports/list";
        } catch (Exception e) {
            System.out.println("Error loading reports list: " + e.getMessage());
            e.printStackTrace();
            model.addAttribute("error", "Erro ao carregar a lista de reportagens: " + e.getMessage());
            return "error";
        }
    }

    @GetMapping("/new")
    public String newReport(Model model) {
        System.out.println("Loading new report form...");
        try {
            Report report = new Report();
            model.addAttribute("report", report);
            List<Journalist> journalists = journalistService.findAll();
            List<Subject> subjects = subjectService.findAll();
            System.out.println("Journalists: " + (journalists != null ? journalists.size() : "null"));
            System.out.println("Subjects: " + (subjects != null ? subjects.size() : "null"));
            model.addAttribute("journalists", journalists != null ? journalists : new ArrayList<>());
            model.addAttribute("subjects", subjects != null ? subjects : new ArrayList<>());
            model.addAttribute("statuses", Report.Status.values());
            return "reports/form";
        } catch (Exception e) {
            System.out.println("Error loading new report form: " + e.getMessage());
            e.printStackTrace();
            model.addAttribute("error", "Erro ao carregar o formulário: " + e.getMessage());
            return "error";
        }
    }
    
    @GetMapping("/details/{id}")
    public String details(@PathVariable String id, Model model) {
        Report report = reportService.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Reportagem não encontrada."));
        model.addAttribute("report", report);
        return "reports/details";
    }

    @PostMapping
    public String save(@ModelAttribute Report report, BindingResult result,
                       @RequestParam(value = "subjectIds", required = false) String[] subjectIds, Model model) {
        System.out.println("Saving report: " + report + ", Subject IDs: " + (subjectIds != null ? Arrays.toString(subjectIds) : "null"));
        if (result.hasErrors()) {
            System.out.println("Validation errors: " + result.getAllErrors());
            model.addAttribute("journalists", journalistService.findAll());
            model.addAttribute("subjects", subjectService.findAll());
            model.addAttribute("statuses", Report.Status.values());
            return "reports/form";
        }

        try {
            if (report.getJournalist() == null || report.getJournalist().getId() == null) {
                result.rejectValue("journalist.id", "error.report", "Selecione um jornalista válido.");
                model.addAttribute("journalists", journalistService.findAll());
                model.addAttribute("subjects", subjectService.findAll());
                model.addAttribute("statuses", Report.Status.values());
                return "reports/form";
            }

            Journalist journalist = journalistService.findById(report.getJournalist().getId())
                    .orElseThrow(() -> new Exception("Jornalista não encontrado."));
            report.setJournalist(journalist);

            // Configura os assuntos
            List<Subject> subjects = new ArrayList<>();
            if (subjectIds != null) {
                for (String subjectId : subjectIds) {
                    if (subjectId != null && !subjectId.isEmpty()) {
                        subjectService.findById(subjectId).ifPresent(subjects::add);
                    }
                }
            }
            report.setSubjects(subjects);

            if (report.getId() == null || !reportService.findById(report.getId()).isPresent()) {
                report.setId(UUID.randomUUID().toString());
            }

            reportService.save(report);
            System.out.println("Report saved successfully");
            return "redirect:/reports";
        } catch (Exception e) {
            System.out.println("Error saving report: " + e.getMessage());
            e.printStackTrace();
            model.addAttribute("error", e.getMessage());
            model.addAttribute("journalists", journalistService.findAll());
            model.addAttribute("subjects", subjectService.findAll());
            model.addAttribute("statuses", Report.Status.values());
            return "reports/form";
        }
    }

    @GetMapping("/edit/{id}")
    public String edit(@PathVariable String id, Model model) {
        System.out.println("Editing report with ID: " + id);
        try {
            Report report = reportService.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Reportagem não encontrada."));
            model.addAttribute("report", report); // <-- ESSENCIAL
            model.addAttribute("journalists", journalistService.findAll());
            model.addAttribute("subjects", subjectService.findAll());
            model.addAttribute("statuses", Report.Status.values());
            return "reports/form";
        } catch (Exception e) {
            System.out.println("Error editing report: " + e.getMessage());
            e.printStackTrace();
            model.addAttribute("error", "Erro ao carregar o formulário de edição: " + e.getMessage());
            return "error";
        }
    }


    @PostMapping("/filter")
    public String filter(@ModelAttribute ReportFilterDTO filter, Model model) {
        System.out.println("Filtering reports with: " + filter);
        try {
            model.addAttribute("reports", reportService.findByFilter(filter));
            model.addAttribute("filter", filter);
            model.addAttribute("journalists", journalistService.findAll());
            model.addAttribute("subjects", subjectService.findAll());
            model.addAttribute("statuses", Report.Status.values());
            return "reports/list";
        } catch (Exception e) {
            System.out.println("Error filtering reports: " + e.getMessage());
            e.printStackTrace();
            model.addAttribute("error", "Erro ao filtrar reportagens: " + e.getMessage());
            return "error";
        }
    }
    
    @GetMapping("buscaIndexada")
    public String buscaIndexada(@RequestParam(name = "termo") String termo, Model model) {
        System.out.println(termo);
        List<Report> reports = reportService.listarTodosBuscaIndexada(termo);
        model.addAttribute("reports", reports);
        
        model.addAttribute("filter", new ReportFilterDTO());
        model.addAttribute("journalists", journalistService.findAll());
        model.addAttribute("subjects", subjectService.findAll());
        model.addAttribute("statuses", Report.Status.values());

        return "reports/list"; 
    }

}