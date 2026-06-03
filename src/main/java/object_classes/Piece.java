package object_classes;
import object_classes.Board;
import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.Arrays;

/**
 * Abstract class containing all properties common to the class
 */
public abstract class Piece {
    public String color;
    public int[] position = new int[2];
    public ArrayList<int[]> possibilities = new ArrayList<>();

// constructor
    public Piece(Piece[][] board, String color, int[] position) {
        this.color = color;
        this.position = position;
        board[position[0]][position[1]] = this;

    }

    // abstract method that checks the possible moves of a piece
    public abstract void checkPossibilities(Board board, boolean legalCheck);

    public int get_x() {
        return this.position[1];
    }
    public int get_y() {
        return this.position[0];
    }


    public void set_x(int x){
        this.position[1] = x;
    }
    public void set_y(int y){
        this.position[0] = y;
    }

    //allows you to retrieve the ID of a part
    public String getFormattedName(){
        String type = this.getClass().getSimpleName().substring(0, 2).toUpperCase();
        String shortColor = this.color.substring(0, 1);
        return shortColor + "_" + type;
    }

    // move fonction, reset the position and uptade the board

    /**
     * method that checks whether the requested movement is permitted and then moves
     * @param board : An array containing the chessboard and the pieces
     * @param target : move requested by the player
     */
    public void move(Board board, int[] target) {
        boolean movePossibilities = false;

        for (int[] move : this.possibilities) {
            if (Arrays.equals(move, target)) {
                movePossibilities = true;
                break;
            }
        }

        if (movePossibilities) {
            doneMove(board, this, target, true);
        }

        // check player check
        Board.controlCheck(board);
    }



    public static ArrayList<int[]> legalMove(ArrayList<int[]> possibilities, Board board, Piece piece) {
        ArrayList<int[]> returnPossibilities = new ArrayList<>();

        int originalY = piece.position[0];
        int originalX = piece.position[1];


        boolean isKing = piece.getClass().getSimpleName().equals("King");

        for (int[] move : possibilities) {
            int targetY = move[0];
            int targetX = move[1];


            Piece capturedPiece = board.boardPiecesPositions[targetY][targetX];


            board.boardPiecesPositions[originalY][originalX] = null;
            board.boardPiecesPositions[targetY][targetX] = piece;
            piece.position = new int[]{targetY, targetX};


            int[] kingPosToCheck;
            if (isKing) {

                kingPosToCheck = new int[]{targetY, targetX};
            } else {

                kingPosToCheck = piece.color.equalsIgnoreCase("white") ? board.whiteKingPos : board.blackKingPos;
            }


            if (checkUnderCheck(board, piece.color, kingPosToCheck).isEmpty()) {
                returnPossibilities.add(new int[]{targetY, targetX});
            }

            piece.position = new int[]{originalY, originalX};
            board.boardPiecesPositions[originalY][originalX] = piece;
            board.boardPiecesPositions[targetY][targetX] = capturedPiece;
        }

        return returnPossibilities;
    }




    public static ArrayList<Piece> checkUnderCheck(Board board, String color, int[] kingPosition) {
        ArrayList<Piece> dangerousPiece = new ArrayList<>();


        for (Piece[] row : board.boardPiecesPositions) {
            for (Piece piece : row) {
                if (piece != null && !piece.color.equals(color)) {
                    piece.checkPossibilities(board, false);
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

    protected static void doneMove(Board board, Piece piece, int[] target, Boolean save) {
        int[] copyPosition = new int[]{piece.position[0], piece.position[1]};

        // eat
        if (board.boardPiecesPositions[target[0]][target[1]] != null) {
            if (board.boardPiecesPositions[target[0]][target[1]].color.equalsIgnoreCase("white")) {
                board.whiteEatenPieces.add(board.boardPiecesPositions[target[0]][target[1]]); // ✅ CORRIGÉ
            } else if (board.boardPiecesPositions[target[0]][target[1]].color.equalsIgnoreCase("black")) {
                board.blackEatenPieces.add(board.boardPiecesPositions[target[0]][target[1]]);
            }
        }

        // update king position
        if (piece.getClass().getSimpleName().equals("King")) {
            if(piece.color.equalsIgnoreCase("white")){
                board.whiteKingPos = piece.position;
            } else {
                board.blackKingPos = piece.position;
            }
        }

        if(save) {
            saveMove(board, piece, copyPosition, board.boardPiecesPositions[target[0]][target[1]], "");
        }

        // delet old piece and move piece
        board.boardPiecesPositions[piece.position[0]][piece.position[1]] = null;
        piece.position = new int[]{target[0], target[1]};
        board.boardPiecesPositions[target[0]][target[1]] = piece;
    }

    public static void saveMove(Board board, Piece piece, int[] target, Piece eatpiece, String infoMove) {
        int[] savedTarget = Arrays.copyOf(target, 2);
        Object[] saveLastMove = new Object[]{piece, savedTarget, eatpiece, infoMove};
        board.lastMoves.add(saveLastMove);
        if (board.lastMoves.size() > 8) {
            board.lastMoves.remove(0);
        }
    }



    // debug methode
    public void getInfo() {
        System.out.println("Color: " + this.color + "\n position: " + java.util.Arrays.toString(this.position) + "\n Possibilité:");
        for (int i = 0; i < possibilities.size(); i++) {
            System.out.println(java.util.Arrays.toString(possibilities.get(i)));
        }
    }


}






