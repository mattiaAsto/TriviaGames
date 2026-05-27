package object_classes.pieces;

import object_classes.Piece;

import java.util.ArrayList;

public class King extends Piece {

    public King(Piece[][] board,String color, int[] position){
        super(board,color, position);
    }

    @Override
    public void checkPossibilities(Piece[][] board, boolean legalCheck) {

        this.possibilities.clear();
        int[][] kingPossibilities = {{1, 1}, {1, 0}, {1, -1}, {0, 1}, {0, -1}, {-1, 1}, {-1, 0}, {-1, -1}};

        for (int[] direction : kingPossibilities) {
            int x = this.position[0] + direction[0];
            int y = this.position[1] + direction[1];


            if (x >= 0 && x < 8 && y >= 0 && y < 8) {

                Piece targetPiece = board[x][y];


                if (targetPiece == null || !targetPiece.color.equals(this.color)) {

                    this.possibilities.add(new int[]{x, y});
                }
            }
        }
        if(legalCheck == true){
            this.possibilities = legalMove(this.possibilities,board,this);
        }
    }
/*
    private void castleCheck(Piece [][] board){
        if(this.castle){
            if(this.color.equalsIgnoreCase("white")){

                // check rookright



                if(board[this.position[0]][this.position[1]+1] == null && board [this.position[0]][this.position[1]+ 2] == null){

                    if(board[this.position[0]][this.position[1]+3] != null && board[this.position[0]][this.position[1]+3] instanceof Rook){

                    }

                }

            }

        }
    }

 */
}