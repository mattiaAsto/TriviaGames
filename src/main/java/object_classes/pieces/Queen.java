package object_classes.pieces;

import object_classes.Piece;

import java.util.ArrayList;

public class Queen extends Piece {

    public Queen(Piece [][] board,String color, int[]position){
        super(board,color,position);
    }

    public void checkPossibilities(Piece [][] board) {

        this.possibilities.clear();

        this.possibilities.addAll(Bishop.possibilitiesBishop(board, this.color, this.position));
        this.possibilities.addAll(Rook.possibilitiesRook(board, this.color, this.position));
    }




}

