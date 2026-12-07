package org.example.gestionProjets.entities;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonManagedReference;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

@Entity
@Table(name = "projet")

public class Projet {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private String titre;
    private String description;
    private LocalDate dateDebut;
    private LocalDate deadline;
    
    @ManyToOne
    @JoinColumn(name = "chef_projet_id")
    @JsonIgnoreProperties({"projets"}) // Évite la boucle
    private ChefDeProjet chefDeProjet;
    
    
    @OneToMany(mappedBy = "projet", fetch = FetchType.LAZY)
    @JsonManagedReference // Gère la relation parent
    private Set<Tache> taches = new HashSet<>();
    
    public Projet() {}
    
    public Projet(String titre, String description, LocalDate dateDebut, LocalDate deadline) {
        this.titre = titre;
        this.description = description;
        this.dateDebut = dateDebut;
        this.deadline = deadline;
    }
    
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getTitre() {
        return titre;
    }
    
    public void setTitre(String titre) {
        this.titre = titre;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public LocalDate getDateDebut() {
        return dateDebut;
    }
    
    public void setDateDebut(LocalDate dateDebut) {
        this.dateDebut = dateDebut;
    }
    
    public LocalDate getDeadline() {
        return deadline;
    }
    
    public void setDeadline(LocalDate deadline) {
        this.deadline = deadline;
    }
    
    public ChefDeProjet getChefDeProjet() {
        return chefDeProjet;
    }
    
    public void setChefDeProjet(ChefDeProjet chefDeProjet) {
        this.chefDeProjet = chefDeProjet;
    }
    
    public Set<Tache> getTaches() {
        return taches;
    }
    
    public void setTaches(Set<Tache> taches) {
        this.taches = taches;
    }
}
