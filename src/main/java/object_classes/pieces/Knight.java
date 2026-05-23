package object_classes.pieces;

import object_classes.Piece;

public class Knight extends Piece {


    public Knight(int x, int y, String color){
        super(x, y, color);
    }

    public Knight(String color, int[] position){
        super (color,position);
    }


    @Override
    public void move(int[]target,Piece [] board) {


    }
}
