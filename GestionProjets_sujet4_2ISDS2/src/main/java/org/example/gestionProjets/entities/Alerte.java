package org.example.gestionProjets.entities;


import java.time.LocalDateTime;

//Classe simple pour représenter les alertes (pas persistée en base)

public class Alerte {
    
    private String type; // "RETARD", "SURCHARGE", "DEADLINE_PROCHE"
    private String message;
    private String niveau; // "CRITIQUE", "WARNING", "INFO"
    private LocalDateTime dateCreation;
    private Long projetId;
    private String projetTitre;
    
    public Alerte() {
        this.dateCreation = LocalDateTime.now();
    }
    
    public Alerte(String type, String message, String niveau, Long projetId, String projetTitre) {
        this.type = type;
        this.message = message;
        this.niveau = niveau;
        this.projetId = projetId;
        this.projetTitre = projetTitre;
        this.dateCreation = LocalDateTime.now();
    }
    
    // Getters et Setters
    public String getType() {
        return type;
    }
    
    public void setType(String type) {
        this.type = type;
    }
    
    public String getMessage() {
        return message;
    }
    
    public void setMessage(String message) {
        this.message = message;
    }
    
    public String getNiveau() {
        return niveau;
    }
    
    public void setNiveau(String niveau) {
        this.niveau = niveau;
    }
    
    public LocalDateTime getDateCreation() {
        return dateCreation;
    }
    
    public void setDateCreation(LocalDateTime dateCreation) {
        this.dateCreation = dateCreation;
    }
    
    public Long getProjetId() {
        return projetId;
    }
    
    public void setProjetId(Long projetId) {
        this.projetId = projetId;
    }
    
    public String getProjetTitre() {
        return projetTitre;
    }
    
    public void setProjetTitre(String projetTitre) {
        this.projetTitre = projetTitre;
    }
}