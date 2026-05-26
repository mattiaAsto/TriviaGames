package main_page;

import object_classes.Board;
import object_classes.Piece;
import object_classes.pieces.Rook;
import object_classes.pieces.Bishop;
import object_classes.pieces.Queen;
import object_classes.pieces.Knight;
import object_classes.pieces.Pawn;

import java.util.ArrayList;

public class TEST {

    public static void main(String[] args) {
        System.out.println("=== LE GRAND TEST DES PIECES ===\n");

        testVisionReine();
        testDeplacementReel();
    }

    // =========================================================================
    // 1. TEST DE VISION (Amis, Ennemis, Blocages avec la Reine)
    // =========================================================================
    public static void testVisionReine() {
        System.out.println("--- 1. TEST DE VISION (Blocages et Captures) ---");

        Board board = new Board();
        if (board.boardPiecesPositions == null) {
            board.boardPiecesPositions = new Piece[8][8];
        }

        // On place la Reine blanche au centre
        Queen queen = new Queen("white", new int[]{4, 4});
        board.boardPiecesPositions[4][4] = queen;

        // Obstacle ALLIE 1 (Haut) : La Reine doit s'arrêter juste avant
        board.boardPiecesPositions[2][4] = new Rook("white", new int[]{2, 4});

        // Obstacle ALLIE 2 (Diagonale Bas-Droite)
        board.boardPiecesPositions[6][6] = new Bishop("white", new int[]{6, 6});

        // Cible ENNEMIE 1 (Gauche) : La Reine DOIT pouvoir la manger ([X] sur sa case)
        board.boardPiecesPositions[4][1] = new Pawn("black", new int[]{4, 1});

        // Cible ENNEMIE 2 (Diagonale Haut-Gauche)
        board.boardPiecesPositions[1][1] = new Knight("black", new int[]{1, 1});

        // On calcule et on affiche
        queen.checkPossibilities(board.boardPiecesPositions);
        printBoardWithPossibilities(board.boardPiecesPositions, queen);
        System.out.println("\n");
    }

    // =========================================================================
    // 2. TEST DU MOUVEMENT PHYSIQUE (Capture d'un ennemi)
    // =========================================================================
    public static void testDeplacementReel() {
        System.out.println("--- 2. TEST DU MOUVEMENT (Le Cavalier capture) ---");

        Board board = new Board();
        if (board.boardPiecesPositions == null) {
            board.boardPiecesPositions = new Piece[8][8];
        }

        // On place un Cavalier blanc
        Knight knight = new Knight("white", new int[]{4, 4});
        board.boardPiecesPositions[4][4] = knight;

        // On place un Pion noir exactement là où le cavalier va atterrir (Cible : [2, 5])
        board.boardPiecesPositions[2][5] = new Pawn("black", new int[]{2, 5});

        System.out.println("ETAT INITIAL (Avant le move) :");
        printBoardSimple(board.boardPiecesPositions);

        // 1. Toujours calculer les possibilités avant de bouger !
        knight.checkPossibilities(board.boardPiecesPositions);

        // 2. Coordonnées de destination en dur
        int[] target = new int[]{2, 5};

        System.out.println("\n--> Execution du mouvement vers [2, 5]...\n");

        // 3. Exécution de TA fonction
        knight.move(board.boardPiecesPositions, target, board.whiteCheck, board.blackCheck);

        System.out.println("NOUVEL ETAT (Apres le move) :");
        printBoardSimple(board.boardPiecesPositions);

        System.out.println("\nCoordonnées internes du Cavalier après : [" + knight.position[0] + ", " + knight.position[1] + "]");
    }

    // =========================================================================
    // OUTILS D'AFFICHAGE (Adaptés sans le système d'ID)
    // =========================================================================

    private static void printBoardWithPossibilities(Piece[][] boardArray, Piece currentPiece) {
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