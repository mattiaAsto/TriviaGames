package object_classes.pieces;


import object_classes.Piece;

public class King extends Piece {

    public King(int x, int y, String color){
        super(x, y, color);
    }
    public King(String color, int[] position){
        super (color,position);
    }


    @Override
    public void move(int[]target,Piece [] board) {


    }

}
