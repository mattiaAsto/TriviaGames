package object_classes;


import java.lang.reflect.Array;
import java.util.ArrayList;

public class BotIA {
    boolean BotIA = true;
    int[]pieceValue = {2000,8,5,3,1};
    ArrayList<int[][]> moveIA = new ArrayList<>();
    int difficulity = 4;


    public  BotIA(){};




    public void viewBoard(String color){
        // boucle for


    }


    public void  nextPossibilities(){


    }






    /**
     *
     * @param piece :
     * @return :
     */
    public int value(Piece piece){
        String nameIstance = piece.getClass().getSimpleName();

        if( nameIstance.equalsIgnoreCase("King")){
            return pieceValue[1];
        }else if (nameIstance.equalsIgnoreCase("Quenn")){
            return pieceValue[2];
        }else if (nameIstance.equalsIgnoreCase("Bishop") || nameIstance.equalsIgnoreCase("Knight")){
            return pieceValue[3];
        }else if (nameIstance.equalsIgnoreCase("Pawn")){
            return pieceValue[4];
        }else{
            return 1;
        }
    }







}


