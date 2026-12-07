package org.example.gestionProjets.repositories;

import java.util.List;
import java.util.Optional;

import org.example.gestionProjets.entities.EtatTache;
import org.example.gestionProjets.entities.Tache;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface TacheRepository extends JpaRepository<Tache, Long> {
	List<Tache> findByProjetIdAndEtat(Long projetId, EtatTache etat);
    /*@Query("""
            SELECT t FROM Tache t
            LEFT JOIN FETCH t.affectation a
            LEFT JOIN FETCH a.membre
            LEFT JOIN FETCH t.projet
            LEFT JOIN FETCH t.competencesRequises
            WHERE t.id = :id
        """)*/
	@Query("""
		    SELECT t FROM Tache t
		    LEFT JOIN FETCH t.affectation a
		    LEFT JOIN FETCH a.membre
		    LEFT JOIN FETCH t.projet
		    LEFT JOIN FETCH t.competencesRequises
		    WHERE t.id = :id
		""")
        Optional<Tache> findByIdWithDetails(@Param("id") Long id);
	@Query("SELECT t FROM Tache t WHERE t.affectation.membre.id = :membreId ORDER BY t.priorite ASC")
	   List<Tache> findByMembreIdOrderByPrioriteAsc(@Param("membreId") Long membreId);
}