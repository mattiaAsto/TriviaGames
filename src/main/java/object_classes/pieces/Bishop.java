package object_classes.pieces;

import object_classes.Board;
import object_classes.Piece;

import java.util.ArrayList;


/**
 * Bishop: managing the bishop's possible moves
 */
public class Bishop extends Piece {

    public Bishop(Piece[][] board, String color, int[] position) {
        super(board, color, position, 300);
    }

    /**
     * static and  protected methode  so that it can be used by the queen.
     *
     * @param board : 8×8 array containing all the pieces on the chessboard
     * @param piece : contains piece : color, position ...
     * @return : return an Arraylist with the possibilities move of the piece
     */
    protected static ArrayList<int[]> possibilitiesBishop(Piece[][] board, Piece piece) {
        ArrayList<int[]> BishopPossibilities = new ArrayList<>();
        int r = piece.position[0];
        int c = piece.position[1];

        // Top-right diagonal (i--, j++)
        for (int i = r - 1, j = c + 1; i >= 0 && j < 8; i--, j++) {
            if (board[i][j] == null) {
                BishopPossibilities.add(new int[]{i, j});
            } else {
                if (!board[i][j].color.equals(piece.color)) {
                    BishopPossibilities.add(new int[]{i, j});
                }
                break;
            }
        }

        // Top-left diagonal (i--, j--)
        for (int i = r - 1, j = c - 1; i >= 0 && j >= 0; i--, j--) {
            if (board[i][j] == null) {
                BishopPossibilities.add(new int[]{i, j});
            } else {
                if (!board[i][j].color.equals(piece.color)) {
                    BishopPossibilities.add(new int[]{i, j});
                }
                break;
            }
        }

        // Bottom-right diagonal (i++, j++)
        for (int i = r + 1, j = c + 1; i < 8 && j < 8; i++, j++) {
            if (board[i][j] == null) {
                BishopPossibilities.add(new int[]{i, j});
            } else {
                if (!board[i][j].color.equals(piece.color)) {
                    BishopPossibilities.add(new int[]{i, j});
                }
                break;
            }
        }

        //  Bottom-left diagonal(i++, j--)
        for (int i = r + 1, j = c - 1; i < 8 && j >= 0; i++, j--) {
            if (board[i][j] == null) {
                BishopPossibilities.add(new int[]{i, j});
            } else {
                if (!board[i][j].color.equals(piece.color)) {
                    BishopPossibilities.add(new int[]{i, j});
                }
                break;
            }
        }

        return BishopPossibilities;
    }

    /**
     * checkPossibilities function is used to find all possible moves for the Bishop
     */
    @Override
    public void checkPossibilities(Board board, boolean legalCheck) {
        this.possibilities.clear();

        this.possibilities.addAll(possibilitiesBishop(board.boardPiecesPositions, this));

        // legalCheck allows you to test a chess move
        if (legalCheck) {
            this.possibilities = legalMove(this.possibilities, board, this);
        }
    }
}