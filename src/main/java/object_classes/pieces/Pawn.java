package object_classes.pieces;

import object_classes.Piece;

public class Pawn extends Piece {


    public Pawn(int x, int y, String color){
        super(x, y, color);
    }

    public Pawn(String color, int[] position){
        super (color,position);
    }


    @Override
    public void move(int[]target,Piece [] board) {


    }
}
