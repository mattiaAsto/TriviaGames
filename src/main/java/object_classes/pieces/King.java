package object_classes.pieces;

import object_classes.Piece;

import java.util.ArrayList;
import java.util.Arrays;

public class King extends Piece{
    public King(Piece [][] board,String color, int[]position){
        super(board,color,position);
    }

    public void checkPossibilities(Piece [][] board) {
        this.possibilities.clear();
        int[][] kingPossibilities = {{1, 1}, {1, 0}, {1, -1}, {0, 1}, {0, -1}, {-1, 1}, {-1, 0}, {-1, -1}};
        for (int[] direction : kingPossibilities) {
            int x = position[0] + direction[0];
            int y = position[1] + direction[1];
            if(x>=0){

            }
            possibilities.add(new int[]{x, y});
        }

        /* for piece in board:
         *   if piece.checkpossibilities.contains() this. */



    }


    public  boolean checkUnderCheck(Piece [][] board , ArrayList<int[]> positionPossible){
        ArrayList<int[]> allPossibilities = new ArrayList<>();
        boolean chess = false;
        // check dangerous case
        for (Piece[] row : board) {
            for (Piece piece : row) {
                if (piece != null && piece.color.equalsIgnoreCase(this.color)) {
                    piece.checkPossibilities(board);
                    allPossibilities.addAll(piece.possibilities);
                }
            }
        }

        // check if the case is menaced
        for (int[] position : positionPossible) {
            for(int[] dangerousPosition : allPossibilities){
                if(Arrays.equals(position,dangerousPosition));
                chess = true;
            }
        }
        return chess;
    }

}

