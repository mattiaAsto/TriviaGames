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

        boolean whiteCheck = false;
        boolean blackCheck = false;




        System.out.println("======================================================");
        System.out.println(" TEST 1 : LE PION (Avancée double, simple et capture) ");
        System.out.println("======================================================");
        Board brd = new Board();
        Piece[][] board1 = brd.boardPiecesPositions;
        new King(board1, "white", new int[]{7,4}); // Toujours placer les Rois pour éviter les NullPointerException !
        new King(board1, "black", new int[]{0,4});

        // Pion sur sa ligne de départ
        Pawn whitePawn = new Pawn(board1, "white", new int[]{6,2});
        // Pièce noire en diagonale (prête à être mangée)
        Pawn blackPawnTarget = new Pawn(board1, "black", new int[]{5,3});
        // Pièce noire juste devant (doit bloquer l'avancée du pion)
        Pawn blackPawnBlocker = new Pawn(board1, "black", new int[]{4,2});

        printBoard(board1);
        System.out.println("👉 ATTENDU : Le pion blanc en [6,2] doit pouvoir manger en [5,3] ou avancer en [5,2]. L'avancée double en [4,2] est bloquée.");
        whitePawn.checkPossibilities(board1, true);
        whitePawn.getInfo();



        System.out.println("\n\n======================================================");
        System.out.println(" TEST 2 : LE CAVALIER (Sauts et limites du plateau)   ");
        System.out.println("======================================================");
        Piece[][] board2 = new Piece[8][8];
        new King(board2, "white", new int[]{7,4});
        new King(board2, "black", new int[]{0,4});

        // Un Cavalier collé dans le coin en haut à gauche (test des index < 0)
        Knight whiteKnightEdge = new Knight(board2, "white", new int[]{0,0});
        // On l'entoure de pièces amies pour vérifier qu'il saute bien par-dessus
        new Pawn(board2, "white", new int[]{0,1});
        new Pawn(board2, "white", new int[]{1,0});
        new Pawn(board2, "white", new int[]{1,1});

        printBoard(board2);
        System.out.println("👉 ATTENDU : Le Cavalier en [0,0] doit sauter ses amis et ne proposer que [1,2] et [2,1] sans crasher le jeu.");
        whiteKnightEdge.checkPossibilities(board2, true);
        whiteKnightEdge.getInfo();



        System.out.println("\n\n======================================================");
        System.out.println(" TEST 3 : LA REINE, LA TOUR ET LE FOU (Glissements)   ");
        System.out.println("======================================================");
        Piece[][] board3 = new Piece[8][8];
        new King(board3, "white", new int[]{7,4});
        new King(board3, "black", new int[]{0,4});

        // On place une Reine en plein centre
        Queen whiteQueen = new Queen(board3, "white", new int[]{3,3});

        // On bloque sa route vers le haut avec un ami
        new Pawn(board3, "white", new int[]{1,3});
        // On met une cible ennemie sur la diagonale bas-droite
        new Rook(board3, "black", new int[]{6,6});

        printBoard(board3);
        System.out.println("👉 ATTENDU : La Reine doit s'arrêter juste avant [1,3] (bloquée par un ami). Elle doit pouvoir aller sur [6,6] pour manger la Tour, mais pas derrière en [7,7].");
        whiteQueen.checkPossibilities(board3, true);
        whiteQueen.getInfo();



        System.out.println("\n\n======================================================");
        System.out.println(" TEST 4 : LE ROI (Mouvements de base et zone de danger)");
        System.out.println("======================================================");
        Piece[][] board4 = new Piece[8][8];

        // Roi blanc au centre
        King testKing = new King(board4, "white", new int[]{4,4});

        // Un Fou noir qui surveille deux cases à côté du Roi ([3,3] et [5,5])
        new Bishop(board4, "black", new int[]{1,1});

        printBoard(board4);
        System.out.println("👉 ATTENDU : Le Roi a normalement 8 cases autour de lui. Ici, la diagonale du Fou noir rend les cases [3,3] et [5,5] interdites. Il ne doit proposer que 6 cases.");
        testKing.checkPossibilities(board4, true);
        testKing.getInfo();
        System.out.println("======================================================");







    /*
    Piece[][] board = new Piece[8][8];
    Pawn pawn1 = new Pawn(board,"white",new int[]{4,2});
    King whiteKing = new King(board,"white", new int[]{7,3});
    Bishop bishop1 = new Bishop(board,"black",new int[]{5,1});
    printBoard(board);

    pawn1.checkPossibilities(board, true);
    pawn1.move(board,new int[]{3,2},whiteCheck,blackCheck);
    printBoard(board);

     */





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

}

