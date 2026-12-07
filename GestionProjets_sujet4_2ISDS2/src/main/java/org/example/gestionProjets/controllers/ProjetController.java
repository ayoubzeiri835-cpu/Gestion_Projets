package org.example.gestionProjets.controllers;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.example.gestionProjets.entities.EtatTache;
import org.example.gestionProjets.entities.Membre;
import org.example.gestionProjets.entities.Projet;
import org.example.gestionProjets.entities.Tache;
import org.example.gestionProjets.services.ChefDeProjetService;
import org.example.gestionProjets.services.MembreService;
import org.example.gestionProjets.services.ProjetService;
import org.example.gestionProjets.services.TacheService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.ui.Model;
import java.lang.IllegalStateException;

@Controller
public class ProjetController {
    
    @Autowired
    private ProjetService projetService;
    @Autowired
    private TacheService tacheService;
    
   
    
  /*  private int calculateProgressPercentage(Set<Tache> taches) {
        if (taches == null || taches.isEmpty()) {
            return 0;
        }
        
        long completedTasks = taches.stream()
                .filter(tache -> "TERMINE".equals(tache.getEtat().toString()))
                .count();
        
        return (int) Math.round((completedTasks * 100.0) / taches.size());
    }*/
    private int calculateProgressPercentage(Set<Tache> taches) {
        if (taches == null || taches.isEmpty()) {
            return 0;
        }

        long completedTasks = taches.stream()
                .filter(t -> t.getEtat() == EtatTache.TERMINEE)
                .count();

        return (int) Math.round((completedTasks * 100.0) / taches.size());
    }

    public boolean isProjectLate(LocalDate deadline, int progressPercentage) {
        if (deadline == null) {
            return false;
        }
        LocalDate today = LocalDate.now();
        return deadline.isBefore(today) && progressPercentage < 100;
    }
    @GetMapping("/projets")
    public String afficherProjet(Model model) {
        try {
            // Récupérer les projets
            List<Projet> projets = projetService.getAllProjets();
            
            // Calculer les statistiques pour chaque projet
            List<Map<String, Object>> projetsWithStats = new ArrayList<>();
            
            for (Projet projet : projets) {
                Map<String, Object> projetData = new HashMap<>();
                projetData.put("projet", projet);
                
                // Calculer le pourcentage de progression
                int progressPercentage = calculateProgressPercentage(projet.getTaches());
                projetData.put("progressPercentage", progressPercentage);
                
                // Vérifier si le projet est en retard
                boolean isLate = isProjectLate(projet.getDeadline(), progressPercentage);
                projetData.put("isLate", isLate);
                
                projetsWithStats.add(projetData);
            }
            
            // Ajouter les données au modèle
            model.addAttribute("projets", projets);
            model.addAttribute("projetsWithStats", projetsWithStats);
           //model.addAttribute("chefsDeProjet", chefDeProjetService.getAllChefsDeProjet());
            
            return "projets";
            
        } catch (Exception e) {
            e.printStackTrace();
            model.addAttribute("error", "Erreur: " + e.getMessage());
            return "projets";
        }
    }
    
  /*  @GetMapping("/projets/{id}/details")
    public String getProjectDetails(@PathVariable Long id, Model model) {
        Projet projet = projetService.getProjetById(id);
        model.addAttribute("projet", projet);
        return "fragments/projet-details :: details";
    }*/
    
   /* @PostMapping("/projets/create")
    public String createProject(@ModelAttribute Projet projet, 
                                @RequestParam(required = false) List<String> initialTasks) {
        // Créer le projet avec les tâches initiales
        projetService.createProjet(projet, initialTasks);
        return "redirect:/projets";
    }
    
    @DeleteMapping("/projets/{id}/delete")
    @ResponseBody
    public ResponseEntity<?> deleteProject(@PathVariable Long id) {
        try {
            projetService.deleteProjet(id);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    @PostMapping("/taches/create")
    public String createTask(@ModelAttribute Tache tache) {
        // Créer la tâche
        // Implémentez cette méthode dans votre service
        return "redirect:/projets";
    }
    
    @PostMapping("/taches/{id}/update-status")
    @ResponseBody
    public ResponseEntity<?> updateTaskStatus(@PathVariable Long id, 
                                             @RequestBody Map<String, String> request) {
        try {
            String newStatus = request.get("statut");
            // Mettre à jour le statut de la tâche
            // Implémentez cette méthode dans votre service
            return ResponseEntity.ok().body(Map.of("success", true));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("success", false, "error", e.getMessage()));
        }
    }*/
    @GetMapping("/api/projets/{id}")
    @ResponseBody  
    public Projet getProjetDetails(@PathVariable Long id) {
        return projetService.getProjetWithDetails(id);
    }
    @GetMapping("/projets/{id}/membres")
    public ResponseEntity<List<Membre>> getMembresByProjet(@PathVariable Long id) {
        try {
            List<Membre> membres = projetService.getMembresByProjetId(id);
            return ResponseEntity.ok(membres);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    @GetMapping("/projets/taches/{id}")
    @ResponseBody
    public ResponseEntity<?> getTacheDetails(@PathVariable Long id) {
        try {
            Tache tache = tacheService.getTacheById(id);
            return ResponseEntity.ok(tache);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", e.getMessage()));
        }
    }
    
    // Modifier une tâche
    /*@PutMapping("/projets/taches/{id}/modifier")
    @ResponseBody
    public ResponseEntity<?> modifierTache(
            @PathVariable Long id,
            @RequestBody Map<String, Object> updates) {
        try {
            String nom = (String) updates.get("nom");
            Double duree = updates.get("duree") != null ? 
                Double.parseDouble(updates.get("duree").toString()) : null;
            Integer priorite = updates.get("priorite") != null ? 
                Integer.parseInt(updates.get("priorite").toString()) : null;
            boolean dureeModifiee = updates.get("dureeModifiee") != null ? 
                (Boolean) updates.get("dureeModifiee") : false;
            
            Tache tache = tacheService.modifierTache(id, nom, duree, priorite, dureeModifiee);
            
            return ResponseEntity.ok(Map.of(
                "message", "Tâche modifiée avec succès",
                "tache", tache
            ));
        } catch (IllegalStateException e) {
            if ("DUREE_MODIFIEE_AVEC_AFFECTATION".equals(e.getMessage())) {
                return ResponseEntity.status(HttpStatus.CONFLICT)
                        .body(Map.of(
                            "error", "DUREE_MODIFIEE_AVEC_AFFECTATION",
                            "message", "La modification de la durée supprimera l'affectation actuelle"
                        ));
            }
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", e.getMessage()));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Erreur lors de la modification de la tâche"));
        }
    }*/
    @PutMapping("/projets/taches/{id}/modifier")
    @ResponseBody
    public ResponseEntity<?> modifierTache(@PathVariable Long id, @RequestBody Map<String, Object> updates) {
        try {
            String nom = (String) updates.get("nom");
            Double duree = updates.get("duree") != null ? Double.parseDouble(updates.get("duree").toString()) : null;
            Integer priorite = updates.get("priorite") != null ? Integer.parseInt(updates.get("priorite").toString()) : null;
            boolean dureeModifiee = updates.get("dureeModifiee") != null ? (Boolean) updates.get("dureeModifiee") : false;
            
            // Récupérer les IDs des compétences
            List<Long> competenceIds = null;
            if (updates.get("competences") != null) {
                competenceIds = ((List<?>) updates.get("competences")).stream()
                    .map(obj -> Long.parseLong(obj.toString()))
                    .collect(Collectors.toList());
            }
            
            Tache tache = tacheService.modifierTache(id, nom, duree, priorite, competenceIds, dureeModifiee);
            
            return ResponseEntity.ok(Map.of("message", "Tâche modifiée avec succès", "tache", tache));
        } catch (IllegalStateException e) {
            if ("DUREE_MODIFIEE_AVEC_AFFECTATION".equals(e.getMessage())) {
                return ResponseEntity.status(HttpStatus.CONFLICT)
                        .body(Map.of("error", "DUREE_MODIFIEE_AVEC_AFFECTATION", "message", "La modification de la durée supprimera l'affectation actuelle"));
            }
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("error", "Erreur lors de la modification de la tâche"));
        }
    }
    @DeleteMapping("/projets/taches/{id}/delete")
    @ResponseBody
    public ResponseEntity<?> deleteTask(@PathVariable Long id) {
        try {
            // Appeler la méthode de suppression du service
            tacheService.supprimerTache(id);
            
            return ResponseEntity.ok()
                .body(Map.of("message", "Tâche supprimée avec succès"));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("error", "Erreur lors de la suppression de la tâche"));
        }
    }
    
    // Create a new project with tasks
    @PostMapping("/api/projets/create")
    @ResponseBody
    public ResponseEntity<?> createProject(@RequestBody Map<String, Object> requestData) {
        try {
            // Extract project data
            Map<String, Object> projetData = (Map<String, Object>) requestData.get("projet");
            List<Map<String, Object>> tachesList = (List<Map<String, Object>>) requestData.get("taches");
            
            // Create project object
            Projet projet = new Projet();
            projet.setTitre((String) projetData.get("titre"));
            projet.setDescription((String) projetData.get("description"));
            projet.setDateDebut(LocalDate.parse((String) projetData.get("dateDebut")));
            projet.setDeadline(LocalDate.parse((String) projetData.get("deadline")));
            
            // Create the project with tasks
            Projet savedProjet = projetService.createProjet(projet, tachesList);
            
            return ResponseEntity.ok(Map.of(
                "message", "Projet créé avec succès",
                "projet", savedProjet
            ));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("error", "Erreur lors de la création du projet: " + e.getMessage()));
        }
    }
    
    // Update an existing project
    @PutMapping("/api/projets/{id}/update")
    @ResponseBody
    public ResponseEntity<?> updateProject(@PathVariable Long id, @RequestBody Projet projetDetails) {
        try {
            Projet updatedProjet = projetService.updateProjet(id, projetDetails);
            return ResponseEntity.ok(Map.of(
                "message", "Projet modifié avec succès",
                "projet", updatedProjet
            ));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("error", "Erreur lors de la modification du projet"));
        }
    }
    
    // Delete a project and all its tasks
    @DeleteMapping("/api/projets/{id}/delete")
    @ResponseBody
    public ResponseEntity<?> deleteProject(@PathVariable Long id) {
        try {
            projetService.deleteProjet(id);
            return ResponseEntity.ok()
                .body(Map.of("message", "Projet supprimé avec succès"));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("error", "Erreur lors de la suppression du projet"));
        }
    }
    // Create a new task for a project
    @PostMapping("/api/projets/{projetId}/taches/create")
    @ResponseBody
    public ResponseEntity<?> createTask(@PathVariable Long projetId, @RequestBody Map<String, Object> tacheData) {
        try {
            // Get the project
            Projet projet = projetService.getProjetById(projetId);
            
            // Create the task
            Tache tache = new Tache();
            tache.setNom((String) tacheData.get("nom"));
            tache.setDuree(Double.parseDouble(tacheData.get("duree").toString()));
            tache.setPriorite(Integer.parseInt(tacheData.get("priorite").toString()));
            tache.setEtat(EtatTache.A_FAIRE);
            tache.setProjet(projet);
            
            Tache savedTache = tacheService.createTache(tache);
            
            return ResponseEntity.ok(Map.of(
                "message", "Tâche créée avec succès",
                "tache", savedTache
            ));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("error", "Erreur lors de la création de la tâche: " + e.getMessage()));
        }
    }
    
   
}