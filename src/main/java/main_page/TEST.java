package main_page;

import object_classes.Board;
import object_classes.Piece;
import object_classes.pieces.Rook;

import object_classes.pieces.King;
import object_classes.pieces.Bishop;
import object_classes.pieces.Queen;
import object_classes.pieces.Knight;
import object_classes.pieces.Pawn;

import java.util.ArrayList;

public class TEST {
    public static void main() {

        Board board = new Board();
        printBoard(board.boardPiecesPositions);
        Piece pawn1 = board.getPceFromPosition(6,4);
        Piece pawn2 = board.getPceFromPosition(6,5);


        pawn1.checkPossibilities(board.boardPiecesPositions, true);
        pawn1.move(board, new int[]{5,4});
        pawn2.checkPossibilities(board.boardPiecesPositions, true);
        pawn2.move(board, new int[]{4,5});
        printBoard(board.boardPiecesPositions);





    }

    public static void printBoard(Piece[][] board) {

        System.out.println("   0   1   2   3   4   5   6   7 "); // Coordonnées des colonnes

        for (int i = 0; i < 8; i++) {
            System.out.print(i + " "); // Coordonnée de la ligne à gauche

            for (int j = 0; j < 8; j++) {
                Piece piece = board[i][j];

                if (piece == null) {
                    // Case vide
                    System.out.print("[  ]");
                } else {
                    // 1. On prend la 1ère lettre du nom de la classe (P, K, R, B...)
                    String type = piece.getClass().getSimpleName().substring(0, 1).toUpperCase();

                    // 2. On prend la 1ère lettre de la couleur (w ou b)
                    String color = piece.color.substring(0, 1).toLowerCase();

                    // 3. On affiche la combinaison
                    System.out.print("[" + color + type + "]");
                }
            }
            System.out.println(); // Retour à la ligne pour la ligne suivante
        }
        System.out.println("   -----------------------\n");
    }

}

