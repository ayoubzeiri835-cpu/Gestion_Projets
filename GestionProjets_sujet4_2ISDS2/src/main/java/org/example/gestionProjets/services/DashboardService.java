package org.example.gestionProjets.services;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.example.gestionProjets.entities.Affectation;
import org.example.gestionProjets.entities.EtatTache;
import org.example.gestionProjets.entities.Membre;
import org.example.gestionProjets.entities.Projet;
import org.example.gestionProjets.entities.Tache;
import org.example.gestionProjets.repositories.MembreRepository;
import org.example.gestionProjets.repositories.ProjetRepository;
import org.example.gestionProjets.repositories.TacheRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;

@Service
public class DashboardService {
    
    @Autowired
    private ProjetRepository projetRepository;
    
    @Autowired
    private MembreRepository membreRepository;
    
    @Autowired
    private TacheRepository tacheRepository;
    
    @Autowired
    private EntityManager entityManager;
    
    // Calculer le nombre total de projets
    
    public long getNombreProjets(Long chefDeProjetId) {
        if (chefDeProjetId == null) {
            return projetRepository.count();
        }
        
        TypedQuery<Long> query = entityManager.createQuery(
            "SELECT COUNT(p) FROM Projet p WHERE p.chefDeProjet.id = :chefId",
            Long.class
        );
        query.setParameter("chefId", chefDeProjetId);
        return query.getSingleResult();
    }
    
    // Calculer le nombre total de membres travaillant sur les projets du chef
    public long getNombreMembres(Long chefDeProjetId) {
        if (chefDeProjetId == null) {
            return membreRepository.count();
        }
        
        TypedQuery<Long> query = entityManager.createQuery(
            "SELECT COUNT(DISTINCT a.membre.id) " +
            "FROM Affectation a " +
            "WHERE a.tache.projet.chefDeProjet.id = :chefId",
            Long.class
        );
        query.setParameter("chefId", chefDeProjetId);
        return query.getSingleResult();
    }
    
    // Calculer le nombre total de tâches des projets du chef
    public long getNombreTaches(Long chefDeProjetId) {
        if (chefDeProjetId == null) {
            return tacheRepository.count();
        }
        
        TypedQuery<Long> query = entityManager.createQuery(
            "SELECT COUNT(t) FROM Tache t WHERE t.projet.chefDeProjet.id = :chefId",
            Long.class
        );
        query.setParameter("chefId", chefDeProjetId);
        return query.getSingleResult();
    }
    
    // Calculer le pourcentage d'avancement global des projets du chef
    public double getPourcentageAvancement(Long chefDeProjetId) {
        List<Tache> taches;
        
        if (chefDeProjetId == null) {
            taches = tacheRepository.findAll();
        } else {
            TypedQuery<Tache> query = entityManager.createQuery(
                "SELECT t FROM Tache t WHERE t.projet.chefDeProjet.id = :chefId",
                Tache.class
            );
            query.setParameter("chefId", chefDeProjetId);
            taches = query.getResultList();
        }
        
        if (taches.isEmpty()) {
            return 0.0;
        }
        
        long tachesTerminees = taches.stream()
            .filter(t -> EtatTache.TERMINEE.equals(t.getEtat()))
            .count();
        
        return (tachesTerminees * 100.0) / taches.size();
    }
    
    // Obtenir les statistiques de charge par membre 
    // Uniquement les membres travaillant sur les projets du chef
    public List<Map<String, Object>> getStatistiquesCharge(Long chefDeProjetId) {
        List<Membre> membres;
        
        if (chefDeProjetId == null) {
            membres = membreRepository.findAll();
        } else {
            TypedQuery<Membre> query = entityManager.createQuery(
                "SELECT DISTINCT a.membre FROM Affectation a " +
                "WHERE a.tache.projet.chefDeProjet.id = :chefId",
                Membre.class
            );
            query.setParameter("chefId", chefDeProjetId);
            membres = query.getResultList();
        }
        
        List<Map<String, Object>> stats = new ArrayList<>();
        
        for (Membre membre : membres) {
            Map<String, Object> stat = new HashMap<>();
            stat.put("nom", membre.getPrenom() + " " + membre.getNom());
            stat.put("chargeActuelle", membre.getChargeActuelle());
            stat.put("disponibilite", membre.getDisponibilite());
            
            double pourcentage = 0.0;
            if (membre.getDisponibilite() > 0) {
                pourcentage = (membre.getChargeActuelle() * 100.0) / membre.getDisponibilite();
            }
            stat.put("pourcentageUtilisation", pourcentage);
            
            String statut = "Normal";
            if (pourcentage > 100) {
                statut = "Surchargé";
            } else if (pourcentage > 80) {
                statut = "Proche limite";
            }
            stat.put("statut", statut);
            
            String jpql = chefDeProjetId == null
                ? "SELECT a FROM Affectation a WHERE a.membre = :membre"
                : "SELECT a FROM Affectation a WHERE a.membre = :membre " +
                  "AND a.tache.projet.chefDeProjet.id = :chefId";
            
            TypedQuery<Affectation> query = entityManager.createQuery(jpql, Affectation.class);
            query.setParameter("membre", membre);
            if (chefDeProjetId != null) {
                query.setParameter("chefId", chefDeProjetId);
            }
            List<Affectation> affectations = query.getResultList();
            
            int nombreTaches = affectations.size();
            stat.put("nombreTaches", nombreTaches);
            
            long tachesCompletes = affectations.stream()
                .filter(a -> EtatTache.TERMINEE.equals(a.getTache().getEtat()))
                .count();
            stat.put("tachesCompletes", tachesCompletes);
            
            double pourcentageComplete = nombreTaches > 0 
                ? (tachesCompletes * 100.0) / nombreTaches 
                : 0.0;
            stat.put("pourcentageComplete", pourcentageComplete);
            
            stats.add(stat);
        }
        
        return stats;
    }
    
    // Obtenir les statistiques d'avancement par projet du chef
    public List<Map<String, Object>> getStatistiquesAvancementProjets(Long chefDeProjetId) {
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
        
        List<Map<String, Object>> stats = new ArrayList<>();
        
        for (Projet projet : projets) {
            Map<String, Object> stat = new HashMap<>();
            stat.put("id", projet.getId());
            stat.put("titre", projet.getTitre());
            stat.put("deadline", projet.getDeadline());
            
            Set<Tache> taches = projet.getTaches();
            int totalTaches = taches.size();
            long tachesTerminees = taches.stream()
                .filter(t -> EtatTache.TERMINEE.equals(t.getEtat()))
                .count();
            
            double pourcentage = totalTaches > 0 ? (tachesTerminees * 100.0) / totalTaches : 0.0;
            
            stat.put("totalTaches", totalTaches);
            stat.put("tachesTerminees", tachesTerminees);
            stat.put("pourcentageAvancement", pourcentage);
            
            long joursRestants = ChronoUnit.DAYS.between(LocalDate.now(), projet.getDeadline());
            stat.put("joursRestants", joursRestants);
            
            stats.add(stat);
        }
        
        return stats;
    }
    
    // Obtenir la distribution des tâches par état pour les projets du chef
    public Map<String, Long> getDistributionTachesParEtat(Long chefDeProjetId) {
        List<Tache> taches;
        
        if (chefDeProjetId == null) {
            taches = tacheRepository.findAll();
        } else {
            TypedQuery<Tache> query = entityManager.createQuery(
                "SELECT t FROM Tache t WHERE t.projet.chefDeProjet.id = :chefId",
                Tache.class
            );
            query.setParameter("chefId", chefDeProjetId);
            taches = query.getResultList();
        }
        
        Map<String, Long> distribution = new HashMap<>();

        distribution.put("A_FAIRE", taches.stream().filter(t -> EtatTache.A_FAIRE.equals(t.getEtat())).count());
        distribution.put("EN_COURS", taches.stream().filter(t -> EtatTache.EN_COURS.equals(t.getEtat())).count());
        distribution.put("TERMINEE", taches.stream().filter(t -> EtatTache.TERMINEE.equals(t.getEtat())).count());

        return distribution;
    }
}
