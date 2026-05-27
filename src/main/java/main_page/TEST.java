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

        Board board = new Board();
        printBoard(board.boardPiecesPositions);

        System.out.println("\n==========================================");
        System.out.println(" DÉBUT DE LA PARTIE TEST (13 COUPS COMPLETS) ");
        System.out.println("==========================================");

        // --- COUP 1 ---
        playMove(board, 6, 4, 4, 4, "1. Pion Blanc e4");
        playMove(board, 1, 4, 3, 4, "1... Pion Noir e5");

        // --- COUP 2 ---
        playMove(board, 7, 6, 5, 5, "2. Cavalier Blanc f3");
        playMove(board, 1, 3, 2, 3, "2... Pion Noir d6");

        // --- COUP 3 ---
        playMove(board, 7, 5, 4, 2, "3. Fou Blanc c4");
        playMove(board, 0, 2, 4, 6, "3... Fou Noir g4 (Clouage)");

        // --- COUP 4 ---
        playMove(board, 7, 1, 5, 2, "4. Cavalier Blanc c3");
        playMove(board, 1, 7, 2, 7, "4... Pion Noir h6");

        // --- COUP 5 ---
        playMove(board, 6, 3, 5, 3, "5. Pion Blanc d3");
        playMove(board, 0, 6, 2, 5, "5... Cavalier Noir f6");

        // --- COUP 6 ---
        playMove(board, 7, 2, 5, 4, "6. Fou Blanc e3");
        playMove(board, 0, 1, 2, 2, "6... Cavalier Noir c6");

        // --- COUP 7 ---
        playMove(board, 6, 7, 5, 7, "7. Pion Blanc h3 (Attaque le Fou)");
        playMove(board, 4, 6, 3, 7, "7... Fou Noir h5 (Se replie)");

        // --- COUP 8 ---
        playMove(board, 6, 6, 4, 6, "8. Pion Blanc g4");
        playMove(board, 3, 7, 2, 6, "8... Fou Noir g6");

        // --- COUP 9 : Les hostilités commencent ---
        playMove(board, 5, 5, 4, 7, "9. Cavalier Blanc h4");
        playMove(board, 2, 5, 4, 4, "9... Cavalier Noir prend Pion e4 (Capture)");

        // --- COUP 10 : Échanges multiples ---
        playMove(board, 4, 7, 2, 6, "10. Cavalier Blanc prend Fou g6 (Capture)");
        playMove(board, 4, 4, 5, 2, "10... Cavalier Noir prend Cavalier c3 (Capture)");

        // --- COUP 11 : Préparation du mat ---
        playMove(board, 7, 3, 5, 5, "11. Reine Blanche f3 (Menace Mat sur f7)");
        playMove(board, 2, 3, 3, 3, "11... Pion Noir d5 (Bloque la diagonale)");

        // --- COUP 12 : Chaos sur le plateau ---
        playMove(board, 2, 6, 0, 7, "12. Cavalier Blanc prend Tour h8 (Capture)");
        playMove(board, 3, 3, 4, 2, "12... Pion Noir prend Fou c4 (Capture)");

        // --- COUP 13 : Le Mat ---
        playMove(board, 5, 5, 1, 5, "13. Reine Blanche prend f7 -> ÉCHEC ET MAT !");
    }

    /**
     * Fonction Helper pour automatiser les tests de mouvements.
     */
    public static void playMove(Board board, int startY, int startX, int endY, int endX, String desc) {
        System.out.println("\n=== " + desc + " ===");

        Piece piece = board.getPceFromPosition(startY, startX);

        if (piece == null) {
            System.out.println("⚠️ ERREUR : Il n'y a aucune pièce sur la case de départ [" + startY + "," + startX + "] !");
            return;
        }

        piece.checkPossibilities(board.boardPiecesPositions, true);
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