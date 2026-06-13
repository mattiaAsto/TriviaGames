package object_classes.pieces;

import object_classes.Board;
import object_classes.Piece;

import java.util.ArrayList;
import java.util.Arrays;

/**
 * King: managing the king's possible moves
 */
public class King extends Piece {
    ArrayList<int[]> castlePossibilities = new ArrayList<>();

    public King(Piece[][] board, String color, int[] position) {

        super(board, color, position, 100000);

    }

    /**
     * Since the pawn's move is special—castling—it has its own method for executing it
     */
    @Override
    public void move(Board board, int[] target) {

        boolean classicMove = true;
        for (int[] move : this.castlePossibilities) {
            if (Arrays.equals(move, target)) {
                int KingRow = this.position[1];
                doneMove(board, this, target, false);

                if (target[1] == 6) {

                    doneMove(board, board.boardPiecesPositions[target[0]][7], new int[]{this.position[0], 5}, true);
                }

                if (target[1] == 2) {
                    doneMove(board, board.boardPiecesPositions[target[0]][0], new int[]{this.position[0], 3}, true);
                }
                saveMove(board, this, new int[]{this.position[0], KingRow}, null, "castle", target);
                classicMove = false;

            }
        }

        if (classicMove) {
            super.move(board, target);
        } else {
            // Update the king's position and call controlCheck
            if (this.color.equalsIgnoreCase("white")) {
                board.whiteKingPos = this.position;
            } else {
                board.blackKingPos = this.position;
            }
            Board.controlCheck(board);
        }

        if (this.color.equalsIgnoreCase("white")) {
            board.whiteCastle = false;
        } else {
            board.blackCastle = false;
        }
    }

    /**
     * checkPossibilities function is used to find all possible moves for the pawn
     *
     * @param board       : 8×8 array containing all the pieces on the chessboard;
     * @param legalCheck: legalCheck allows you to test a chess move
     */
    @Override
    public void checkPossibilities(Board board, boolean legalCheck) {

        this.possibilities.clear();
        int[][] kingPossibilities = {{1, 1}, {1, 0}, {1, -1}, {0, 1}, {0, -1}, {-1, 1}, {-1, 0}, {-1, -1}};

        for (int[] direction : kingPossibilities) {
            int x = this.position[0] + direction[0];
            int y = this.position[1] + direction[1];


            if (x >= 0 && x < 8 && y >= 0 && y < 8) {

                Piece targetPiece = board.boardPiecesPositions[x][y];


                if (targetPiece == null || !targetPiece.color.equals(this.color)) {

                    this.possibilities.add(new int[]{x, y});
                }
            }
        }

        if (legalCheck) {
            this.possibilities = legalMove(this.possibilities, board, this);
            castleCheck(board, this.color);
            this.possibilities.addAll(this.castlePossibilities); // ✅ après legalMove seulement
        }


    }


    /**
     * This method handles the king's rook
     *
     * @param board : 8×8 array containing all the pieces on the chessboard;
     */
    private void castleCheck(Board board, String color) {

        if ((color.equalsIgnoreCase("white") && !board.whiteCheck) || (color.equalsIgnoreCase("black") && !board.blackCheck)) {
            this.castlePossibilities.clear();
            boolean castleTrue = false;
            if (this.color.equalsIgnoreCase("white") && board.whiteCastle) {
                castleTrue = true;
            } else if (this.color.equalsIgnoreCase("black") && board.blackCastle) {
                castleTrue = true;
            }

            if (castleTrue) {

                ArrayList<int[]> rightPossibilities = new ArrayList<>();
                rightPossibilities.add(new int[]{this.position[0], 5});
                rightPossibilities.add(new int[]{this.position[0], 6});

                ArrayList<int[]> leftPossibilities = new ArrayList<>();
                leftPossibilities.add(new int[]{this.position[0], 3});
                leftPossibilities.add(new int[]{this.position[0], 2});

                // right castle
                if (legalMove(rightPossibilities, board, this).size() == 2) {
                    if (board.boardPiecesPositions[this.position[0]][5] == null && board.boardPiecesPositions[this.position[0]][6] == null && board.boardPiecesPositions[this.position[0]][7] instanceof Rook rook && board.boardPiecesPositions[this.position[0]][7].color.equalsIgnoreCase(this.color)) {
                        this.castlePossibilities.add(new int[]{this.position[0], 6});
                    }
                }

                // left castle
                if (legalMove(leftPossibilities, board, this).size() == 2) {
                    if (board.boardPiecesPositions[this.position[0]][3] == null && board.boardPiecesPositions[this.position[0]][2] == null && board.boardPiecesPositions[this.position[0]][1] == null && board.boardPiecesPositions[this.position[0]][0] instanceof Rook rook && board.boardPiecesPositions[this.position[0]][0].color.equalsIgnoreCase(this.color)) {
                        this.castlePossibilities.add(new int[]{this.position[0], 2});
                    }
                }

            }

        }
    }

}