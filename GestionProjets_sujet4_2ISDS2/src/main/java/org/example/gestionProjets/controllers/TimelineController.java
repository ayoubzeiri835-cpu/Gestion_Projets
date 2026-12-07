package org.example.gestionProjets.controllers;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.example.gestionProjets.entities.Affectation;
import org.example.gestionProjets.entities.EtatTache;
import org.example.gestionProjets.entities.Projet;
import org.example.gestionProjets.entities.Tache;
import org.example.gestionProjets.entities.TimelineEtat;
import org.example.gestionProjets.entities.Utilisateur;
import org.example.gestionProjets.repositories.AffectationRepository;
import org.example.gestionProjets.repositories.TacheRepository;
import org.example.gestionProjets.services.ProjetService;
import org.example.gestionProjets.services.TimelineService;
import org.example.gestionProjets.services.UtilisateurService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
@RequestMapping("/timeline")
public class TimelineController {
	
	
    @Autowired
    private ProjetService projetService;

    @Autowired
    private TimelineService timelineService;
   @Autowired
   private UtilisateurService utilisateurService;
    @Autowired
    private TacheRepository tacheRepository;
    @GetMapping
    public String afficherTimeline(Model model, Authentication authentication) {
    	
        List<Projet> projets = projetService.getAllProjetsAvecTaches();
        
        List<Projet> projetsAvecTachesAffectees = projets.stream()
        		.filter(projet -> projet.getTaches().stream()
        			    .anyMatch(tache -> tache.getAffectation() != null))
            .toList();
        Map<Long, TimelineEtat> etats = new HashMap<>();
        Map<Long, String> etatClasses = new HashMap<>();
        Map<Long, Long> joursRestantsMap = new HashMap<>();
        Map<Long, Double> progressionProjetMap = new HashMap<>();
        Map<Long, String> progressionClassMap = new HashMap<>();
        Map<Long, String> progressionMessageMap = new HashMap<>();
        Map<Long, Double> progressionParProjetMap = new HashMap<>();
        Map<Long, String> progressionClassParProjetMap = new HashMap<>();
        Map<Long, String> progressionMessageParProjetMap = new HashMap<>();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy"); // <- ici

        for (Projet projet : projetsAvecTachesAffectees) {
            long joursRestants = ChronoUnit.DAYS.between(LocalDate.now(), projet.getDeadline());
            double progressionProjet = timelineService.calculerProgressionProjet(projet);
            String progressionClass = timelineService.getProgressionClass(projet);
            String progressionMessage = timelineService.getProgressionMessage(projet);
            progressionParProjetMap.put(projet.getId(), progressionProjet);
            progressionClassParProjetMap.put(projet.getId(), progressionClass);
            progressionMessageParProjetMap.put(projet.getId(), progressionMessage);
            joursRestantsMap.put(projet.getId(), joursRestants);
            for (Tache tache : projet.getTaches()) {
                if (tache.getAffectation() != null) {
                    // État de la tâche (unique par tâche)
                    TimelineEtat etat = timelineService.calculerEtat(tache);
                    etats.put(tache.getId(), etat);
                    progressionProjetMap.put(tache.getId(), progressionProjet);
                    progressionClassMap.put(tache.getId(), progressionClass);
                    progressionMessageMap.put(tache.getId(), progressionMessage);
                }
            }
        }
		 Long chefDeProjetId = null;
         UserDetails userDetails = (UserDetails) authentication.getPrincipal();
         String email = userDetails.getUsername();
         
         // Récupérer l'utilisateur depuis la base
         Utilisateur user = utilisateurService.findOneByEmail(email).orElse(null);
         Long membreConnecteId =user.getId();
         
         if (user != null && user.getRole() == 0) {
          
             chefDeProjetId = user.getId();
         }
        
        List<Tache> mesTaches = timelineService.getTachesForMembre(membreConnecteId);
        long countNonDemarree = mesTaches.stream()
                .filter(t -> t.getEtat().toString().equals("A_FAIRE"))
                .count();
            
            long countEnCours = mesTaches.stream()
                .filter(t -> t.getEtat().toString().equals("EN_COURS"))
                .count();
            
            long countTerminee = mesTaches.stream()
                .filter(t -> t.getEtat().toString().equals("TERMINEE"))
                .count();
        for (Tache tache : mesTaches) {
            long joursRestants = ChronoUnit.DAYS.between(LocalDate.now(), tache.getProjet().getDeadline());
            joursRestantsMap.put(tache.getId(), joursRestants);
            // Déjà calculé pour les projets, mais tu peux recalculer si tu veux des classes spécifiques
            TimelineEtat etat = timelineService.calculerEtat(tache);
            etats.put(tache.getId(), etat);
            switch (etat) {
                case TERMINEE -> etatClasses.put(tache.getId(), "bg-success");
                case RISQUE -> etatClasses.put(tache.getId(), "bg-warning");
                case BLOQUEE, SURCHARGE -> etatClasses.put(tache.getId(), "bg-danger");
                case NON_DEMARREE -> etatClasses.put(tache.getId(), "bg-secondary");
                default -> etatClasses.put(tache.getId(), "bg-info");
            }
        }
        model.addAttribute("projets", projetsAvecTachesAffectees);
        model.addAttribute("mesTaches", mesTaches);
        model.addAttribute("etats", etats);
        model.addAttribute("joursRestantsMap", joursRestantsMap);
        model.addAttribute("formatter", formatter);
        model.addAttribute("progressionParProjetMap", progressionParProjetMap);
        model.addAttribute("progressionClassParProjetMap", progressionClassParProjetMap);
        model.addAttribute("progressionMessageParProjetMap", progressionMessageParProjetMap);
        model.addAttribute("progressionProjetMap", progressionProjetMap);
        model.addAttribute("progressionClassMap", progressionClassMap);
        model.addAttribute("progressionMessageMap", progressionMessageMap);
        model.addAttribute("countNonDemarree", countNonDemarree);
        model.addAttribute("countEnCours", countEnCours);
        model.addAttribute("countTerminee", countTerminee);
        model.addAttribute("userId", membreConnecteId);
        model.addAttribute("userNom", user.getPrenom() + " " + user.getNom());
        model.addAttribute("userRole", user.getRole());
        model.addAttribute("userAvatar", "https://ui-avatars.com/api/?name=" + user.getPrenom() + "+" + user.getNom() + "&background=6366f1&color=fff");
        
        return "timeline";
    }
  
    @PostMapping("/updateTempsTravaille")
    @ResponseBody
    public Map<String, Object> updateTempsTravaille(
            @RequestParam Long tacheId, 
            @RequestParam Double heuresTravaillees) {
        try {
            Tache tache = tacheRepository.findById(tacheId)
                .orElseThrow(() -> new RuntimeException("Tâche non trouvée"));
            Double nouveauTemps = tache.getTempsTravaille() + heuresTravaillees;
            tache.setTempsTravaille(nouveauTemps);
            tacheRepository.save(tache);
            
            return Map.of(
                "status", "success",
                "message", "Temps mis à jour",
                "tempsTravaille", nouveauTemps,
                "etat", tache.getEtat().toString()
            );
        } catch (Exception e) {
            return Map.of(
                "status", "error",
                "message", e.getMessage()
            );
        }
    }
    @PostMapping("/updateEtat")
    @ResponseBody
    public Map<String, String> updateEtat(@RequestParam Long tacheId, @RequestParam String nouvelEtat) {
        try {
            Tache tache = tacheRepository.findById(tacheId)
                .orElseThrow(() -> new RuntimeException("Tâche non trouvée"));

            switch (nouvelEtat) {
                case "NON_DEMARREE" -> tache.setEtat(EtatTache.A_FAIRE);
                case "EN_COURS" -> tache.setEtat(EtatTache.EN_COURS);
                case "TERMINEE" -> tache.setEtat(EtatTache.TERMINEE);
                default -> throw new IllegalArgumentException("État invalide: " + nouvelEtat);
            }

            tacheRepository.save(tache);
            
            return Map.of(
                "status", "success",
                "message", "Tâche mise à jour avec succès"
            );
        } catch (Exception e) {
            return Map.of(
                "status", "error",
                "message", e.getMessage()
            );
        }
    }
    
}