package org.example.gestionProjets.services;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.example.gestionProjets.entities.Affectation;
import org.example.gestionProjets.entities.Competence;
import org.example.gestionProjets.entities.EtatTache;
import org.example.gestionProjets.entities.Membre;
import org.example.gestionProjets.entities.Tache;
import org.example.gestionProjets.repositories.AffectationRepository;
import org.example.gestionProjets.repositories.CompetanceRepository;
import org.example.gestionProjets.repositories.MembreRepository;
import org.example.gestionProjets.repositories.TacheRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TacheService {
	@Autowired
    private TacheRepository tacheRepository;
	@Autowired
    private MembreRepository membreRepository;
	@Autowired
    private AffectationRepository affectationRepository;
	@Autowired
    private CompetanceRepository competenceRepository;
	@Transactional(readOnly = true)
	public Tache getTacheById(Long id) {
	    Tache tache = tacheRepository.findByIdWithDetails(id)
	            .orElseThrow(() -> new RuntimeException("Tâche introuvable"));

	    tache.getCompetencesRequises().size();
	    
	    return tache;
	}
	 public Tache findById(Long id) {

	        return tacheRepository.findById(id).orElse(null);

	    }
	  
	 @Transactional
	 public Tache modifierTache(Long tacheId, String nom, Double duree, Integer priorite, List<Long> competenceIds, boolean dureeModifiee) {
	     Tache tache = tacheRepository.findByIdWithDetails(tacheId)
	             .orElseThrow(() -> new RuntimeException("Tâche introuvable"));
	     
	     if (tache.getEtat() != EtatTache.A_FAIRE) {
	         throw new IllegalStateException("Seules les tâches à l'état 'À faire' peuvent être modifiées");
	     }
	     
	     Double ancienneDuree = tache.getDuree();
	     

	     if (nom != null && !nom.trim().isEmpty()) {
	         tache.setNom(nom);
	     }
	     
	     if (priorite != null) {
	         tache.setPriorite(priorite);
	     }
	     if (competenceIds != null){
	         Set<Competence> competences = new HashSet<>(competenceRepository.findAllById(competenceIds));
	         tache.setCompetencesRequises(competences);
	     }

	     if (duree != null && !duree.equals(ancienneDuree)) {
	         Affectation affectation = tache.getAffectation();
	         
	         if (affectation != null && !dureeModifiee) {
	             throw new IllegalStateException("DUREE_MODIFIEE_AVEC_AFFECTATION");
	         }
	         
	         if (affectation != null && dureeModifiee) {
	             Membre membre = affectation.getMembre();
	             
	             if (membre.getChargeActuelle() != null && membre.getChargeActuelle() >= ancienneDuree) {
	                 membre.setChargeActuelle(membre.getChargeActuelle() - ancienneDuree);
	                 membreRepository.save(membre);
	             }
	             
	             tache.setAffectation(null);
	             affectationRepository.delete(affectation);
	         }
	         
	         tache.setDuree(duree);
	     }
	     
	     return tacheRepository.save(tache);
	 }
	@Transactional
	    public void supprimerTache(Long tacheId) {

	        Tache tache = tacheRepository.findById(tacheId)
	                .orElseThrow(() ->
	                        new RuntimeException("Tâche introuvable"));

	        Affectation affectation = tache.getAffectation();

	        if (affectation != null) {

	            Membre membre = affectation.getMembre();
	            Double charge = tache.getDuree();
	            if (membre.getChargeActuelle() < charge) {
	                throw new IllegalStateException(
	                    "Incohérence de charge détectée"
	                );
	            }

	            membre.setChargeActuelle(
	                membre.getChargeActuelle() - charge
	            );

	            membreRepository.save(membre);
	        }

	        tacheRepository.delete(tache);
	    }
	
	@Transactional
	public Tache createTache(Tache tache) {
	
	    if (tache.getEtat() == null) {
	        tache.setEtat(EtatTache.A_FAIRE);
	    }

	    if (tache.getTempsTravaille() == null) {
	        tache.setTempsTravaille(0.0);
	    }
	    
	    return tacheRepository.save(tache);
	}
}
