package org.example.gestionProjets.entities;

import java.time.LocalDate;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "affectation")

public class Affectation {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private LocalDate dateAffectation;
    
    @ManyToOne
    @JoinColumn(name = "membre_id")
    @JsonIgnoreProperties({"affectations"})
    private Membre membre;
    
    @OneToOne
    @JoinColumn(name = "tache_id", unique = true, nullable = false)
    @JsonBackReference
    private Tache tache;
    
    public Affectation() {}
    
    public Affectation(LocalDate dateAffectation, Membre membre, Tache tache) {
        this.dateAffectation = dateAffectation;
        this.membre = membre;
        this.tache = tache;
    }
    
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public LocalDate getDateAffectation() {
        return dateAffectation;
    }
    
    public void setDateAffectation(LocalDate dateAffectation) {
        this.dateAffectation = dateAffectation;
    }
    
    public Membre getMembre() {
        return membre;
    }
    
    public void setMembre(Membre membre) {
        this.membre = membre;
    }
    
    public Tache getTache() {
        return tache;
    }
    
    public void setTache(Tache tache) {
        this.tache = tache;
    }
}