package org.example.gestionProjets.services;

import org.example.gestionProjets.entities.Membre;
import org.example.gestionProjets.entities.Tache;
import org.example.gestionProjets.repositories.MembreRepository;
import org.example.gestionProjets.repositories.TacheRepository;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class MembreService {

    private final MembreRepository membreRepo;
    private final TacheRepository tacheRepo;

    public MembreService(MembreRepository membreRepo, TacheRepository tacheRepo) {
        this.membreRepo = membreRepo;
        this.tacheRepo = tacheRepo;
    }

    public List<Membre> getMembresDisponiblesPourTache(Long tacheId) {
        Tache tache = tacheRepo.findById(tacheId)
            .orElseThrow(() -> new IllegalArgumentException("Tâche introuvable"));

        List<Membre> tousLesMembres = membreRepo.findAll();

        return tousLesMembres.stream()
            .filter(membre -> membre.getCompetences()
                .containsAll(tache.getCompetencesRequises()))
            .sorted((m1, m2) -> Double.compare(m1.getChargeActuelle(), m2.getChargeActuelle()))
            .collect(Collectors.toList());
    }
}