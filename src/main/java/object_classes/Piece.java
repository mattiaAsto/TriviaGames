package object_classes;
import object_classes.Board;
import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.Arrays;


public abstract class Piece {
    public String color;
    public  int[] position;
    public ArrayList<int[]> possibilities = new ArrayList<>();


    public Piece(Piece [][] board, String color, int[] position){
        this.color = color;
        this.position = position;
        board[position[0]][position[1]] = this;

    }

    public abstract void checkPossibilities(Board board,boolean legalCheck);

    public int get_x(){
        return this.position[1];
    }
    public int get_y(){
        return this.position[0];
    }

    public void set_x(int x){
        this.position[1] = x;
    }
    public void set_y(int y){
        this.position[0] = y;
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
            doneMove(board,this, target);
        }else{
            System.out.println("move impossible, check situation");
        }




        // check player check
        if(checkUnderCheck(board, "white", board.whiteKingPos)!= null){
            board.whiteCheck = true;
        }else{
            board.whiteCheck = false;
        }
        if(checkUnderCheck(board, "black", board.blackKingPos)!= null){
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



    public static ArrayList<int[]> legalMove(ArrayList<int[]> possibilities, Board board, Piece piece) {
        ArrayList<int[]> returnPossibilities = new ArrayList<>();

        for (int[] move : possibilities) {
            int originalX = piece.position[1];
            int originalY = piece.position[0];

            board.boardPiecesPositions[originalY][originalX] = null;
            piece.position = null;

            if(piece.color.equalsIgnoreCase("white")){
                if (checkUnderCheck(board, "white", board.whiteKingPos).isEmpty()) {
                    returnPossibilities.add(new int[]{move[0], move[1]});
                }
            }else{
                if (checkUnderCheck(board, "black", board.blackKingPos).isEmpty()) {
                    returnPossibilities.add(new int[]{move[0], move[1]});
            }
            }

            piece.position = new int[]{originalY,originalX};
            board.boardPiecesPositions[originalY][originalX] = piece;

        }

        return returnPossibilities;
    }



    public static ArrayList<Piece> checkUnderCheck(Board board, String color, int[] kingPosition) {
        ArrayList<Piece> dangerousPiece = new ArrayList<>();


        for (Piece[] row : board.boardPiecesPositions) {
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

    protected static void doneMove(Board board,Piece piece, int[]target){
        int[] copyPosition = new int[]{piece.position[0], piece.position[1]};

        // eat
        if(board.boardPiecesPositions[target[0]][target[1]] == null){
        } else if (board.boardPiecesPositions[target[0]][target[1]].color.equalsIgnoreCase("white")){

            board.blackEatenPieces.add(board.boardPiecesPositions[target[0]][target[1]]);

        }else if(board.boardPiecesPositions[target[0]][target[1]].color.equalsIgnoreCase("black")){

            board.blackEatenPieces.add(board.boardPiecesPositions[target[0]][target[1]]);
        }


        Object[] saveMove = new Object[]{piece, copyPosition, board.boardPiecesPositions[target[0]][target[1]]};
        board.lastMoves.add(saveMove);
        if(board.lastMoves.size()>8){
            board.lastMoves.remove(0);
        }

        board.boardPiecesPositions[piece.position[0]][piece.position[1]] = null;
        piece.position = new int[]{target[0], target[1]};
        board.boardPiecesPositions[target[0]][target[1]] = piece;
    }










}


