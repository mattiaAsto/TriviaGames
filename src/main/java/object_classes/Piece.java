package object_classes;
import object_classes.Board;

import java.lang.reflect.Array;

import java.util.ArrayList;
import java.util.Arrays;


public abstract class Piece {
    public String color;
    public  int[] position = new int [2];
    public ArrayList<int[]> possibilities = new ArrayList<>();


    public Piece(Piece [][] board, String color, int[] position){
        this.color = color;
        this.position = position;
        board[position[0]][position[1]] = this;

    }

    public abstract void checkPossibilities(Piece[][] board,boolean legalCheck);

    public int get_x(){
        return this.position[1];
    }
    public int get_y(){
        return this.position[0];
    }

    public String getFormattedName(){
        String type = this.getClass().getSimpleName().substring(0, 2).toUpperCase();
        String shortColor = this.color.substring(0,1);
        return  shortColor + "_" + type;
    }

    // move fonction, reset the position and uptade the board
    public void move(Board board, int[] target){

        boolean movePossibilities = false;
        for (int[] move : this.possibilities) {
            if (Arrays.equals(move, target)) {
                movePossibilities = true;
                break;
            }
        }

        if(movePossibilities){
            int[] copyPosition = new int[]{this.position[0], this.position[1]};
            Object[] saveMove = new Object[]{this, copyPosition, board.boardPiecesPositions[target[0]][target[1]]};
            board.lastMoves.add(saveMove);
            if(board.lastMoves.size()>8){
                board.lastMoves.remove(0);
            }

            board.boardPiecesPositions[get_y()][get_x()] = null;
            this.position = new int[]{target[0], target[1]};
            board.boardPiecesPositions[target[0]][target[1]] = this;


        }else{
            System.out.println("move impossible, check situation");
        }




        // check player check
        if(checkUnderCheck(board.boardPiecesPositions ,"white")!= null){
            board.whiteCheck = true;
        }else{
            board.whiteCheck = false;
        }
        if(checkUnderCheck(board.boardPiecesPositions ,"black")!= null){
            board.blackCheck = true;
        }else{
            board.blackCheck = false;
        }



    }

    public void getInfo(){
        System.out.println("Color: "+ this.color +"\n position: "+ java.util.Arrays.toString(this.position)+ "\n Possibilité:");
        for(int i = 0 ; i < possibilities.size(); i++){
            System.out.println(java.util.Arrays.toString(possibilities.get(i)));
        }
    }



    public static ArrayList<int[]> legalMove(ArrayList<int[]> possibilities, Piece[][] board, Piece piece) {
        ArrayList<int[]> returnPossibilities = new ArrayList<>();

        for (int[] move : possibilities) {
            int originalX = piece.position[1];
            int originalY = piece.position[0];

            board[originalY][originalX] = null;
            piece.position = null;


            if (checkUnderCheck(board, piece.color).isEmpty()) {
                returnPossibilities.add(new int[]{move[0], move[1]});
            }

            piece.position = new int[]{originalY,originalX};
            board[originalY][originalX] = piece;

        }

        return returnPossibilities;
    }



    public static ArrayList<Piece> checkUnderCheck(Piece[][] board, String color) {
        ArrayList<Piece> dangerousPiece = new ArrayList<>();
        int[] kingPosition = null;


        for (Piece[] row : board) {
            for (Piece piece : row) {
                if (piece != null && piece.getClass().getSimpleName().equalsIgnoreCase("King") && piece.color.equals(color)){
                    kingPosition = piece.position;
                }
            }
        }
        if (kingPosition == null){
            System.out.println("roi introuvable");
        }

        for (Piece[] row : board) {
            for (Piece piece : row) {
                if (piece != null && !piece.color.equals(color)) {
                    piece.checkPossibilities(board,false);
                    for (int[] move : piece.possibilities) {
                        if (Arrays.equals(move, kingPosition)) {
                            dangerousPiece.add(piece);
                        }
                    }
                }
            }
        }

        return dangerousPiece;
    }










}


