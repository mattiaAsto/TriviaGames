package object_classes.pieces;

import object_classes.Piece;

import java.util.ArrayList;

public class Queen extends Piece {

    public Queen(String color, int[]position, String id){
        super(color,position, id);
    }

    public void checkPossibilities(Piece [][] board) {

        this.possibilities.clear();

        this.possibilities.addAll(Bishop.possibilitiesBishop(board, this.color, this.position));
        this.possibilities.addAll(Rook.possibilitiesRook(board, this.color, this.position));
    }




}

