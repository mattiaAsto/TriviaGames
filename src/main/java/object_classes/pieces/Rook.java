package object_classes.pieces;

import object_classes.Piece;

import java.util.ArrayList;


public class Rook extends Piece{


    public Rook(Piece[][] board,String color, int[]position){

        super(board,color,position);
    }

    public void checkPossibilities(Piece [][] board,boolean legalCheck) {
        this.possibilities.clear();
        this.possibilities = possibilitiesRook(board,this);
        if(legalCheck == true){
            this.possibilities = legalMove(this.possibilities,board,this);
        }


    }

    protected static ArrayList<int[]> possibilitiesRook(Piece [][] board, Piece piece){
        ArrayList<int[]> possibilities = new ArrayList<>();
        //same colum +
        for(int i = piece.position[0] +1; i<8;i++){
            if(board[i][piece.position[1]] == null){
                possibilities.add(new int[]{i, piece.position[1]});
            }else if(board[i][piece.position[1]].color != piece.color) {
                possibilities.add(new int[]{i, piece.position[1]});
                break;
            }else{
                break;
            }
        }

        //same colum -
        for(int i = piece.position[0] - 1; i>=0;i--){
            if(board[i][piece.position[1]] == null){
                possibilities.add(new int[]{i, piece.position[1]});
            }else if(board[i][piece.position[1]].color != piece.color) {
                possibilities.add(new int[]{i, piece.position[1]});
                break;
            }else{
                break;
            }
        }


        // same line +
        for(int i = piece.position[1] + 1 ; i<8;i++){
            if(board[piece.position[0]][i] == null){
                possibilities.add(new int[]{piece.position[0], i});
            } else if (!board[piece.position[0]][i].color.equals(piece.color)) {
                possibilities.add(new int[]{piece.position[0], i});
                break;
            }else{
                break;
            }
        }

        //same line -
        for(int i = piece.position[1] - 1 ; i>=0;i--){
            if(board[piece.position[0]][i] == null){
                possibilities.add(new int[]{piece.position[0], i});
            } else if (!board[piece.position[0]][i].color.equals(piece.color)) {
                possibilities.add(new int[]{piece.position[0], i});
                break;
            }else{
                break;
            }
        }

        return possibilities;
    }


}



