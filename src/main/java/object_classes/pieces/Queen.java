package object_classes.pieces;

import object_classes.Piece;

public class Queen extends Piece {


    public Queen(int x, int y, String color){
        super(x, y, color);
    }

    public Queen(String color, int[] position){
        super (color,position);
    }


    @Override
    public void move(int[]target,Piece [] board) {


    }

}
