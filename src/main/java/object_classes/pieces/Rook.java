package object_classes.pieces;

import object_classes.Piece;

import java.util.ArrayList;


public class Rook extends Piece{


    public Rook(String color, int[]position){
        super(color,position);
    }

    public void checkPossibilities(Piece [][] board) {
        this.possibilities.clear();
        this.possibilities = possibilitiesRook(board,this);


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
        possibilities = legalMove(possibilities,board,piece);
        return possibilities;
    }


}



