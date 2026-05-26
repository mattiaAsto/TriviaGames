package main_page;

import object_classes.Piece;
import object_classes.pieces.Bishop;

public class TEST {
    public static void main(String[] args) {

        //


        Piece[][] board = new Piece[8][8];
        printBoard(board);

        Bishop bishop = new Bishop(board,"white",new int[]{7,3});
        printBoard(board);
        bishop.getInfo();
        bishop.checkPossibilities(board);
        bishop.getInfo();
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
                    System.out.print("[P] ");
                } else {
                    System.out.print("[ ] ");
                }
            }
            System.out.println();
        }
        System.out.println("\n");
    }
}

