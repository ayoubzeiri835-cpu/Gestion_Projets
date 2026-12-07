package org.example.gestionProjets.controllers;

import java.util.Optional;

import org.example.gestionProjets.config.JwtUtils;
import org.example.gestionProjets.entities.Utilisateur;
import org.example.gestionProjets.services.UtilisateurService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Controller
public class AuthRessource {

    @Autowired
    private UtilisateurService utilisateurService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtUtils jwtUtils; // Ajoutez cette injection

    // Page login
    @GetMapping("/login")
    public String showLoginPage(@RequestParam(value = "error", required = false) String error,
                               @RequestParam(value = "logout", required = false) String logout,
                               Model model) {
        
        if (error != null) {
            if ("role".equals(error)) {
                model.addAttribute("error", "Rôle utilisateur non valide");
            } else {
                model.addAttribute("error", "Erreur d'authentification");
            }
        }
        
        if (logout != null) {
            model.addAttribute("message", "Vous avez été déconnecté avec succès");
        }
        
        return "login";
    }

    @PostMapping("/login/traitement")
    public String login(@RequestParam String email,
                    @RequestParam String password,
                    Model model,
                    HttpServletRequest request,
                    HttpServletResponse response) {

    try {
        System.out.println("=== DEBUG CONNEXION ===");
        System.out.println("Email reçu: '" + email + "'");
        System.out.println("Password reçu: '" + password + "'");
        
        // Vérifiez d'abord si l'utilisateur existe
        Optional<Utilisateur> userOpt = utilisateurService.findOneByEmail(email);
        if (userOpt.isEmpty()) {
            System.out.println("❌ ERREUR: Utilisateur non trouvé dans findOneByEmail");
            model.addAttribute("error", "Email non enregistré");
            model.addAttribute("email", email);
            return "login";
        }
        
        Utilisateur user = userOpt.get();
        System.out.println("✅ Utilisateur trouvé: " + user.getEmail());
        System.out.println("État: " + user.getEtat());
        System.out.println("Rôle: " + user.getRole());
        System.out.println("Password DB (début): " + 
            (user.getPassword() != null && user.getPassword().length() > 20 
                ? user.getPassword().substring(0, 20) + "..." 
                : user.getPassword()));
        
        // Test manuel du mot de passe
        boolean passwordMatch = passwordEncoder.matches(password, user.getPassword());
        System.out.println("Password match (manuel): " + passwordMatch);
        
        if (!passwordMatch) {
            System.out.println("❌ MOT DE PASSE INCORRECT");
            System.out.println("Password fourni: " + password);
            System.out.println("Password DB hash: " + user.getPassword());
        }
        
        // 1. Authentification Spring Security
        System.out.println("Tentative d'authentification Spring...");
        Authentication authentication = authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(email, password)
        );
        
        System.out.println("✅ Authentification Spring réussie!");
        System.out.println("Principal: " + authentication.getPrincipal());
        System.out.println("Authorities: " + authentication.getAuthorities());
        System.out.println("Authenticated: " + authentication.isAuthenticated());

        SecurityContextHolder.getContext().setAuthentication(authentication);

        // 2. Récupération de l'utilisateur complet depuis la DB
        user = utilisateurService.findOneByEmail(email)
            .orElseThrow(() -> new RuntimeException("Utilisateur introuvable"));

        // 3. Vérification du rôle
        Integer role = user.getRole();
        if (role == null) {
            model.addAttribute("error", "Rôle non attribué");
            return "login";
        }

        // 4. Génération du token JWT
     // ... dans votre méthode login ...
     // 4. Génération du token JWT
     UserDetails userDetails = (UserDetails) authentication.getPrincipal();
     String token = jwtUtils.generateToken(userDetails);

     // AFFICHAGE SÉCURISÉ (pas de substring si token trop court)
     System.out.println("Token généré - Longueur: " + token.length());

     if (token != null && token.length() >= 20) {
         System.out.println("Token (début): " + token.substring(0, 20) + "...");
     } else {
         System.out.println("Token complet: " + token);
     }
     // ...

        // 5. Stocker le token dans un cookie HTTP
        Cookie jwtCookie = new Cookie("jwtToken", token);
        jwtCookie.setHttpOnly(true);
        jwtCookie.setSecure(request.isSecure());
        jwtCookie.setPath("/");
        jwtCookie.setMaxAge(24 * 60 * 60);
        response.addCookie(jwtCookie);
        
        request.getSession().setAttribute("jwtToken", token);
        // 6. Redirection basée sur le rôle
        switch (role) {
            case 0:
                return "redirect:/dashboard";
            case 1:
                return "redirect:/timeline";
            default:
                model.addAttribute("error", "Rôle non pris en charge: " + role);
                return "login";
        }

    } catch (BadCredentialsException e) {
        System.err.println("❌ BadCredentialsException attrapée!");
        System.err.println("Message: " + e.getMessage());
        e.printStackTrace();
        
        model.addAttribute("error", "Email ou mot de passe incorrect");
        model.addAttribute("email", email);
        return "login";
        
    } catch (Exception e) {
        System.err.println("❌ Erreur générale: " + e.getClass().getName());
        System.err.println("Message: " + e.getMessage());
        e.printStackTrace();
        
        model.addAttribute("error", "Erreur technique: " + e.getMessage());
        return "login";
    }
}

    // Ajoutez cette méthode pour la déconnexion
    @GetMapping("/logout")
    public String logout(HttpServletRequest request, HttpServletResponse response) {
        // Invalider la session
        request.getSession().invalidate();
        
        // Supprimer le cookie JWT
        Cookie jwtCookie = new Cookie("jwtToken", null);
        jwtCookie.setHttpOnly(true);
        jwtCookie.setSecure(request.isSecure());
        jwtCookie.setPath("/");
        jwtCookie.setMaxAge(0); // Expire immédiatement
        
        response.addCookie(jwtCookie);
        
        // Déconnecter de Spring Security
        SecurityContextHolder.clearContext();
        
        return "redirect:/login";
    }

    
   
}