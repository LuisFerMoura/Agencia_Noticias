package br.edu.utfpr.td.tsi.agencianoticias.controller;

import br.edu.utfpr.td.tsi.agencianoticias.model.Subject;
import br.edu.utfpr.td.tsi.agencianoticias.service.SubjectService;

import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/subjects")
public class SubjectController {
    private final SubjectService subjectService;

    @Autowired
    public SubjectController(SubjectService subjectService) {
        this.subjectService = subjectService;
    }

    @GetMapping("/new")
    public String newSubject(Model model) {
        model.addAttribute("subject", new Subject());
        return "subjects/form";
    }

    @PostMapping
    public String save(@ModelAttribute Subject subject) {
        subject.setId(UUID.randomUUID().toString()); 
        subjectService.save(subject);
        return "redirect:/reports/new";
    }
}