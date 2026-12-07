package org.example.gestionProjets.services;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import org.example.gestionProjets.entities.Affectation;
import org.example.gestionProjets.entities.Competence;
import org.example.gestionProjets.entities.Membre;
import org.example.gestionProjets.entities.Tache;
import org.example.gestionProjets.entities.EtatTache;
import org.example.gestionProjets.repositories.AffectationRepository;
import org.example.gestionProjets.repositories.MembreRepository;
import org.example.gestionProjets.repositories.TacheRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class AffectationService {

    private final MembreRepository membreRepo;
    private final TacheRepository tacheRepo;
    private final AffectationRepository affectationRepo;

    public AffectationService(MembreRepository membreRepo, TacheRepository tacheRepo, AffectationRepository affectationRepo) {
        this.membreRepo = membreRepo;
        this.tacheRepo = tacheRepo;
        this.affectationRepo = affectationRepo;
    }

public void affecterMembreATache(Long membreId, Long tacheId) {
     
        Membre membre = membreRepo.findById(membreId)
            .orElseThrow(() -> new IllegalArgumentException("Membre introuvable"));

        Tache tache = tacheRepo.findById(tacheId)
            .orElseThrow(() -> new IllegalArgumentException("Tâche introuvable"));

        if (tache.getEtat() == EtatTache.TERMINEE) {
            throw new IllegalStateException("Impossible d’affecter une tâche terminée");
        }
        if (tache.getAffectation() != null) {
            throw new IllegalStateException("Tâche déjà affectée à un membre");
        }
        if (!membre.getCompetences().containsAll(tache.getCompetencesRequises())) {
            throw new IllegalStateException(
                "Le membre ne possède pas toutes les compétences requises"
            );
        }
        double chargeTache = tache.getDuree();
        double chargeFuture = membre.getChargeActuelle() + chargeTache;

        if (chargeFuture > membre.getDisponibilite()) {
            throw new IllegalStateException(
                "Surcharge détectée : disponibilité insuffisante"
            );
        }
        Affectation affectation = new Affectation();
        affectation.setMembre(membre);
        affectation.setTache(tache);
        affectation.setDateAffectation(LocalDate.now());
        tache.setAffectation(affectation);
        affectationRepo.save(affectation);
        membre.setChargeActuelle(chargeFuture);
        membreRepo.save(membre);

    }
    public List<Affectation> getTimeline(Long projetId) {
        return affectationRepo.findAll()
            .stream()
            .filter(a -> a.getTache().getProjet().getId().equals(projetId))
            .sorted(Comparator.comparing(a -> a.getTache().getPriorite()))
            .toList();
    }
    public List<Affectation> getAllAffectations() {
        return affectationRepo.findAll();
    }
    public List<Affectation> getTimelineData() {
        return affectationRepo.findAllForTimeline();
    }
    public Tache findById(Long id) {
        return tacheRepo.findById(id).orElse(null);
    }

    private boolean estCompatible(Membre m, Tache t) {
        if (t.getCompetencesRequises() == null || t.getCompetencesRequises().isEmpty()) {
            return true; 
        }
        if (m.getCompetences() == null || m.getCompetences().isEmpty()) {
            return false;
        }

        return t.getCompetencesRequises().stream()
            .allMatch(ct -> 
                m.getCompetences().stream()
                 .anyMatch(cm -> cm.getNom().equals(ct.getNom())) 
            );
    }

public int repartitionAutomatique(Long projetId) {
    List<Tache> taches = tacheRepo.findByProjetIdAndEtat(projetId, EtatTache.A_FAIRE);
    List<Membre> membres = membreRepo.findAll();
    if(taches.isEmpty()) System.err.println("aucune tache a faire");
    if (taches.isEmpty() || membres.isEmpty()) {
        return 0;
    }
    
    taches.sort(Comparator
        .comparing(Tache::getPriorite)
        .thenComparing(Tache::getDuree, Comparator.reverseOrder())
    );
    
    Map<Long, Double> chargesActuelles = new HashMap<>();
    for (Membre m : membres) {
        double charge = (m.getChargeActuelle() != null) ? m.getChargeActuelle() : 0.0;
        chargesActuelles.put(m.getId(), charge);
    }
    
    int nbAffectations = 0;
    
    for (Tache tache : taches) {
        System.out.println("\n nom tache: " + tache.getNom());
        System.out.println("Priorité: " + tache.getPriorite() + " | Durée: " + tache.getDuree() + "h");
        
        Set<String> competencesRequises = tache.getCompetencesRequises().stream()
            .map(Competence::getNom)
            .collect(Collectors.toSet());
        System.err.println("Compétences requises: " + competencesRequises);
        
        Membre meilleurMembre = trouverMembreOptimal(tache, membres, chargesActuelles);
        
        if (meilleurMembre != null) {
            try {
            	System.err.println(meilleurMembre.getNom()+meilleurMembre.getPrenom());
                affecterMembreATache(meilleurMembre.getId(), tache.getId());
                
                double nouvelleCharge = chargesActuelles.get(meilleurMembre.getId()) + tache.getDuree();
                chargesActuelles.put(meilleurMembre.getId(), nouvelleCharge);
                
                nbAffectations++;
            } catch (Exception e) {
                System.err.println("Erreur: " + e.getMessage());
            }
        }else {
            System.err.println("Aucun membre compatible trouvé");
           
        }
    }
    
    return nbAffectations;
}

private Membre trouverMembreOptimal(Tache tache, List<Membre> membres, 
                                     Map<Long, Double> chargesActuelles) {
    
    List<Membre> membresCompatibles = membres.stream()
        .filter(m -> estCompatible(m, tache))
        .filter(m -> aCapaciteDisponible(m, tache, chargesActuelles))
        .filter(m -> possedeCompetencesExactes(m, tache)) 
        .collect(Collectors.toList());
    
    if (membresCompatibles.isEmpty()) {
        return null;
    }
    return membresCompatibles.stream()
        .min(Comparator.comparingDouble(m -> calculerScoreAffectation(m, tache, chargesActuelles)))
        .orElse(null); 
}
private boolean possedeCompetencesExactes(Membre membre, Tache tache) {
    if (tache.getCompetencesRequises() == null || tache.getCompetencesRequises().isEmpty()) {
        return true;
    }
    
    if (membre.getCompetences() == null || membre.getCompetences().isEmpty()) {
        return false;
    }
    
    Set<String> competencesRequises = tache.getCompetencesRequises().stream()
        .map(Competence::getNom)
        .collect(Collectors.toSet());
    
    Set<String> competencesMembre = membre.getCompetences().stream()
        .map(Competence::getNom)
        .collect(Collectors.toSet());
    
    return competencesMembre.containsAll(competencesRequises);
}

private boolean aCapaciteDisponible(Membre membre, Tache tache, 
                                     Map<Long, Double> chargesActuelles) {
    double chargeActuelle = chargesActuelles.get(membre.getId());
    return membre.getDisponibilite() - chargeActuelle >= tache.getDuree();
}


private double calculerScoreAffectation(Membre membre, Tache tache, 
                                         Map<Long, Double> chargesActuelles) {
    
  
    double POIDS_CHARGE = 0.6;           
    double POIDS_DISPONIBILITE = 0.4;    

    double chargeActuelle = chargesActuelles.get(membre.getId());
    double scoreCharge = chargeActuelle / membre.getDisponibilite();
    double disponibiliteRestante = membre.getDisponibilite() - chargeActuelle;
    double scoreDisponibilite = 1.0 - (disponibiliteRestante / membre.getDisponibilite());
    return (POIDS_CHARGE * scoreCharge) + (POIDS_DISPONIBILITE * scoreDisponibilite);
}
}
