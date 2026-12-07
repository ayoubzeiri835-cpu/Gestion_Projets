package org.example.gestionProjets.services;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import org.example.gestionProjets.entities.Alerte;
import org.example.gestionProjets.entities.Projet;
import org.example.gestionProjets.entities.Tache;
import org.example.gestionProjets.entities.EtatTache;
import org.example.gestionProjets.repositories.ProjetRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;

@Service
public class AlerteService {
    
    @Autowired
    private ProjetRepository projetRepository;
    
    @Autowired
    private EntityManager entityManager;
    
    // Générer les alertes uniquement pour les projets du chef
    public List<Alerte> genererAlertesRetards(Long chefDeProjetId) {
        List<Alerte> alertes = new ArrayList<>();
        List<Projet> projets;
        
        if (chefDeProjetId == null) {
            projets = projetRepository.findAll();
        } else {
            TypedQuery<Projet> query = entityManager.createQuery(
                "SELECT p FROM Projet p WHERE p.chefDeProjet.id = :chefId",
                Projet.class
            );
            query.setParameter("chefId", chefDeProjetId);
            projets = query.getResultList();
        }
        
        for (Projet projet : projets) {
            Set<Tache> taches = projet.getTaches();
            if (taches.isEmpty()) continue;
            
            int totalTaches = taches.size();
            long tachesTerminees = taches.stream()
                .filter(t -> EtatTache.TERMINEE.equals(t.getEtat()))
                .count();
            
            double pourcentageAvancement = (tachesTerminees * 100.0) / totalTaches;
            
            long joursTotal = ChronoUnit.DAYS.between(projet.getDateDebut(), projet.getDeadline());
            long joursEcoules = ChronoUnit.DAYS.between(projet.getDateDebut(), LocalDate.now());
            long joursRestants = ChronoUnit.DAYS.between(LocalDate.now(), projet.getDeadline());
            
            if (joursTotal <= 0) continue;
            
            double pourcentageTempsEcoule = (joursEcoules * 100.0) / joursTotal;
            
            if (pourcentageTempsEcoule > pourcentageAvancement + 20 && joursRestants > 0) {
                String message = String.format(
                    "Risque de retard pour le projet '%s' : %.0f%% du temps écoulé mais seulement %.0f%% des tâches terminées",
                    projet.getTitre(),
                    pourcentageTempsEcoule,
                    pourcentageAvancement
                );
                alertes.add(new Alerte(
                    "RETARD",
                    message,
                    "WARNING",
                    projet.getId(),
                    projet.getTitre()
                ));
            }
            
            if (joursRestants < 0) {
                String message = String.format(
                    "Projet '%s' en RETARD : deadline dépassée de %d jour(s)",
                    projet.getTitre(),
                    Math.abs(joursRestants)
                );
                alertes.add(new Alerte(
                    "RETARD",
                    message,
                    "CRITIQUE",
                    projet.getId(),
                    projet.getTitre()
                ));
            }
        }
        
        return alertes;
    }
}