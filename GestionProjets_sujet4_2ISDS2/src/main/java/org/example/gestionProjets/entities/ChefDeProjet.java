package org.example.gestionProjets.entities;

import java.util.HashSet;
import java.util.Set;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

@Entity
@Table(name = "chefDeProjet")

public class ChefDeProjet extends Utilisateur {
    
    @OneToMany(mappedBy = "chefDeProjet")
    @JsonIgnore
    private Set<Projet> projets = new HashSet<>();
    
    public ChefDeProjet() {
        super();
    }
    
    public ChefDeProjet(String nom, String prenom, String email, String motDePasse) {
        super(nom, prenom, email, motDePasse);
    }
    
    public Set<Projet> getProjets() {
        return projets;
    }
    
    public void setProjets(Set<Projet> projets) {
        this.projets = projets;
    }
}