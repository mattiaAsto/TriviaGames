package object_classes.pieces;

import object_classes.Piece;


public class Pawn extends Piece {


    public Pawn(Piece[][] board,String color, int[]position){

        super(board,color,position);
    }

    public void checkPossibilities(Piece [][] board,boolean legalCheck) {
        this.possibilities.clear();

// handles cases involving white and black pieces
        int max;
        int min;
        int init;

        if(this.color.equalsIgnoreCase("white")){
            min = -1;
            max = -2;
            init = 6;
        }else{
            min = 1;
            max = 2;
            init = 1;
        }

        //pawn avanced
        if(board[this.position[0] + min ][this.position[1]] == null){
            if( this.position[0] == init && board[this.position[0]+ max][this.position[1]] == null ){
                this.possibilities.add(new int[]{this.position[0] + min, this.position[1]});
                this.possibilities.add(new int[]{this.position[0] + max, this.position[1]});
            }else{
                this.possibilities.add(new int[]{this.position[0] + min, this.position[1]});
            }
        }

        // right case
        if(this.position[1] != 7 && board[this.position[0]+min ][this.position[1]+1] != null && board[this.position[0]+min][this.position[1]+1].color != this.color  ){
            this.possibilities.add(new int[]{this.position[0] + min, this.position[1]+1});
        }

        // left case
        if(this.position[1] != 0 && board[this.position[0]+min][this.position[1]-1] != null && board[this.position[0]+min][this.position[1]-1].color != this.color  ){
            this.possibilities.add(new int[]{this.position[0] + min, this.position[1]-1});
        }


        if(legalCheck == true){
            this.possibilities = legalMove(this.possibilities,board,this);
        }
    }
}

