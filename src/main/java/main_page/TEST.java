

import object_classes.Board;
import object_classes.Piece;
import object_classes.pieces.Rook;

import object_classes.pieces.King;
import object_classes.pieces.Bishop;
import object_classes.pieces.Queen;
import object_classes.pieces.Knight;
import object_classes.pieces.Pawn;

import java.util.ArrayList;

public static void main() {

   boolean whiteCheck = false;
   boolean blackCheck = false;

    Piece [][] board = new Piece[8][8];

    Pawn pawn1 = new Pawn("white",new int[]{6,2});
    board[6][2] = pawn1;
    King whiteKing = new King("white", new int[]{7,3});
    board[7][3] = whiteKing;
    Bishop bishop1 = new Bishop("black",new int[]{5,1});
    board[5][1] = bishop1;
    printBoard(board);

    pawn1.checkPossibilities(board);
    System.out.println("get info");
    pawn1.getInfo();

    System.out.println("check move");
    pawn1.move(board,new int[]{5,2},whiteCheck,blackCheck);
    printBoard(board);



}

public static void printBoard(Piece[][] board) {
    System.out.println("\n   --- ÉTAT DU PLATEAU ---");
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