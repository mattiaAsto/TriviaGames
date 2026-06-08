package object_classes.pieces;
import object_classes.Board;
import object_classes.Piece;
import java.util.ArrayList;

/**
 * rook: managing the rook's possible moves
 */
public class Rook extends Piece{

    public Rook(Piece[][] board,String color, int[]position){
        super(board,color,position);
    }

    /**
     * checkPossibilities function is used to find all possible moves for the rook
     */
    public void checkPossibilities(Board board, boolean legalCheck) {
        this.possibilities.clear();

        this.possibilities = possibilitiesRook(board.boardPiecesPositions,this);
        System.out.println("hello");
        for(int[] i : this.possibilities){
            System.out.println(i[0]+" "+i[1]);
        }

        if(legalCheck == true){
            this.possibilities = legalMove(this.possibilities,board,this);
        }

        System.out.println("nach legalMove");
        for(int[] i : this.possibilities){
            System.out.println(i[0]+" "+i[1]);
        }

    }

    /**
     * static and  protected methode  so that it can be used by the queen.
     * @param board : 8×8 array containing all the pieces on the chessboard; see board
     * @param piece : contains piece : color, position ...
     * @return : return an Arraylist with the possibilities move of the piece
     */
    protected static ArrayList<int[]> possibilitiesRook(Piece [][] board, Piece piece){
        ArrayList<int[]> possibilities = new ArrayList<>();

        //same colum +
        for(int i = piece.position[0] +1; i<8;i++){
            if(board[i][piece.position[1]] == null){
                possibilities.add(new int[]{i, piece.position[1]});
            }else if(!board[i][piece.position[1]].color.equals(piece.color)) {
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
            }else if(!board[i][piece.position[1]].color.equals(piece.color)) {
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



