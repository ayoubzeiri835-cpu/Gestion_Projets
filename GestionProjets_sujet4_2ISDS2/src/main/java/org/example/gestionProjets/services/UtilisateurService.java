package org.example.gestionProjets.services;

import org.example.gestionProjets.entities.Competence;
import org.example.gestionProjets.entities.Membre;
import org.example.gestionProjets.entities.Utilisateur;
import org.example.gestionProjets.repositories.*;
import com.google.common.base.Preconditions;

import jakarta.transaction.Transactional;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
public class UtilisateurService implements UserDetailsService {
    
    private final UtilisateurRepository utilisateurRepository;
    private final CompetanceRepository competanceRepository;
    private final MembreRepository membreRepository;

    public UtilisateurService(UtilisateurRepository utilisateurRepo,CompetanceRepository competanceRepository,MembreRepository membreRepository) {
        utilisateurRepository = utilisateurRepo;
        this.competanceRepository=competanceRepository;
        this.membreRepository=membreRepository;
    }
    public boolean emailExists(String email) {
        return utilisateurRepository.existsByEmail(email);
    }
@Override
public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {

    System.out.println("=== CHARGEMENT UTILISATEUR : " + username + " ===");

    Optional<Utilisateur> utilisateurOpt = utilisateurRepository.findByEmail(username);

    // Vérification avec Preconditions
    Preconditions.checkArgument(
            utilisateurOpt.isPresent(),
            "Email ou mot de passe incorrect"
    );

    Utilisateur user = utilisateurOpt.get();

    // Création des autorités selon le rôle
    List<GrantedAuthority> authorities = new ArrayList<>();

    if (user.getRole() == 0) {
        authorities.add(new SimpleGrantedAuthority("ROLE_CHEF"));
        System.out.println("Autorité ajoutée : ROLE_CHEF");
    } else if (user.getRole() == 1) {
        authorities.add(new SimpleGrantedAuthority("ROLE_MEMBRE"));
        System.out.println("Autorité ajoutée : ROLE_MEMBRE");
    }

    // Vérification de l'état du compte
    boolean enabled = user.getEtat() != null ? user.getEtat() : true;

    Preconditions.checkArgument(enabled, "Compte désactivé");

    System.out.println("=== FIN CHARGEMENT UTILISATEUR ===\n");

    return new User(
            user.getEmail(),
            user.getPassword(),
            enabled,        // enabled
            true,           // accountNonExpired
            true,           // credentialsNonExpired
            true,           // accountNonLocked
            authorities
    );
}

    public Optional<Utilisateur> findOneByEmail(String email) {
        System.out.println("Recherche utilisateur par email: " + email);
        Optional<Utilisateur> result = utilisateurRepository.findByEmail(email);
        System.out.println("Résultat trouvé: " + result.isPresent());
        return result;
    }
    public List<Utilisateur> findAllMembres() {

        List<Utilisateur> membres = utilisateurRepository.findByRole(1);

        return membres;
    }
    public long getNombreMembres() {
        long count = utilisateurRepository.countByRole(1);
        System.out.println("Nombre total des membres: " + count);
        return count;
    }
    public long getNombreCompetences() {
        return competanceRepository.count();
    }
    public List<Competence> getListCompetences() {
        return competanceRepository.findAll();
    }
    public List<Competence> findCompetencesByIds(List<Long> ids) {
        return competanceRepository.findAllById(ids);
    }
    public long getNombreMembresActifs() {
        System.out.println("Calcul du nombre des membres actifs (role = 1, etat = true)");
        long count = utilisateurRepository.countByRoleAndEtat(1, true);
        System.out.println("Nombre des membres actifs: " + count);
        return count;
    }
    @Transactional
    public void toggleActivation(Long id) {

        Utilisateur utilisateur = utilisateurRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Utilisateur introuvable"));

        if (Boolean.TRUE.equals(utilisateur.getEtat())) {
            utilisateur.setEtat(false);
            
        } else {
            utilisateur.setEtat(true);
            
        }

        utilisateurRepository.save(utilisateur);
    }


    // AJOUT: Méthode pour ajouter un membre (avec héritage JOINED)
    @Transactional
    public Membre addMembre(Membre membre) {
        System.out.println("=== AJOUT D'UN NOUVEAU MEMBRE (héritage JOINED) ===");
        System.out.println("Email: " + membre.getEmail());
        System.out.println("Nom: " + membre.getNom());
        System.out.println("Prénom: " + membre.getPrenom());
        System.out.println("Disponibilité: " + membre.getDisponibilite());
        
        // Vérifier si l'email existe déjà
        if (utilisateurRepository.findByEmail(membre.getEmail()).isPresent()) {
            throw new IllegalArgumentException("Cet email est déjà utilisé");
        }
        
        // Définir le rôle comme membre (1)
        membre.setRole(1);
        
        // Si l'état n'est pas défini, le mettre à true par défaut
        if (membre.getEtat() == null) {
            membre.setEtat(true);
            System.out.println("État défini à true par défaut");
        }
        
        // Initialiser la charge actuelle à 0 si null
        if (membre.getChargeActuelle() == null) {
            membre.setChargeActuelle(8.0);
            System.out.println("Charge actuelle initialisée à 0");
        }
        
        // Initialiser la disponibilité à 40h si null
        if (membre.getDisponibilite() == null) {
            membre.setDisponibilite(40.0);
            System.out.println("Disponibilité initialisée à 40h");
        }
        
        // IMPORTANT: Avec l'héritage JOINED, sauvegarder un Membre
        // va automatiquement créer les enregistrements dans:
        // 1. La table utilisateur (avec l'ID généré)
        // 2. La table membre (avec le même ID + disponibilite + chargeActuelle)
        membre.setCompetences(null);
        Membre savedMembre = membreRepository.save(membre);
        System.out.println("Membre créé avec ID: " + savedMembre.getId());
        System.out.println("=== FIN AJOUT MEMBRE ===");
        
        return savedMembre;
    }
    
    // AJOUT: Méthode pour modifier un membre
   @Transactional
public void updateMembre(Long id, Membre updated) {

    Membre existing = membreRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Membre non trouvé"));

    existing.setNom(updated.getNom());
    existing.setPrenom(updated.getPrenom());
    existing.setEmail(updated.getEmail());
    existing.setEtat(updated.getEtat());
    existing.setDisponibilite(updated.getDisponibilite());
    existing.setChargeActuelle(updated.getChargeActuelle());
    existing.setPassword(updated.getPassword());
    existing.setCompetences(updated.getCompetences());

    membreRepository.save(existing);
}

    
    // AJOUT: Méthode pour supprimer un membre
    @Transactional
    public void deleteMembre(Long id) {
        System.out.println("=== SUPPRESSION DU MEMBRE ID: " + id + " ===");
        
        // Vérifier si le membre existe
        if (!membreRepository.existsById(id)) {
            throw new IllegalArgumentException("Membre non trouvé avec l'ID: " + id);
        }
        
        // Avec l'héritage JOINED, supprimer de membreRepository
        // va automatiquement supprimer l'enregistrement correspondant dans utilisateur
        membreRepository.deleteById(id);
        System.out.println("Membre supprimé avec succès");
        System.out.println("=== FIN SUPPRESSION MEMBRE ===");
    }
    
    // AJOUT: Méthode pour trouver un membre par ID
    public Optional<Membre> findMembreById(Long id) {
        return membreRepository.findById(id);
    }
   
}