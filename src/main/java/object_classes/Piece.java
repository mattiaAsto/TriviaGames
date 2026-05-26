package object_classes;
import java.lang.reflect.Array;
import java.util.ArrayList;

public abstract class Piece {
    public String color;
    public  int[] position = new int [2];
    public ArrayList<int[]> possibilities = new ArrayList<>();
    public String pieceId;


    public Piece(String color, int[] position, String pieceId){
        this.color = color;
        this.position = position;
        this.possibilities = new ArrayList<>();
        this.pieceId = pieceId;
    }

    public abstract void checkPossibilities(Piece[][] board);

    public int get_x(){
        return position[0];
    }
    public int get_y(){
        return position[1];
    }

    // move fonction, reset the position and uptade the board
    public void move(Piece[][] board, int[] target){

        if (possibilities.contains(target)){

            board[position[0]][this.position[1]] = null;
            this.position = target;
            board[target[0]][target[1]] = this;


            System.out.println("move done");

        } else {
            System.out.println("Impossible move");
        }
    }

    public void getInfo(){
        System.out.println("Color: "+ this.color +"\n position: "+ java.util.Arrays.toString(this.position)+ "\n Possibilité:");
        for(int i = 0 ; i < possibilities.size(); i++){
            System.out.println(java.util.Arrays.toString(possibilities.get(i)));
        }
    }


}

