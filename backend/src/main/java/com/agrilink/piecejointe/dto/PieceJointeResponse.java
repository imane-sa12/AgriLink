
package com.agrilink.piecejointe.dto;

import java.time.LocalDateTime;

import com.agrilink.piecejointe.entity.PieceJointe;

public record PieceJointeResponse(Long idPieceJointe, String nomOriginal, String typeMime, Long taille,
		LocalDateTime dateAjout) {

	public static PieceJointeResponse from(PieceJointe piece) {
		return new PieceJointeResponse(piece.getIdPieceJointe(), piece.getNomOriginal(), piece.getTypeMime(),
				piece.getTaille(), piece.getDateAjout());
	}
}
