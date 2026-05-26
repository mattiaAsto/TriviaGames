package main_page;

import object_classes.pieces.Rook;
import object_classes.*;



public class TEST {
    public static void main(String[] args) {

        //


        Board board = new Board();

        printBoard(board.boardPiecesPositions);
        Piece pawn = board.getPceFromPosition(6,3);

        pawn.checkPossibilities(board.boardPiecesPositions);
        pawn.getInfo();
        pawn.move(board.boardPiecesPositions, new int[]{5,3});

        printBoard(board.boardPiecesPositions);
        /*
        knight knight1 = new knight(board,"white",new int[]{2,4});
        pawn pawn2 = new pawn(board,"white",new int[]{1, 2});
        knight1.getinfo();
        knight1.checkPossibilities(board);
        knight1.getinfo();
        knight1.move(board,new int[]{3, 2});
        printBoard(board);

         */






    }


    public static void printBoard(Piece[][] board) {
        for (int i = 0; i < 8; i++) {
            for (int j = 0; j < 8; j++) {
                if (board[i][j] != null) {
                    Piece pce = board[i][j];
                    System.out.print("[" + pce.getFormattedName() + "]");
                } else {
                    System.out.print("[----]");
                }
            }
            System.out.println();
        }
        System.out.println("\n");
    }
}

