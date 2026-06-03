package object_classes.pieces;

import object_classes.Board;
import object_classes.Piece;

import java.util.ArrayList;
import java.util.Arrays;

public class King extends Piece {
    ArrayList<int[]> castlePossibilities = new ArrayList<>();

    public King(Piece[][] board,String color, int[] position){
        super(board,color, position);

    }

    /**
     * king's move  and castling
     */
    @Override
    public void move(Board board, int[] target) {

        boolean classicMove = true;
        for (int[] move : this.castlePossibilities) {
            if (Arrays.equals(move, target)) {
                int KingRow = this.position[1];
                doneMove(board,this, target,false);

                if(target[1] == 6) {

                    doneMove(board,board.boardPiecesPositions[target[0]][7], new int[]{this.position[0],5}, true);
                }

                if(target[1] == 2) {
                    doneMove(board,board.boardPiecesPositions[target[0]][0], new int[]{this.position[0],3},true);
                }
                saveMove(board, this, new int[]{this.position[0], KingRow}, null, "castle", target);
                classicMove = false;

            }
        }

        if(classicMove) {
            super.move(board, target);
        } else {
            // ✅ Pour le roque: mettre à jour la position du roi et appeler controlCheck
            if(this.color.equalsIgnoreCase("white")){
                board.whiteKingPos = this.position;
            } else {
                board.blackKingPos = this.position;
            }
            Board.controlCheck(board);
        }

        if(this.color.equalsIgnoreCase("white")){
            board.whiteCastle = false;
        } else {
            board.blackCastle = false;
        }
    }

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
            castleCheck(board );
            this.possibilities.addAll(this.castlePossibilities); // ✅ après legalMove seulement
        }




    }



    private void castleCheck(Board board){
        this.castlePossibilities.clear();

        boolean castleTrue= false;
        if(this.color.equalsIgnoreCase("white") && board.whiteCastle) {
            castleTrue = true;
        } else if (this.color.equalsIgnoreCase("black") && board.blackCastle){
            castleTrue = true;
        }

        if (castleTrue){

            ArrayList<int[]> rightPossibilities = new ArrayList<>();
            rightPossibilities.add(new int[]{this.position[0],5});
            rightPossibilities.add(new int[]{this.position[0],6});

            ArrayList<int[]> leftPossibilities = new ArrayList<>();
            leftPossibilities.add(new int[]{this.position[0],3});
            leftPossibilities.add(new int[]{this.position[0],2});

            // right castle
            if(legalMove(rightPossibilities,board,this).size() == 2){
                if(board.boardPiecesPositions[this.position[0]][5] == null && board.boardPiecesPositions[this.position[0]][6] == null  && board.boardPiecesPositions[this.position[0]][7]instanceof Rook rook && board.boardPiecesPositions[this.position[0]][7].color.equalsIgnoreCase(this.color)){
                    this.castlePossibilities.add(new int[]{this.position[0],6});
                }
            }

            // left castle
            if(legalMove(leftPossibilities,board,this).size() == 2){
                if(board.boardPiecesPositions[this.position[0]][3] == null && board.boardPiecesPositions[this.position[0]][2] == null&& board.boardPiecesPositions[this.position[0]][1] == null  && board.boardPiecesPositions[this.position[0]][0]instanceof Rook rook && board.boardPiecesPositions[this.position[0]][0].color.equalsIgnoreCase(this.color)){
                    this.castlePossibilities.add(new int[]{this.position[0],2});
                }
            }

        }

    }

}