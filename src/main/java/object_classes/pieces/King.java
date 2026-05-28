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

        boolean classicMove = true;
        for (int[] move : this.castlePossibilities) {
            if (Arrays.equals(move, target)) {

                board.boardPiecesPositions[this.position[0]][this.position[1]] = null;
                this.position = new int[]{target[0], target[1]};
                board.boardPiecesPositions[target[0]][target[1]] = this;

                if(target[1] == 6) {
                    board.boardPiecesPositions[target[0]][7].position = new int[]{target[0], 5};
                    board.boardPiecesPositions[target[0]][5] = board.boardPiecesPositions[target[0]][7];
                    board.boardPiecesPositions[target[0]][7] = null;
                }

                if(target[1] == 1) {
                    board.boardPiecesPositions[target[0]][0].position = new int[]{target[0], 2};
                    board.boardPiecesPositions[target[0]][2] = board.boardPiecesPositions[target[0]][0];
                    board.boardPiecesPositions[target[0]][0] = null;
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
                for(int i = -3 ; i< 0; i++){
                    if (board.boardPiecesPositions[this.position[0]][this.position[1]+i] != null || !checkUnderCheck(board, this.color, new int[] {this.position[0],this.position[1]+i}).isEmpty() ){
                        leftCastle = false;
                        break;
                    }
                }


                if( leftCastle && board.boardPiecesPositions[this.position[0]][0]instanceof Rook rook && board.boardPiecesPositions[this.position[0]][0].color.equalsIgnoreCase(this.color)){
                    System.out.println("hello");
                    this.castlePossibilities.add(new int[]{this.position[0],1});
                }
        }
        System.out.println("print king possibilities");
        for (int[] element : castlePossibilities) {
            System.out.println(Arrays.toString(element));
        }
    }

}