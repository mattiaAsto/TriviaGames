package object_classes.pieces;

import object_classes.Board;
import object_classes.Piece;

import java.util.ArrayList;
import java.util.Arrays;

public class King extends Piece {
    public boolean castle;
    ArrayList<int[]> castlePossibilities = new ArrayList<>();

    public King(Piece[][] board,String color, int[] position){
        super(board,color, position);
        this.castle = true;


    }

    @Override
    public void move(Board board, int[] target) {
        int[] copyPosition;
        Object[] saveMove;

        boolean classicMove = true;
        for (int[] move : this.castlePossibilities) {
            if (Arrays.equals(move, target)) {
                doneMove(board,this, target,true);



                if(target[1] == 6) {

                    doneMove(board,board.boardPiecesPositions[target[0]][7], new int[]{this.position[0],5}, true);
                }

                if(target[1] == 2) {
                    doneMove(board,board.boardPiecesPositions[target[0]][0], new int[]{this.position[0],3},true);
                }

                classicMove = false;

            }
        }

        if(classicMove) {
            super.move(board, target);
        }

        if(this.color.equalsIgnoreCase("white")){
               board.whiteKingPos = this.position;
               this.castle = false; // ✅ directement accessible
        } else {
               board.blackKingPos = this.position;
               this.castle = false;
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

        if(this.castle ){

            boolean rightCastle = true;
            boolean leftCastle = true;


                // right castle
                for(int i = 1 ; i<3; i++){
                    if (board.boardPiecesPositions[this.position[0]][this.position[1]+i] != null || !checkUnderCheck(board, this.color, new int[] {this.position[0],this.position[1]+i}).isEmpty() ){
                       rightCastle = false;
                        break;
                    }
                }
                if(rightCastle && board.boardPiecesPositions[this.position[0]][7]instanceof Rook rook && board.boardPiecesPositions[this.position[0]][7].color.equalsIgnoreCase(this.color)){
                    this.castlePossibilities.add(new int[]{this.position[0],6});
                }

                // left castle
            if(board.boardPiecesPositions[this.position[0]][2]== null) {
                for (int i = -2; i < 0; i++) {
                    if (board.boardPiecesPositions[this.position[0]][this.position[1] + i] != null || !checkUnderCheck(board, this.color, new int[]{this.position[0], this.position[1] + i}).isEmpty()) {
                        leftCastle = false;
                        break;
                    }
                }
            }else{
                leftCastle = false;
            }


                if( leftCastle && board.boardPiecesPositions[this.position[0]][0]instanceof Rook rook && board.boardPiecesPositions[this.position[0]][0].color.equalsIgnoreCase(this.color)){

                    this.castlePossibilities.add(new int[]{this.position[0],2});
                }
        }

    }

}