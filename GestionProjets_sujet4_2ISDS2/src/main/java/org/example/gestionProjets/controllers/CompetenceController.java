package org.example.gestionProjets.controllers;

import org.example.gestionProjets.entities.Competence;
import org.example.gestionProjets.repositories.CompetanceRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/competences")
public class CompetenceController {
    
    @Autowired
    private CompetanceRepository competenceRepository;
    
    @GetMapping("/all")
    public ResponseEntity<List<Competence>> getAllCompetences() {
        return ResponseEntity.ok(competenceRepository.findAll());
    }
}