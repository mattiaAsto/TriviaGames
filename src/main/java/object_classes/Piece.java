package object_classes;
import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.Arrays;

public abstract class Piece {
    public String color;
    public  int[] position = new int [2];
    public ArrayList<int[]> possibilities = new ArrayList<>();


    public Piece(String color, int[] position){
        this.color = color;
        this.position = position;
    }

    public abstract void checkPossibilities(Piece[][] board);

    public int get_x(){
        return position[0];
    }
    public int get_y(){
        return position[1];
    }

    public String getFormattedName(){
        String type = this.getClass().getSimpleName().substring(0, 2).toUpperCase();
        String shortColor = this.color.substring(0,1);
        return  shortColor + "_" + type;
    }

    // move fonction, reset the position and uptade the board
    public void move(Piece[][] board, int[] target){
        if (containsTarget(target)){
            board[this.position[0]][this.position[1]] = null;
            this.position = new int[]{target[0], target[1]};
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

    private boolean containsTarget(int[] target){

        for (int i = 0; i < possibilities.size(); i++){
            if (Arrays.equals(possibilities.get(i), target)){
                return true;
            }
        }
        return false;

    }


}

