package org.example.gestionProjets.entities;

import java.util.HashSet;
import java.util.Set;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToMany;

@Entity
public class Competence {
    
  

	@Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
	
    private String nom;
    
    @ManyToMany(mappedBy = "competences")
    @JsonIgnore 
    private Set<Membre> membres = new HashSet<>();
    
    public Competence() {}
    
    public Competence(String nom) {
        this.nom = nom;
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
    
    public Set<Membre> getMembres() {
        return membres;
    }
    
    public void setMembres(Set<Membre> membres) {
        this.membres = membres;
    }
    @Override
  	public String toString() {
  		return nom ;
  	}
}