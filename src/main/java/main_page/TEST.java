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
public static void testEchecSimple() {
    System.out.println("--- TEST : DÉTECTION D'ÉCHEC SIMPLE ---");

    Piece[][] board = new Piece[8][8];

    // 1. On place le Roi Blanc au centre (ligne 4, colonne 4)
    // (Assure-toi que l'import de la classe King est bien présent en haut de ton fichier TEST)
    King whiteKing = new King("white", new int[]{4, 4});
    board[4][4] = whiteKing;

    // 2. On place une Tour Noire sur la même ligne (ligne 4, colonne 7)
    // Elle a donc une ligne de tir directe sur le Roi Blanc !
    Rook blackRook = new Rook("black", new int[]{4, 7});
    board[4][7] = blackRook;

    System.out.println("Situation : Roi Blanc en [4][4], Tour Noire en [4][7].\n");

    // 3. On appelle TA fonction pour voir si elle détecte le danger


    ArrayList<Piece> menaces = Piece.checkUnderCheck(board, "white");

    // 4. On analyse le résultat
    if (menaces.isEmpty()) {
        System.out.println("❌ ÉCHEC DU TEST : Le Roi blanc est censé être en danger, mais le code ne voit rien !");
    } else {
        System.out.println("✅ SUCCÈS DU TEST : Le Roi blanc est bien détecté en ÉCHEC !");
        System.out.println("Il est attaqué par " + menaces.size() + " pièce(s) :");

        for (Piece menace : menaces) {
            String type = menace.getClass().getSimpleName();
            System.out.println(" -> " + type + " " + menace.color + " en position [" + menace.position[0] + "][" + menace.position[1] + "]");
        }
    }
}
    private static void printBoard(Piece[][] boardArray, Piece currentPiece) {
        System.out.println("Légende : [P]=Pièce testée | [X]=Mouvement valide | [A]=Allié | [E]=Ennemi");

        for (int i = 0; i < 8; i++) {
            for (int j = 0; j < 8; j++) {
                if (i == currentPiece.position[0] && j == currentPiece.position[1]) {
                    System.out.print("[P] ");
                } else if (isMoveInPossibilities(new int[]{i, j}, currentPiece.possibilities)) {
                    System.out.print("[X] ");
                } else if (boardArray[i][j] != null) {
                    if (boardArray[i][j].color.equals(currentPiece.color)) {
                        System.out.print("[A] ");
                    } else {
                        System.out.print("[E] ");
                    }
                } else {
                    System.out.print("[ ] ");
                }
            }
            System.out.println();
        }
    }

    private static void printBoardSimple(Piece[][] boardArray) {
        for (int i = 0; i < 8; i++) {
            for (int j = 0; j < 8; j++) {
                if (boardArray[i][j] != null) {
                    // ASTUCE : On récupère dynamiquement la première lettre du nom de la classe
                    String letter = boardArray[i][j].getClass().getSimpleName().substring(0, 1).toUpperCase();
                    System.out.print("[" + letter + "] ");
                } else {
                    System.out.print("[ ] ");
                }
            }
            System.out.println();
        }
    }

    private static boolean isMoveInPossibilities(int[] target, ArrayList<int[]> possibilities) {
        if (possibilities == null) return false;
        for (int[] move : possibilities) {
            if (move[0] == target[0] && move[1] == target[1]) {
                return true;
            }
        }
        return false;
    }
}