package org.example.gestionProjets.entities;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonManagedReference;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "tache")
public class Tache {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nom;
    private Double duree;
    private Double tempsTravaille = 0.0;
    private Integer priorite;

    @Enumerated(EnumType.STRING) // Stocke les valeurs sous forme de texte (A_FAIRE, EN_COURS, TERMINEE)
    private EtatTache etat;

    @ManyToOne
    @JoinColumn(name = "projet_id")
    @JsonBackReference 
    private Projet projet;

    @OneToOne(mappedBy = "tache", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference
    private Affectation affectation;
    
    @ManyToMany
    @JoinTable(
        name = "tache_competence",
        joinColumns = @JoinColumn(name = "tache_id"),
        inverseJoinColumns = @JoinColumn(name = "competence_id")
    )
    
    private Set<Competence> competencesRequises = new HashSet<>();

    public Tache() {}

    public Tache(String nom, Double duree, Integer priorite, EtatTache etat) {
        this.nom = nom;
        this.duree = duree;
        this.priorite = priorite;
        this.etat = etat;
        this.tempsTravaille = 0.0;
    }

    // getters et setters
    public EtatTache getEtat() {
        return etat;
    }

    public void setEtat(EtatTache etat) {
        this.etat = etat;
    }

    
    public Double getTempsTravaille() {
        return tempsTravaille != null ? tempsTravaille : 0.0;
    }
    
   
    public void setTempsTravaille(Double tempsTravaille) {
        this.tempsTravaille = tempsTravaille != null ? tempsTravaille : 0.0;
    }

	public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getNom() {
        return nom;
    }
    
    public void setNom(String nom) {
        this.nom = nom;
    }
    
    public Double getDuree() {
        return duree;
    }
    
    public void setDuree(Double duree) {
        this.duree = duree;
    }
    
    public Integer getPriorite() {
        return priorite;
    }
    
    public void setPriorite(Integer priorite) {
        this.priorite = priorite;
    }
    

    public Projet getProjet() {
        return projet;
    }
    
    public void setProjet(Projet projet) {
        this.projet = projet;
    }
    
 

	public Affectation getAffectation() {
		return affectation;
	}

	public void setAffectation(Affectation affectation) {
		this.affectation = affectation;
	}

	public Set<Competence> getCompetencesRequises() {
		return competencesRequises;
	}

	public void setCompetencesRequises(Set<Competence> competencesRequises) {
		this.competencesRequises = competencesRequises;
	}
    

	
}