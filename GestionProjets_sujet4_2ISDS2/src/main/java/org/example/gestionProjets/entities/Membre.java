package org.example.gestionProjets.entities;


import java.util.HashSet;
import java.util.Set;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

@Entity
@Table(name = "membre")

public class Membre extends Utilisateur {
    
    private Double disponibilite; // Heures disponibles par semaine
    private Double chargeActuelle; // Heures actuellement assignées
    
    @ManyToMany
    @JoinTable(
        name = "membre_competence",
        joinColumns = @JoinColumn(name = "membre_id"),
        inverseJoinColumns = @JoinColumn(name = "competence_id")
    )
    @JsonIgnore 
    private Set<Competence> competences = new HashSet<>();
    
    @OneToMany(mappedBy = "membre")
    @JsonIgnore
    private Set<Affectation> affectations = new HashSet<>();
    
    public Membre() {
        super();
    }
    
    public Membre(String nom, String prenom, String email, String motDePasse, Double disponibilite) {
        super(nom, prenom, email, motDePasse);
        this.disponibilite = disponibilite;
        this.chargeActuelle = 0.0;
    }
    
    public Double getDisponibilite() {
        return disponibilite;
    }
    
    public void setDisponibilite(Double disponibilite) {
        this.disponibilite = disponibilite;
    }
    
    public Double getChargeActuelle() {
        return chargeActuelle;
    }
    
    public void setChargeActuelle(Double chargeActuelle) {
        this.chargeActuelle = chargeActuelle;
    }
    
    public Set<Competence> getCompetences() {
        return competences;
    }
    
    public void setCompetences(Set<Competence> competences) {
        this.competences = competences;
    }
    
    public Set<Affectation> getAffectations() {
        return affectations;
    }
    
    public void setAffectations(Set<Affectation> affectations) {
        this.affectations = affectations;
    }
}