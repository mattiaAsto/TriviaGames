package object_classes.pieces;

import object_classes.Board;
import object_classes.Piece;

/**
 * Knight: managing the knight's possible moves
 */
public class Knight extends Piece {

    public Knight(Piece[][] board, String color, int[] position) {
        super(board, color, position, 300);
    }


    /**
     * checkPossibilities function is used to find all possible moves for the pawn
     *
     * @param board       : 8×8 array containing all the pieces on the chessboard;
     * @param legalCheck: legalCheck allows you to test a chess move
     */
    public void checkPossibilities(Board board, boolean legalCheck) {
        this.possibilities.clear();
        int j = 0;

        switch (j) {
            case 0:
                // move x+1 ; y-2
                if (this.position[0] == 0) {
                    j = 4;
                } else {
                    j++;
                    if (this.position[0] != 1 && this.position[1] != 7) {
                        if (board.boardPiecesPositions[this.position[0] - 2][this.position[1] + 1] == null || !board.boardPiecesPositions[this.position[0] - 2][this.position[1] + 1].color.equals(this.color)) {
                            this.possibilities.add(new int[]{this.position[0] - 2, this.position[1] + 1});
                        }
                    }
                }

            case 1:
                // move x-1 ; y-2
                j++;
                if (this.position[0] != 0 && this.position[0] != 1 && this.position[1] != 0) {
                    if (board.boardPiecesPositions[this.position[0] - 2][this.position[1] - 1] == null || !board.boardPiecesPositions[this.position[0] - 2][this.position[1] - 1].color.equals(this.color)) {
                        this.possibilities.add(new int[]{this.position[0] - 2, this.position[1] - 1});
                    }
                }

            case 2:
                // move x+2 ; y-1
                j++;
                if (this.position[0] != 0 && this.position[1] != 6 && this.position[1] != 7) {
                    if (board.boardPiecesPositions[this.position[0] - 1][this.position[1] + 2] == null || !board.boardPiecesPositions[this.position[0] - 1][this.position[1] + 2].color.equals(this.color)) {
                        this.possibilities.add(new int[]{this.position[0] - 1, this.position[1] + 2});
                    }
                }

            case 3:
                // move x-2 ; y-1
                j++;
                if (this.position[0] != 0 && this.position[1] != 0 && this.position[1] != 1) {
                    if (board.boardPiecesPositions[this.position[0] - 1][this.position[1] - 2] == null || !board.boardPiecesPositions[this.position[0] - 1][this.position[1] - 2].color.equals(this.color)) {
                        this.possibilities.add(new int[]{this.position[0] - 1, this.position[1] - 2});
                    }
                }

            case 4:
                // move x+1 ; y+2
                if (this.position[0] == 7) {
                    break;
                } else {
                    if (this.position[0] == 6) {
                        j = 6;
                    } else {
                        j++;
                        if (this.position[1] != 7) {
                            if (board.boardPiecesPositions[this.position[0] + 2][this.position[1] + 1] == null || !board.boardPiecesPositions[this.position[0] + 2][this.position[1] + 1].color.equals(this.color)) {
                                this.possibilities.add(new int[]{this.position[0] + 2, this.position[1] + 1});
                            }
                        }
                    }
                }

            case 5:
                // move x-1 ; y+2
                j++;
                if (this.position[1] != 0 && this.position[0] + 2 < 8) {
                    if (board.boardPiecesPositions[this.position[0] + 2][this.position[1] - 1] == null || !board.boardPiecesPositions[this.position[0] + 2][this.position[1] - 1].color.equals(this.color)) {
                        this.possibilities.add(new int[]{this.position[0] + 2, this.position[1] - 1});
                    }
                }

            case 6:
                // move x+2 ; y+1
                j++;
                if (this.position[1] != 6 && this.position[1] != 7) {
                    if (board.boardPiecesPositions[this.position[0] + 1][this.position[1] + 2] == null || !board.boardPiecesPositions[this.position[0] + 1][this.position[1] + 2].color.equals(this.color)) {
                        this.possibilities.add(new int[]{this.position[0] + 1, this.position[1] + 2});
                    }
                }

            case 7:
                // move x-2 ; y+1
                if (this.position[1] != 0 && this.position[1] != 1) {
                    if (board.boardPiecesPositions[this.position[0] + 1][this.position[1] - 2] == null || !board.boardPiecesPositions[this.position[0] + 1][this.position[1] - 2].color.equals(this.color)) {
                        this.possibilities.add(new int[]{this.position[0] + 1, this.position[1] - 2});
                    }
                }

        }

        if (legalCheck) {
            this.possibilities = legalMove(this.possibilities, board, this);
        }
    }
}


