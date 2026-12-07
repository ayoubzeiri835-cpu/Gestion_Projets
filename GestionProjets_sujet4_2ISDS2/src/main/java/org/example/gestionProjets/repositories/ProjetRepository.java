package org.example.gestionProjets.repositories;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.example.gestionProjets.entities.Membre;
import org.example.gestionProjets.entities.Projet;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface ProjetRepository extends JpaRepository<Projet, Long> {
	@Query("""
	        SELECT DISTINCT p
	        FROM Projet p
	        LEFT JOIN FETCH p.chefDeProjet
	        LEFT JOIN FETCH p.taches t
	        LEFT JOIN FETCH t.affectation a
	        LEFT JOIN FETCH a.membre
	    """)
	List<Projet> findAllWithDetails();
	@Query("""
	        SELECT DISTINCT p
	        FROM Projet p
	        LEFT JOIN FETCH p.chefDeProjet
	        LEFT JOIN FETCH p.taches t
	        LEFT JOIN FETCH t.affectation a
	        LEFT JOIN FETCH a.membre
	        WHERE p.id = :id
	    """)
	Optional<Projet> findByIdWithDetails(Long id);
    @Query("""
            SELECT DISTINCT m
            FROM Projet p
            JOIN p.taches t
            JOIN t.affectation a
            JOIN a.membre m
            WHERE p.id = :projetId
            ORDER BY m.nom
        """)
        List<Membre> findMembresByProjetId(@Param("projetId") Long projetId);
    List<Projet> findByDeadlineBefore(LocalDate date);
    @Query("SELECT DISTINCT p FROM Projet p " +
            "LEFT JOIN FETCH p.taches t " +
            "LEFT JOIN FETCH t.affectation")
     List<Projet> findAllWithTachesAndAffectations();
}
