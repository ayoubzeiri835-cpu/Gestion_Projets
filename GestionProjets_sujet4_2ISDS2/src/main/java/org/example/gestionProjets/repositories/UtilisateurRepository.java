package org.example.gestionProjets.repositories;

import org.example.gestionProjets.entities.Utilisateur;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
@Repository
public interface UtilisateurRepository extends JpaRepository<Utilisateur,Long> {
    Optional<Utilisateur> findByEmail(String email);
    Optional<Utilisateur> findOneByEmail(String email);
    List<Utilisateur> findByRole(Integer role);
     long countByRole(Integer role);
     long countByRoleAndEtat(Integer role, Boolean etat);
     boolean existsByEmail(String email);
}
