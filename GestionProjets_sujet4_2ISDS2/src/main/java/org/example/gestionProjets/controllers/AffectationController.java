package org.example.gestionProjets.controllers;



import org.example.gestionProjets.entities.Membre;

import org.example.gestionProjets.entities.Tache;

import org.example.gestionProjets.services.AffectationService;

import org.example.gestionProjets.services.MembreService;

import org.example.gestionProjets.services.TacheService;

import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.http.HttpStatus;

import org.springframework.http.ResponseEntity;

import org.springframework.stereotype.Controller;

import org.springframework.web.bind.annotation.*;



import java.util.HashMap;

import java.util.List;

import java.util.Map;



@Controller

@RequestMapping("/affectations")

public class AffectationController {



    @Autowired

    private AffectationService affectationService;



    @Autowired

    private MembreService membreService;



    @Autowired

    private TacheService tacheService;



    @GetMapping("/membres-disponibles/{tacheId}")

    @ResponseBody

    public ResponseEntity<?> getMembresDisponibles(@PathVariable Long tacheId) {

        try {

            Tache tache = tacheService.findById(tacheId);

            if (tache == null) {

                return ResponseEntity.badRequest()

                    .body(createErrorResponse("Tâche introuvable"));

            }



            List<Membre> membres = membreService.getMembresDisponiblesPourTache(tacheId);

            

            Map<String, Object> response = new HashMap<>();

            response.put("status", "success");

            response.put("tache", createTacheInfo(tache));

            response.put("membres", membres);

            

            return ResponseEntity.ok(response);

            

        } catch (Exception e) {

            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)

                .body(createErrorResponse("Erreur lors du chargement: " + e.getMessage()));

        }

    }



    @PostMapping("/affecter")

    @ResponseBody

    public ResponseEntity<?> affecterMembre(

            @RequestParam Long membreId,

            @RequestParam Long tacheId) {

        try {

            affectationService.affecterMembreATache(membreId, tacheId);

            

            Map<String, String> response = new HashMap<>();

            response.put("status", "success");

            response.put("message", "Tâche affectée avec succès !");

            

            return ResponseEntity.ok(response);

            

        } catch (IllegalStateException | IllegalArgumentException e) {

            return ResponseEntity.badRequest()

                .body(createErrorResponse(e.getMessage()));

                

        } catch (Exception e) {

            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)

                .body(createErrorResponse("Erreur: " + e.getMessage()));

        }

    }



    private Map<String, String> createErrorResponse(String message) {

        Map<String, String> error = new HashMap<>();

        error.put("status", "error");

        error.put("message", message);

        return error;

    }



    private Map<String, Object> createTacheInfo(Tache tache) {

        Map<String, Object> info = new HashMap<>();

        info.put("id", tache.getId());

        info.put("nom", tache.getNom());

        info.put("duree", tache.getDuree());

        info.put("priorite", tache.getPriorite());

        info.put("competencesRequises", tache.getCompetencesRequises());

        info.put("projet", tache.getProjet().getTitre());

        return info;

    }
    @PostMapping("/repartition-auto/{projectId}")
    @ResponseBody
    public ResponseEntity<?> affectationAutomatique(@PathVariable Long projectId) {
        try {
            int nbAffectations = affectationService.repartitionAutomatique(projectId);
          
            return ResponseEntity.ok(Map.of(
                "message", "Affectation automatique réussie",
                "nbAffectations", nbAffectations
            ));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("error", e.getMessage()));
        }
    }

}