package object_classes.pieces;

import object_classes.Piece;

import java.util.ArrayList;


public class Rook extends Piece{


    public Rook(Piece [][] board,String color, int[]position){
        super(board,color,position);
    }

    public void checkPossibilities(Piece [][] board) {
        this.possibilities.clear();
        this.possibilities = possibilitiesRook(board,this.color,this.position);


    }

    protected static ArrayList<int[]> possibilitiesRook(Piece [][] board, String color, int[]position){
        ArrayList<int[]> possibilities = new ArrayList<>();
        //same colum +
        for(int i = position[0] +1; i<8;i++){
            if(board[i][position[1]] == null){
                possibilities.add(new int[]{i, position[1]});
            }else if(board[i][position[1]].color != color) {
                possibilities.add(new int[]{i, position[1]});
                break;
            }else{
                break;
            }
        }

        //same colum -
        for(int i = position[0] - 1; i>=0;i--){
            if(board[i][position[1]] == null){
                possibilities.add(new int[]{i, position[1]});
            }else if(board[i][position[1]].color != color) {
                possibilities.add(new int[]{i, position[1]});
                break;
            }else{
                break;
            }
        }

        // same line +
        for(int i = position[1] + 1 ; i<8;i++){
            if(board[position[0]][i] == null){
                possibilities.add(new int[]{position[0], i});
            }else if(board[i][position[1]].color != color) {
                possibilities.add(new int[]{i, position[1]});
                break;
            }else{
                break;
            }
        }

        //same line -
        for(int i = position[1] - 1 ; i>=0;i--){
            if(board[position[0]][i] == null){
                possibilities.add(new int[]{position[0], i});
            }else if(board[i][position[1]].color != color) {
                possibilities.add(new int[]{i, position[1]});
                break;
            }else{
                break;
            }
        }
        return possibilities;
    }


}



