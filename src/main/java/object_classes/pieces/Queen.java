package object_classes.pieces;

import object_classes.Board;
import object_classes.Piece;

/**
 * Queen: managing the queen's possible moves
 */
public class Queen extends Piece {

    public Queen(Piece[][] board, String color, int[] position) {
        super(board, color, position, 800);
    }

    /**
     * checkPossibilities function is used to find all possible moves for the pawn
     *
     * @param board       : 8×8 array containing all the pieces on the chessboard;
     * @param legalCheck: legalCheck allows you to test a chess move
     */
    public void checkPossibilities(Board board, boolean legalCheck) {
        this.possibilities.clear();

        this.possibilities.addAll(Bishop.possibilitiesBishop(board.boardPiecesPositions, this));
        this.possibilities.addAll(Rook.possibilitiesRook(board.boardPiecesPositions, this));

        if (legalCheck) {
            this.possibilities = legalMove(this.possibilities, board, this);
        }
    }
}

