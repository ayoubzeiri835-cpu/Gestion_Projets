package org.example.gestionProjets.controllers;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.example.gestionProjets.entities.*;
import org.example.gestionProjets.repositories.CompetanceRepository;
import org.example.gestionProjets.services.UtilisateurService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.*;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.validation.Valid;
@RequestMapping("/membre")
@Controller
public class UtilisateurController {
	@Autowired
    private UtilisateurService utilisateurService;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private  CompetanceRepository competanceRepository;

  /*  @GetMapping()
    public String PageListUtilisateur(Model model, Authentication authentication) {
        List<Utilisateur> membres = utilisateurService.findAllMembres();
        
        
        if (authentication != null) {
            UserDetails userDetails = (UserDetails) authentication.getPrincipal();
            String email = userDetails.getUsername();
            
            // Récupérer l'utilisateur depuis la base
            Utilisateur user = utilisateurService.findOneByEmail(email).orElse(null);
            Long membreConnecteId =user.getId();
            
            model.addAttribute("userId", membreConnecteId);
            model.addAttribute("userNom", user.getPrenom() + " " + user.getNom());
            model.addAttribute("userRole", user.getRole());
            model.addAttribute("userAvatar", "https://ui-avatars.com/api/?name=" + user.getPrenom() + "+" + user.getNom() + "&background=6366f1&color=fff");
        }
            
        model.addAttribute("membres", membres);
        model.addAttribute("nombreMembres", utilisateurService.getNombreMembres());
        model.addAttribute("nombreMembresActifs", utilisateurService.getNombreMembresActifs());
        model.addAttribute("nombreCompetence", utilisateurService.getNombreCompetences());

        return "membres";
    }*/
    @GetMapping()
    public String PageListUtilisateur(Model model, Authentication authentication) {
        List<Utilisateur> membres = utilisateurService.findAllMembres();
        
        if (authentication != null) {
            UserDetails userDetails = (UserDetails) authentication.getPrincipal();
            String email = userDetails.getUsername();
            
            // Récupérer l'utilisateur depuis la base
            Utilisateur user = utilisateurService.findOneByEmail(email).orElse(null);
            Long membreConnecteId = user.getId();
            
            model.addAttribute("userId", membreConnecteId);
            model.addAttribute("userNom", user.getPrenom() + " " + user.getNom());
            model.addAttribute("userRole", user.getRole());
            model.addAttribute("userAvatar", "https://ui-avatars.com/api/?name=" + user.getPrenom() + "+" + user.getNom() + "&background=6366f1&color=fff");
        }
            
        model.addAttribute("membres", membres);
        model.addAttribute("nombreMembres", utilisateurService.getNombreMembres());
        model.addAttribute("nombreMembresActifs", utilisateurService.getNombreMembresActifs());
        model.addAttribute("nombreCompetence", utilisateurService.getNombreCompetences());

        return "membres"; // Ceci retourne membres.html
    }
    
    
    // Page ajouter membre 
    @GetMapping("/create")
    public String registerPage(Model model, Authentication authentication) {
        if (authentication != null) {
            UserDetails userDetails = (UserDetails) authentication.getPrincipal();
            String email = userDetails.getUsername();
            
            // Récupérer l'utilisateur depuis la base
            Utilisateur user = utilisateurService.findOneByEmail(email).orElse(null);
            Long membreConnecteId =user.getId();
            
            model.addAttribute("userId", membreConnecteId);
            model.addAttribute("userNom", user.getPrenom() + " " + user.getNom());
            model.addAttribute("userRole", user.getRole());
            model.addAttribute("userAvatar", "https://ui-avatars.com/api/?name=" + user.getPrenom() + "+" + user.getNom() + "&background=6366f1&color=fff");
        }
        
        // CHANGER: user -> membre et competances -> competences
        Membre membre=new Membre();
        membre.setChargeActuelle(0.0);
        model.addAttribute("membre", membre);
        model.addAttribute("competences", utilisateurService.getListCompetences());
        return "createMembre";
    }
    
 @PostMapping("/create/traitement")
public String ajouterMembre(
        @Valid @ModelAttribute("membre") Membre membre,
        BindingResult bindingResult,  // IMPORTANT: Ajouter BindingResult
        @RequestParam(value = "competenceIds", required = false) List<Long> competenceIds,
        RedirectAttributes redirectAttributes,
        Model model) {
    
    System.out.println("=== DEBUT AJOUT MEMBRE ===");
    System.out.println("Email: " + membre.getEmail());
    System.out.println("Nom: " + membre.getNom());
    System.out.println("Prénom: " + membre.getPrenom());
    // Validation supplémentaire du mot de passe
    if (membre.getPassword() != null) {
        if (membre.getPassword().length() < 8) {
            bindingResult.rejectValue("password", "error.membre", 
                "Le mot de passe doit contenir au moins 8 caractères");
        }
        
        // Vérification de la complexité (optionnel)
        if (!membre.getPassword().matches(".*[A-Z].*")) {
            bindingResult.rejectValue("password", "error.membre", 
                "Le mot de passe doit contenir au moins une lettre majuscule");
        }
        if (!membre.getPassword().matches(".*[a-z].*")) {
            bindingResult.rejectValue("password", "error.membre", 
                "Le mot de passe doit contenir au moins une lettre minuscule");
        }
        if (!membre.getPassword().matches(".*\\d.*")) {
            bindingResult.rejectValue("password", "error.membre", 
                "Le mot de passe doit contenir au moins un chiffre");
        }
    }
    
    // Vérifier les erreurs de validation
    if (bindingResult.hasErrors()) {
        model.addAttribute("competences", utilisateurService.getListCompetences());
        return "createMembre";
    }
    // Vérifier les erreurs de validation
    if (bindingResult.hasErrors()) {
        System.out.println("Erreurs de validation détectées:");
        bindingResult.getAllErrors().forEach(error -> 
            System.out.println(" - " + error.getDefaultMessage())
        );
        
        // Recharger les compétences pour le formulaire
        model.addAttribute("competences", utilisateurService.getListCompetences());
        return "createMembre";
    }
    
    // Validation personnalisée: vérifier si l'email existe déjà
    if (utilisateurService.emailExists(membre.getEmail())) {
        bindingResult.rejectValue("email", "error.membre", 
            "Un membre avec cet email existe déjà");
        model.addAttribute("competences", utilisateurService.getListCompetences());
        return "createMembre";
    }
    
    // Vérifier si au moins une compétence est sélectionnée
    if (competenceIds == null || competenceIds.isEmpty()) {
        model.addAttribute("error", "Veuillez sélectionner au moins une compétence");
        model.addAttribute("competences", utilisateurService.getListCompetences());
        return "createMembre";
    }
    
    try {
        // Encoder le mot de passe
        if (membre.getPassword() != null && !membre.getPassword().isEmpty()) {
            membre.setPassword(passwordEncoder.encode(membre.getPassword()));
        } else {
            model.addAttribute("error", "Le mot de passe est requis");
            model.addAttribute("competences", utilisateurService.getListCompetences());
            return "createMembre";
        }
        
        // Définir le rôle comme membre
        membre.setRole(1);
        
        // Initialiser la charge actuelle si null
        if (membre.getChargeActuelle() == null) {
            membre.setChargeActuelle(0.0);
        }
        
        // Initialiser l'état si null
        if (membre.getEtat() == null) {
            membre.setEtat(true);
        }
        
        // Gérer les compétences
        
        Set<Competence> competencesSet =
                new HashSet<>(utilisateurService.findCompetencesByIds(competenceIds));

        membre.setCompetences(competencesSet);

        System.out.println("Nombre de compétences associées: " + competencesSet.size());
        
        // Sauvegarder le membre
        Membre savedMembre = utilisateurService.addMembre(membre);
        System.out.println("Membre sauvegardé avec ID: " + savedMembre.getId());
        
        redirectAttributes.addFlashAttribute("success", 
            "Le membre " + membre.getPrenom() + " " + membre.getNom() + " a été ajouté avec succès !");
        return "redirect:/membre";
        
    } catch (Exception e) {
        System.err.println("Erreur inattendue: " + e.getMessage());
        e.printStackTrace();
        model.addAttribute("error", 
            "Une erreur est survenue lors de l'ajout du membre: " + e.getMessage());
        model.addAttribute("competences", utilisateurService.getListCompetences());
        return "createMembre";
    }
}
    //  Récupérer les données d'un membre pour l'édition 
    @GetMapping("/modifier/{id}")
    public String getMembre(@PathVariable Long id, Model model, Authentication authentication) {

    	   if (authentication != null) {
               UserDetails userDetails = (UserDetails) authentication.getPrincipal();
               String email = userDetails.getUsername();
               
               // Récupérer l'utilisateur depuis la base
               Utilisateur user = utilisateurService.findOneByEmail(email).orElse(null);
               Long membreConnecteId =user.getId();
               
               model.addAttribute("userId", membreConnecteId);
               model.addAttribute("userNom", user.getPrenom() + " " + user.getNom());
               model.addAttribute("userRole", user.getRole());
               model.addAttribute("userAvatar", "https://ui-avatars.com/api/?name=" + user.getPrenom() + "+" + user.getNom() + "&background=6366f1&color=fff");
           }
    	   
        Membre membre = utilisateurService.findMembreById(id)
                .orElseThrow(() -> new IllegalArgumentException("Membre non trouvé"));

        model.addAttribute("membre", membre);
        model.addAttribute("competences", utilisateurService.getListCompetences());

        return "modifierMembre";
    }
        
        // Traitement de modification d'un membre (POST)
      @PostMapping("/modifier/traitement/{id}")
public String modifierMembre(
        @PathVariable Long id,
        @ModelAttribute Membre membre,
        @RequestParam(required = false) List<Long> competenceIds,
        RedirectAttributes redirectAttributes) {

    try {
        Membre existingMembre = utilisateurService.findMembreById(id)
                .orElseThrow(() -> new IllegalArgumentException("Membre non trouvé"));

        // Gestion du mot de passe
        if (membre.getPassword() != null && !membre.getPassword().isEmpty()) {
            membre.setPassword(passwordEncoder.encode(membre.getPassword()));
        } else {
            membre.setPassword(existingMembre.getPassword());
        }

        // Rôle inchangé
        membre.setRole(1);

        // Gestion des compétences
     
        if (competenceIds != null) {
            Set<Competence> competences =
                    new HashSet<>(competanceRepository.findAllById(competenceIds));
            membre.setCompetences(competences);
        } else {
            membre.setCompetences(new HashSet<>());
        }

        utilisateurService.updateMembre(id, membre);

        redirectAttributes.addFlashAttribute("success", "Membre modifié avec succès");
        return "redirect:/membre";

    } catch (Exception e) {
        redirectAttributes.addFlashAttribute("error", e.getMessage());
        return "redirect:/membre";
    }
    
   
       
}

      @PostMapping("toggle/{id}")
      public String toggleActivation(@PathVariable Long id) {
          utilisateurService.toggleActivation(id);
          return "redirect:/membre";
      }
     
        
      
        
   

    }


