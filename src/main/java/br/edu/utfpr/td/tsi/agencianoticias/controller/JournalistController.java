package br.edu.utfpr.td.tsi.agencianoticias.controller;

import br.edu.utfpr.td.tsi.agencianoticias.model.Journalist;
import br.edu.utfpr.td.tsi.agencianoticias.service.JournalistService;

import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/journalists")
public class JournalistController {
    private final JournalistService journalistService;

    @Autowired
    public JournalistController(JournalistService journalistService) {
        this.journalistService = journalistService;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("journalists", journalistService.findAll());
        return "journalists/list";
    }

    @GetMapping("/new")
    public String newJournalist(Model model) {
        model.addAttribute("journalist", new Journalist());
        return "journalists/form";
    }

    @PostMapping
    public String save(@ModelAttribute Journalist journalist) {
        journalist.setId(UUID.randomUUID().toString());
        journalistService.save(journalist);
        return "redirect:/journalists";
    }

    @GetMapping("/edit/{id}")
    public String edit(@PathVariable String id, Model model) {
        journalistService.findById(id).ifPresent(journalist -> model.addAttribute("journalist", journalist));
        return "journalists/form";
    }
}