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

        this.possibilities.addAll(possibilitiesBishop(board, this.color, this.position));
    }

    protected static ArrayList<int[]> possibilitiesBishop(Piece[][] board, String color, int[] position){
        ArrayList<int[]> BishopPossibilities = new ArrayList<>();
        int r = position[0];
        int c = position[1];

        // Diagonale Haut-Droite (i--, j++)
        for (int i = r - 1, j = c + 1; i >= 0 && j < 8; i--, j++) {
            if (board[i][j] == null) {
                BishopPossibilities.add(new int[]{i, j});
            } else {
                if (!board[i][j].color.equals(color)) {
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
                if (!board[i][j].color.equals(color)) {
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
                if (!board[i][j].color.equals(color)) {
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
                if (!board[i][j].color.equals(color)) {
                    BishopPossibilities.add(new int[]{i, j});
                }
                break;
            }
        }

        return BishopPossibilities;
    }
}