package object_classes.pieces;

import object_classes.Piece;
import java.util.ArrayList;

public class Bishop extends Piece {

    public Bishop(String color, int[] position){
        super(color, position);
    }

    @Override
    public void checkPossibilities(Piece[][] board) {
        this.possibilities.clear();

        this.possibilities.addAll(possibilitiesBishop(board,this));
    }

    protected static ArrayList<int[]> possibilitiesBishop(Piece[][] board, Piece piece){
        ArrayList<int[]> BishopPossibilities = new ArrayList<>();
        int r = piece.position[0];
        int c = piece.position[1];

        // Diagonale Haut-Droite (i--, j++)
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

        // Diagonale Haut-Gauche (i--, j--)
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

        // Diagonale Bas-Droite (i++, j++)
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

        // Diagonale Bas-Gauche (i++, j--)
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
        BishopPossibilities = legalMove(BishopPossibilities,board,piece);
        return BishopPossibilities;
    }
}