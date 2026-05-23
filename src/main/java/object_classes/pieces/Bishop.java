package object_classes.pieces;

import object_classes.Piece;

public class Bishop extends Piece {


    public Bishop(int x, int y, String color){
        super(x, y, color);
    }


    public Bishop(String color, int[] position){
        super (color,position);
    }


    @Override
    public void move(int[]target,Piece [] board) {


    }
}
