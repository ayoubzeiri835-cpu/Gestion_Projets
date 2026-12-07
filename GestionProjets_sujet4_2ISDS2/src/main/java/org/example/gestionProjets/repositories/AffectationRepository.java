package org.example.gestionProjets.repositories;

import java.util.List;

import org.example.gestionProjets.entities.Affectation;
import org.example.gestionProjets.entities.Membre;
import org.example.gestionProjets.entities.Tache;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface AffectationRepository extends JpaRepository<Affectation, Long> {
    List<Affectation> findByMembre(Membre membre);
    @Query("""
            SELECT DISTINCT a
            FROM Affectation a
            JOIN FETCH a.tache t
            JOIN FETCH t.projet p
            JOIN FETCH a.membre m
        """)
        List<Affectation> findAllForTimeline();
    @Query("""
       SELECT a.tache
       FROM Affectation a
       WHERE a.membre.id = :membreId
    """)
    List<Tache> findTachesByMembreId(@Param("membreId") Long membreId);
}