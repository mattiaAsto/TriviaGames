package object_classes;

import java.util.ArrayList;
import java.util.Arrays;

/**
 * Abstract class containing all properties common to the class
 */
public abstract class Piece {
    public String color;
    public int[] position = new int[2];
    public ArrayList<int[]> possibilities = new ArrayList<>();
    public int botValue;


    /**
     * COnstructor pf the piece
     *
     * @param board    Board needed to position the piece on the board
     * @param color    color of the piece
     * @param position bosition wanted for the piece
     * @param botValue value used in bot simuoation of moves, especially for when pieces are eaten
     */
    public Piece(Piece[][] board, String color, int[] position, int botValue) {
        this.color = color;
        this.position = position;
        this.botValue = botValue;
        board[position[0]][position[1]] = this;

    }

    /**
     * This function performs the requested movement and updates the actual position on the turntable
     *
     * @param board  : array containing the chessboard and the pieces
     * @param piece  : array containing the chessboard and the pieces
     * @param target : target piece move
     * @param save   : This setting prevents infinite loops during motion simulations
     */
    protected static void doneMove(Board board, Piece piece, int[] target, Boolean save) {
        int[] copyPosition = new int[]{piece.position[0], piece.position[1]};

        // eat
        if (board.boardPiecesPositions[target[0]][target[1]] != null) {
            if (board.boardPiecesPositions[target[0]][target[1]].color.equalsIgnoreCase("white")) {
                board.whiteEatenPieces.add(board.boardPiecesPositions[target[0]][target[1]]);
            } else if (board.boardPiecesPositions[target[0]][target[1]].color.equalsIgnoreCase("black")) {
                board.blackEatenPieces.add(board.boardPiecesPositions[target[0]][target[1]]);
            }
        }

        // update king position
        if (piece.getClass().getSimpleName().equals("King")) {
            if (piece.color.equalsIgnoreCase("white")) {
                board.whiteKingPos[0] = target[0];
                board.whiteKingPos[1] = target[1];
            } else {
                board.blackKingPos[0] = target[0];
                board.blackKingPos[1] = target[1];
            }
        }

        if (save) {
            saveMove(board, piece, copyPosition, board.boardPiecesPositions[target[0]][target[1]], "", target);
        }

        // delet old piece and move piece
        board.boardPiecesPositions[piece.position[0]][piece.position[1]] = null;
        piece.position = new int[]{target[0], target[1]};
        board.boardPiecesPositions[target[0]][target[1]] = piece;
    }

    /**
     * save the last move, This method then allows you to go back
     *
     * @param board    : array containing the chessboard and the pieces
     * @param piece    : array containing the chessboard and the pieces
     * @param startPos : save the initial position bevor the move
     * @param eatpiece : save if this move eat a piece
     * @param infoMove : save if it's a promot move or a castle move
     */
    public static void saveMove(Board board, Piece piece, int[] startPos, Piece eatpiece, String infoMove, int[] target) {
        int[] savedPosition = Arrays.copyOf(startPos, 2);
        Object[] saveLastMove = new Object[]{piece, savedPosition, eatpiece, infoMove, target};
        board.lastMoves.add(saveLastMove);

        Piece[][] copy = new Piece[8][8];
        for (int i = 0; i < 8; i++) {
            for (int j = 0; j < 8; j++) {
                Piece pieceOriginale = board.boardPiecesPositions[i][j];
                copy[i][j] = pieceOriginale;
            }
        }
        board.allPosition.add(copy);
    }

    /**
     * Check if the move puts the player's king in check,
     *
     * @param possibilities : all possibilities for a move piece
     * @param board         : array containing the chessboard and the pieces
     * @param piece         : piece ( king, queen ..) who contains position, possibilities ...
     * @return : return a new list of the reel piece possibilities
     */
    public static ArrayList<int[]> legalMove(ArrayList<int[]> possibilities, Board board, Piece piece) {
        ArrayList<int[]> returnPossibilities = new ArrayList<>();
        int originalY = piece.position[0];
        int originalX = piece.position[1];
        int[] kingPosToCheck;
        boolean isKing = piece.getClass().getSimpleName().equals("King");
        Piece eatPiece = null;


        for (int[] move : possibilities) {
            int targetY = move[0];
            int targetX = move[1];
            eatPiece = board.boardPiecesPositions[targetY][targetX];

            board.boardPiecesPositions[originalY][originalX] = null;
            board.boardPiecesPositions[targetY][targetX] = piece;
            piece.position = new int[]{targetY, targetX};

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
            board.boardPiecesPositions[targetY][targetX] = eatPiece;
        }


        return returnPossibilities;
    }

    /**
     * this method of checking whether the king is in check
     *
     * @param board        : array containing the chessboard and the pieces
     * @param color        : king's check color
     * @param kingPosition : We need to enter the king's position because this method is sometimes used to simulate a move
     * @return : return the pieces that threaten the king
     */
    public static ArrayList<Piece> checkUnderCheck(Board board, String color, int[] kingPosition) {
        ArrayList<Piece> dangerousPiece = new ArrayList<>();

        // check all of the board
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

    // abstract method that checks the possible moves of a piece
    public abstract void checkPossibilities(Board board, boolean legalCheck);

    public int get_x() {
        return this.position[1];
    }

    public void set_x(int x) {
        this.position[1] = x;
    }

    public int get_y() {
        return this.position[0];
    }

    public void set_y(int y) {
        this.position[0] = y;
    }

    public int getBotValue() {
        return this.botValue;
    }

    //allows you to retrieve the ID of a part
    public String getFormattedName() {
        String type = this.getClass().getSimpleName().substring(0, 2).toUpperCase();
        String shortColor = this.color.substring(0, 1);
        return shortColor + "_" + type;
    }

    /**
     * method that checks whether the requested movement is permitted and then moves, this method simulates a movement
     *
     * @param board  : array containing the chessboard and the pieces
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

    /**
     * Debug method that prints info about a piece and its possibilities
     */
    public void getInfo() {
        System.out.println("Color: " + this.color + "\n position: " + java.util.Arrays.toString(this.position) + "\n Possibilité:");
        for (int i = 0; i < possibilities.size(); i++) {
            System.out.println(java.util.Arrays.toString(possibilities.get(i)));
        }
    }


}






