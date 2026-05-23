package object_classes.pieces;

import object_classes.Piece;

public class Rook extends Piece {


    public Rook(int x, int y, String color){
        super(x, y, color);
    }

    public Rook(String color, int[] position){
        super (color,position);
    }


    @Override
    public void move(int[]target,Piece [] board) {


    }
}
