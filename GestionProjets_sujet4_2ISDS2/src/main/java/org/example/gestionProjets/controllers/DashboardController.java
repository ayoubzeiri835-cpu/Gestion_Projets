package org.example.gestionProjets.controllers;


import java.util.List;

import org.example.gestionProjets.entities.Alerte;
import org.example.gestionProjets.entities.Utilisateur;
import org.example.gestionProjets.services.AlerteService;
import org.example.gestionProjets.services.DashboardService;
import org.example.gestionProjets.services.UtilisateurService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/dashboard")
public class DashboardController {
    
    @Autowired
    private DashboardService dashboardService;
    
    @Autowired
    private AlerteService alerteService;
    
    @Autowired
    private UtilisateurService utilisateurService;
    
    @GetMapping
    public String afficherDashboard(Model model, Authentication authentication) {
        // Récupérer l'utilisateur connecté
        Long chefDeProjetId = null;
        
        if (authentication != null) {
            UserDetails userDetails = (UserDetails) authentication.getPrincipal();
            String email = userDetails.getUsername();
            
            // Récupérer l'utilisateur depuis la base
            Utilisateur user = utilisateurService.findOneByEmail(email).orElse(null);
            Long membreConnecteId =user.getId();
            
            if (user != null && user.getRole() == 0) {
               
                chefDeProjetId = user.getId();
            }
          
            
            model.addAttribute("userId", membreConnecteId);
            model.addAttribute("userNom", user.getPrenom() + " " + user.getNom());
            model.addAttribute("userRole", user.getRole());
            model.addAttribute("userAvatar", "https://ui-avatars.com/api/?name=" + user.getPrenom() + "+" + user.getNom() + "&background=6366f1&color=fff");
        }
        
        // Statistiques générales
        model.addAttribute("nombreProjets", dashboardService.getNombreProjets(chefDeProjetId));
        model.addAttribute("nombreMembres", dashboardService.getNombreMembres(chefDeProjetId));
        model.addAttribute("nombreTaches", dashboardService.getNombreTaches(chefDeProjetId));
        model.addAttribute("pourcentageAvancement", 
            String.format("%.1f", dashboardService.getPourcentageAvancement(chefDeProjetId)));
        
        // Statistiques détaillées
        model.addAttribute("statistiquesCharge", dashboardService.getStatistiquesCharge(chefDeProjetId));
        model.addAttribute("statistiquesAvancementProjets", dashboardService.getStatistiquesAvancementProjets(chefDeProjetId));
        model.addAttribute("distributionTaches", dashboardService.getDistributionTachesParEtat(chefDeProjetId));
        
        // Alertes de retards
        List<Alerte> alertes = alerteService.genererAlertesRetards(chefDeProjetId);
        model.addAttribute("alertes", alertes);
        model.addAttribute("nombreAlertes", alertes.size());
        
        // Compter les alertes par niveau
        long alertesCritiques = alertes.stream()
            .filter(a -> "CRITIQUE".equals(a.getNiveau()))
            .count();
        long alertesWarning = alertes.stream()
            .filter(a -> "WARNING".equals(a.getNiveau()))
            .count();
        
        model.addAttribute("alertesCritiques", alertesCritiques);
        model.addAttribute("alertesWarning", alertesWarning);
        
       
        
        return "dashboard";
    }
    
  
}