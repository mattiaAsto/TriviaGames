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

    public static void main(String[] args) {

        Board board = new Board(true);
        printBoard(board.boardPiecesPositions);

        System.out.println("\n==========================================");
        System.out.println(" DÉBUT DE LA PARTIE (5 COUPS) ");
        System.out.println("==========================================");

        // 1. Pion Blanc e4
        playMove(board, 6, 4, 4, 4, "1. Pion Blanc avance (e2 -> e4)");

        // 2. Pion Noir e5
        playMove(board, 1, 4, 3, 4, "2. Pion Noir avance (e7 -> e5)");

        playMove(board, 0, 3, 4, 7, "3. dame attack");
        playMove(board, 7, 6, 5, 5, "3. Cavalier Blanc sort (g1 -> f3)");
        playMove(board, 7, 5, 5, 3, "3. Fou Blanc sort (g1 -> f3)");

        board.boardPiecesPositions[7][4].checkPossibilities(board,true);

        //System.out.println();
        playMove(board, 7, 4, 7, 6, "3. test rook");

        //System.out.println("print king position: "+ board.whiteKingPos[0]+ board.whiteKingPos[1]);


        /*
        // 3. Cavalier Blanc f3
        playMove(board, 7, 6, 5, 5, "3. Cavalier Blanc sort (g1 -> f3)");

        // 4. Cavalier Noir c6
        playMove(board, 0, 1, 2, 2, "4. Cavalier Noir sort (b8 -> c6)");

        // 5. CAPTURE : Le Cavalier Blanc attaque le Pion Noir !
        playMove(board, 5, 5, 3, 4, "5. CAPTURE : Cavalier Blanc mange Pion Noir (f3 -> e5)");


        System.out.println("\n==========================================");
        System.out.println(" ⏪ TEST DU RETOUR EN ARRIÈRE (CTRL+Z) ⏪ ");
        System.out.println("==========================================");

        // On annule le coup n°5
        board.ReturnMove(board);
        board.ReturnMove(board);
        board.ReturnMove(board);
        board.ReturnMove(board);

         */

        // On affiche le plateau pour vérifier la magie
        //printBoard(board.boardPiecesPositions);





    }
    public static void playMove(Board board, int startY, int startX, int endY, int endX, String desc) {
        System.out.println("\n=== " + desc + " ===");

        Piece piece = board.getPceFromPosition(startY, startX);

        if (piece == null) {
            System.out.println("⚠️ ERREUR : Il n'y a aucune pièce sur la case de départ [" + startY + "," + startX + "] !");
            return;
        }

        piece.checkPossibilities(board, true);
        piece.move(board, new int[]{endY, endX});
        printBoard(board.boardPiecesPositions);
    }



    public static void printBoard(Piece[][] board) {

        System.out.println("   A  B   C   D   E   F   G   H "); // Coordonnées des colonnes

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