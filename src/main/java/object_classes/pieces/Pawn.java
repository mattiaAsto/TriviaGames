package object_classes.pieces;
import object_classes.Board;
import object_classes.Piece;

import java.util.ArrayList;
import java.util.Arrays;

/**
 * Pawn: managing the pawn's possible moves
 */
public class Pawn extends Piece {
    ArrayList<int[]> enPasssantPossibilities = new ArrayList<>();

    public Pawn(Piece[][] board,String color, int[]position){
        super(board,color,position);
    }

    @Override
    public void move(Board board, int[] target) {
        int[] copyPosition;
        Object[] saveMove;

        boolean classicMove = true;

        for (int[] move : this.enPasssantPossibilities) {
            if (Arrays.equals(move, target)) {
                int eatRow = this.position[0];

                if (board.boardPiecesPositions[eatRow][target[1]].color.equalsIgnoreCase("white")) {
                    board.whiteEatenPieces.add(board.boardPiecesPositions[eatRow][target[1]]);
                } else {
                    board.blackEatenPieces.add(board.boardPiecesPositions[eatRow][target[1]]);
                }

                saveMove(board, this, this.position, board.boardPiecesPositions[eatRow][target[1]], "enPassant");
                doneMove(board, this, target, false);

                board.boardPiecesPositions[eatRow][target[1]] = null;

                classicMove = false;
                break;
            }
        }

        if(classicMove) {
            super.move(board, target);
        }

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
        int limit;

        if(this.color.equalsIgnoreCase("white")){
            min = -1;
            max = -2;
            init = 6;
            limit = 0;
        }else{
            min = 1;
            max = 2;
            init = 1;
            limit = 7;
        }

        // do nothing if the pawn reaches the end of the board, wait for promotion
        if (this.position[0] == limit){
            return;
        }

        //pawn avanced
        if((board.boardPiecesPositions[this.position[0] + min ][this.position[1]] == null)){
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
            enPassant(board);
            this.possibilities.addAll(this.enPasssantPossibilities);
            this.possibilities = legalMove(this.possibilities,board,this);
        }
    }




    private void enPassant(Board board) {
        this.enPasssantPossibilities.clear();
        int max = 0;
        boolean enPassantPossible = false;

        if (board.lastMoves != null && !board.lastMoves.isEmpty()) {
            if (this.position[0] == 3 && this.color.equalsIgnoreCase("white")) {
                max = -1;
                enPassantPossible = true;
            } else if (this.position[0] == 4 && this.color.equalsIgnoreCase("black")) {
                max = +1;
                enPassantPossible= true;
            }


            Object[] lastMove = board.lastMoves.get(board.lastMoves.size() - 1);
            Piece piece = (Piece) lastMove[0];
            int[] startPos = (int[]) lastMove[1];
            int[] target = piece.position;

            if (enPassantPossible && piece instanceof Pawn && piece.color != this.color && Math.abs(target[0] - startPos[0]) == 2) {

                if (this.position[1] == startPos[1] + 1 || this.position[1] == startPos[1] - 1) {

                    this.enPasssantPossibilities.add(new int[]{this.position[0] + max, target[1]});
                }

                System.out.println("enPassant possibilities:");
                for (int[] move : this.enPasssantPossibilities) {
                    System.out.println(Arrays.toString(move));
                }


            }
        }
    }

    public void promot(String newPiece, Board board){
        if(newPiece.equalsIgnoreCase("Queen")){
            Queen newQueen = new Queen(board.boardPiecesPositions, this.color, this.position);
            saveMove(board,newQueen,null,null,"Promot");

        } else if (newPiece.equalsIgnoreCase("Rook")) {
            Rook newRook = new Rook(board.boardPiecesPositions, this.color, this.position);
            saveMove(board,newRook,null,null,"Promot");

        } else if (newPiece.equalsIgnoreCase("Knight")) {
            Knight newKnight = new Knight(board.boardPiecesPositions,this.color, this.position);
            saveMove(board,newKnight,null,null,"Promot");

        } else if (newPiece.equalsIgnoreCase("Bishop")) {
            Bishop newBishop = new Bishop(board.boardPiecesPositions,this.color, this.position);
            saveMove(board,newBishop,null,null,"Promot");
        }

    }



}

