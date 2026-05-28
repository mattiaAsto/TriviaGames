package object_classes.pieces;
import object_classes.Board;
import object_classes.Piece;

/**
 * Pawn: managing the pawn's possible moves
 */
public class Pawn extends Piece {

    public Pawn(Piece[][] board,String color, int[]position){
        super(board,color,position);
    }

    /**
     * checkPossibilities function is used to find all possible moves for the pawn
     * @param board : 8×8 array containing all the pieces on the chessboard;
     * @param legalCheck: legalCheck allows you to test a chess move
     */
    public void checkPossibilities(Board board, boolean legalCheck) {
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
        if(board.boardPiecesPositions[this.position[0] + min ][this.position[1]] == null){
            if( this.position[0] == init && board.boardPiecesPositions[this.position[0]+ max][this.position[1]] == null ){
                this.possibilities.add(new int[]{this.position[0] + min, this.position[1]});
                this.possibilities.add(new int[]{this.position[0] + max, this.position[1]});
            }else{
                this.possibilities.add(new int[]{this.position[0] + min, this.position[1]});
            }
        }

        // right case
        if(this.position[1] != 7 && board.boardPiecesPositions[this.position[0]+min ][this.position[1]+1] != null && board.boardPiecesPositions[this.position[0]+min][this.position[1]+1].color != this.color  ){
            this.possibilities.add(new int[]{this.position[0] + min, this.position[1]+1});
        }

        // left case
        if(this.position[1] != 0 && board.boardPiecesPositions[this.position[0]+min][this.position[1]-1] != null && board.boardPiecesPositions[this.position[0]+min][this.position[1]-1].color != this.color  ){
            this.possibilities.add(new int[]{this.position[0] + min, this.position[1]-1});
        }

        if(legalCheck == true){
            this.possibilities = legalMove(this.possibilities,board,this);
        }
    }
}

