package org.example.gestionProjets.services;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.stream.Collectors;

import org.example.gestionProjets.entities.Affectation;
import org.example.gestionProjets.entities.EtatTache;
import org.example.gestionProjets.entities.Membre;
import org.example.gestionProjets.entities.Projet;
import org.example.gestionProjets.entities.Tache;
import org.example.gestionProjets.entities.TimelineEtat;
import org.example.gestionProjets.repositories.AffectationRepository;
import org.example.gestionProjets.repositories.TacheRepository;
import java.util.Set;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
	public class TimelineService {
	   @Autowired
	    private TacheRepository tacheRepository;
	  private final AffectationRepository affectationRepo ;
	  public TimelineService(AffectationRepository affectationRepo) {
	        this.affectationRepo = affectationRepo;
	    }
	  public double calculerProgressionProjet(Projet projet) {
		    Set<Tache> taches = projet.getTaches();
		    
		    if (taches == null || taches.isEmpty()) {
		        return 0.0;
		    }
		    
		    long tachesTerminees = taches.stream()
		        .filter(t -> t.getEtat() == EtatTache.TERMINEE)
		        .count();
		    
		    return (tachesTerminees * 100.0) / taches.size();
		}
	  public boolean projetARisque(Projet projet) {
		    long joursRestants = ChronoUnit.DAYS.between(
		        LocalDate.now(),
		        projet.getDeadline()
		    );
		    
		    boolean deadlineProche =(joursRestants == 1 || joursRestants == 0);
		    
		    boolean aTachesNonTerminees = projet.getTaches().stream()
		        .anyMatch(t -> t.getEtat() != EtatTache.TERMINEE);
		    
		    return deadlineProche && aTachesNonTerminees;
		}
	  public boolean projetDeadlineDepassee(Projet projet) {
		    long joursRestants = ChronoUnit.DAYS.between(
		        LocalDate.now(),
		        projet.getDeadline()
		    );
		    
		    boolean deadlineDepassee = joursRestants <0;
		    
		    boolean aTachesNonTerminees = projet.getTaches().stream()
		        .anyMatch(t -> t.getEtat() != EtatTache.TERMINEE);
		    
		    return deadlineDepassee && aTachesNonTerminees;
		}
	  public String getProgressionClass(Projet projet) {
		    double progression = calculerProgressionProjet(projet);
		    if (progression == 100.0) {
		        return "progress-terminee";
		    }
		    if (projetDeadlineDepassee(projet)) {
		        return "progress-deadline-depassee";
		    }
		    if (projetARisque(projet)) {
		        return "progress-risque";
		    }
		    return "progress-ok";
		}

		public String getProgressionMessage(Projet projet) {
		    if (calculerProgressionProjet(projet) == 100.0) {
		        return "Projet terminé";
		    }
		    if (projetDeadlineDepassee(projet)) {
		        return "Deadline dépassée !";
		    }
		    if (projetARisque(projet)) {
		        long joursRestants = ChronoUnit.DAYS.between(LocalDate.now(), projet.getDeadline());
		        return "Deadline proche ";
		    }
		    return "En cours";
		}
	    public TimelineEtat calculerEtat(Tache tache) {

	        if (tache.getEtat() == EtatTache.TERMINEE) {
	            return TimelineEtat.TERMINEE;
	        }

	        Projet projet = tache.getProjet();

	 
	        boolean bloqueeParPriorite = projet.getTaches().stream()
	            .anyMatch(t ->
	                t.getPriorite() < tache.getPriorite() &&
	                t.getEtat() != EtatTache.TERMINEE
	            );

	        if (bloqueeParPriorite) {
	            return TimelineEtat.BLOQUEE;
	        }

	     
	        if (tache.getAffectation() == null) {
	            return TimelineEtat.BLOQUEE;
	        }
	       
	        Affectation affectation = tache.getAffectation();
	        Membre membre = affectation.getMembre();

	        if (membre.getDisponibilite() == 0) {
	            return TimelineEtat.SURCHARGE;
	        }

	        double tauxOccupation = membre.getChargeActuelle() / membre.getDisponibilite();

	        if (tauxOccupation >= 0.8) {
	            return TimelineEtat.SURCHARGE;
	        }

	        long joursRestants = ChronoUnit.DAYS.between(
	                LocalDate.now(),
	                projet.getDeadline()
	            );
	       

	
	        if (tache.getEtat() == EtatTache.EN_COURS) {
	            return TimelineEtat.EN_COURS;
	        }

	       
	        return TimelineEtat.NON_DEMARREE;
	    }
	 
	    public List<Tache> getTachesForMembre(Long membreId) {
	        return tacheRepository.findByMembreIdOrderByPrioriteAsc(membreId);
	    }
	}

