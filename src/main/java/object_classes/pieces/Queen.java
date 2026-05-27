package object_classes.pieces;

import object_classes.Piece;

import java.util.ArrayList;

public class Queen extends Piece {

    public Queen(Piece[][] board,String color, int[]position){
        super(board,color,position);
    }

    public void checkPossibilities(Piece [][] board,boolean legalCheck) {

        this.possibilities.clear();

        this.possibilities.addAll(Bishop.possibilitiesBishop(board, this));
        this.possibilities.addAll(Rook.possibilitiesRook(board, this));
        if(legalCheck == true){
            this.possibilities = legalMove(this.possibilities,board,this);
        }
    }




}

