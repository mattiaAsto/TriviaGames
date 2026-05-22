package object_classes;



public abstract class Piece {

    public int x_position;
    public int y_position;
    public String color; // can ONLY be

    public Piece(int x, int y, String color){
        x_position = x;
        y_position = y;
        this.color = color;
    }


    public boolean sameColor(String otherPieceColor){
        return otherPieceColor == this.color;
    }



}
