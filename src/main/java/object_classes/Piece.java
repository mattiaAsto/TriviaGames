package object_classes;
import java.lang.reflect.Array;

public abstract class Piece {
    public String color;
    public  int[] position = new int [2];


    public Piece(String color, int[] position) {
        this.color = color;
        this.position = position;
    }

    public abstract void move(int []target, Piece [] board);
}
