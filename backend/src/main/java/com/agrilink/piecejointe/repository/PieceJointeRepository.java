
package com.agrilink.piecejointe.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.agrilink.piecejointe.entity.PieceJointe;

public interface PieceJointeRepository extends JpaRepository<PieceJointe, Long> {

	List<PieceJointe> findByDemande_IdDemandeOrderByDateAjoutDesc(Long idDemande);

	Optional<PieceJointe> findByIdPieceJointeAndDemande_IdDemande(Long idPieceJointe, Long idDemande);
}
