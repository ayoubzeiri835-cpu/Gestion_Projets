package org.example.gestionProjets.services;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.example.gestionProjets.entities.ChefDeProjet;
import org.example.gestionProjets.entities.EtatTache;
import org.example.gestionProjets.entities.Membre;
import org.example.gestionProjets.entities.Projet;
import org.example.gestionProjets.entities.Tache;
import org.example.gestionProjets.repositories.ProjetRepository;
import org.example.gestionProjets.repositories.TacheRepository;

import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

import org.example.gestionProjets.entities.Projet;
import org.example.gestionProjets.repositories.ProjetRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProjetService {

    @Autowired
    private ProjetRepository projetRepository;
    
    @Autowired
    private TacheRepository tacheRepository;
    
    @Autowired
    @Lazy
    private TacheService tacheService;
    
    public List<Projet> getAllProjetsWithDetails() {
        return projetRepository.findAllWithDetails();
    }
    
    public Projet getProjetWithDetails(Long id) {
        return projetRepository.findByIdWithDetails(id)
                .orElseThrow(() -> new RuntimeException("Projet introuvable"));
    }
    public List<Membre> getMembresByProjetId(Long projetId) {
        return projetRepository.findMembresByProjetId(projetId);
    }
    
    public List<Projet> getAllProjets() {
        return projetRepository.findAll();
    }

    public Projet getProjetAvecTaches(Long id) {
        return projetRepository.findById(id).orElseThrow();
    }
    public List<Projet> getAllProjetsAvecTaches() {
        return projetRepository.findAllWithTachesAndAffectations();
    }
	public Projet getProjetById(Long id) {
		return projetRepository.findById(id).orElseThrow();
	}
	
	// Create a new project with multiple tasks
	@Transactional
	public Projet createProjet(Projet projet, List<Map<String, Object>> tachesList) {
	    // Save the project first
	    Projet savedProjet = projetRepository.save(projet);
	    
	    // Create tasks if provided
	    if (tachesList != null && !tachesList.isEmpty()) {
	        for (Map<String, Object> tacheData : tachesList) {
	            Tache tache = new Tache();
	            tache.setNom((String) tacheData.get("nom"));
	            tache.setDuree(Double.parseDouble(tacheData.get("duree").toString()));
	            tache.setPriorite(Integer.parseInt(tacheData.get("priorite").toString()));
	            tache.setEtat(EtatTache.A_FAIRE);
	            tache.setProjet(savedProjet);
	            
	            tacheRepository.save(tache);
	        }
	    }
	    
	    return savedProjet;
	}
	
	// Update an existing project
	@Transactional
	public Projet updateProjet(Long id, Projet projetDetails) {
	    Projet projet = projetRepository.findById(id)
	            .orElseThrow(() -> new RuntimeException("Projet introuvable"));
	    
	    // Update project fields
	    if (projetDetails.getTitre() != null) {
	        projet.setTitre(projetDetails.getTitre());
	    }
	    if (projetDetails.getDescription() != null) {
	        projet.setDescription(projetDetails.getDescription());
	    }
	    if (projetDetails.getDateDebut() != null) {
	        projet.setDateDebut(projetDetails.getDateDebut());
	    }
	    if (projetDetails.getDeadline() != null) {
	        projet.setDeadline(projetDetails.getDeadline());
	    }
	    if (projetDetails.getChefDeProjet() != null) {
	        projet.setChefDeProjet(projetDetails.getChefDeProjet());
	    }
	    
	    return projetRepository.save(projet);
	}
	
	// Delete a project and all its tasks
	@Transactional
	public void deleteProjet(Long id) {
	    Projet projet = projetRepository.findByIdWithDetails(id)
	            .orElseThrow(() -> new RuntimeException("Projet introuvable"));
	    
	    // Delete all tasks associated with this project using the supprimerTache method
	    List<Tache> taches = new ArrayList<>(projet.getTaches());
	    for (Tache tache : taches) {
	        tacheService.supprimerTache(tache.getId());
	    }
	    
	    // Now delete the project
	    projetRepository.delete(projet);
	}

}
