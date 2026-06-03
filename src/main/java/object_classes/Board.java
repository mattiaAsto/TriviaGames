package object_classes;

import object_classes.pieces.*;

import java.util.ArrayList;
import java.util.Arrays;

/**
 * Class to have control of the whole board, stores pieces positions
 *
 */

public class Board {

    public Piece[][] boardPiecesPositions = new Piece[8][8];

    public ArrayList<Piece> whiteEatenPieces = new ArrayList<>();
    public ArrayList<Piece> blackEatenPieces = new ArrayList<>();

    public String whitePlayer;
    public boolean whiteCheck = false;
    public boolean whiteCheckMate = false;
    public int[] whiteKingPos = new int[2];
    public boolean whiteCastle = true;

    public String blackPlayer;
    public boolean blackCheck = false;
    public boolean blackCheckMate = false;
    public int[] blackKingPos = new int[2];
    public boolean blackCastle = true;

    public boolean draw = false;



    // saves  moves, 4w, 4b, in the following format: 'getFormattedName__yx'
    public ArrayList<Object[]> lastMoves = new ArrayList<>();


    /**
     * Constructor for the class, calls board initialization by default
     */
    public Board(boolean default_){


        if (default_){
            initializeBoard();
        }else{
            initializeBoardPromotionReady();
        }
    }

    /**
     *
     * @param y row number
     * @param x column number
     * @return the piece in the demanded position
     *
     */
    public Piece getPceFromPosition(int y, int x){
        return boardPiecesPositions[y][x];
    }

    /**
     * Method to fill the board at the beginning of each game
     * Called in the constructor of the class
     */
    public void initializeBoard(){

        new Rook(boardPiecesPositions, "black", new int[]{0,0});
        new Knight(boardPiecesPositions, "black", new int[]{0,1});
        new Bishop(boardPiecesPositions, "black", new int[]{0,2});
        new Queen(boardPiecesPositions, "black", new int[]{0,3});
        new King(boardPiecesPositions, "black", new int[]{0,4});
        blackKingPos = boardPiecesPositions[0][4].position;
        new Bishop(boardPiecesPositions, "black", new int[]{0,5});
        new Knight(boardPiecesPositions, "black", new int[]{0,6});
        new Rook(boardPiecesPositions, "black", new int[]{0,7});


        for (int i = 0; i < 8; i++){
            new Pawn(boardPiecesPositions, "black", new int[]{1,i});
        }

        for (int i = 0; i < 8; i++){
            new Pawn(boardPiecesPositions, "white", new int[]{6,i});
        }

        new Rook(boardPiecesPositions, "white", new int[]{7,0});
        new Knight(boardPiecesPositions, "white", new int[]{7,1});
        new Bishop(boardPiecesPositions, "white", new int[]{7,2});
        new Queen(boardPiecesPositions, "white", new int[]{7,3});
        new King(boardPiecesPositions, "white", new int[]{7,4});
        whiteKingPos = boardPiecesPositions[7][4].position;
        new Bishop(boardPiecesPositions, "white", new int[]{7,5});
        new Knight(boardPiecesPositions, "white", new int[]{7,6});
        new Rook(boardPiecesPositions, "white", new int[]{7,7});

    }

    /**
     * Helper fonction intiziale for pawn
     */
    public void initializeBoardPromotionReady(){
        Pawn pawn = new Pawn(boardPiecesPositions, "white", new int[]{1,0});

    }

    /**
     *
     * @return
     */
    public ArrayList<Object[]> reverseLastMoves(){
        ArrayList<Object[]> newArrayList = new ArrayList<>();
        for (int i = 0; i < lastMoves.size(); i++){
            newArrayList.add(lastMoves.get(lastMoves.size() - i - 1));
        }

        return newArrayList;
    }

    /**
     * This method allows you to watch the match replay at the end of the game
     */
    public void doMoveOnReplay(){

        // value to return, needed in the board rendering logic to give turn to the right player
        // black by default, in case no undo is possible, the turn is white

        if (this.lastMoves != null && !this.lastMoves.isEmpty()) {
            Object[] lastMove = this.lastMoves.remove(this.lastMoves.size() - 1);

            Piece piece = (Piece) lastMove[0];
            int[] target = (int[]) lastMove[1];
            int[] startPos = (int[]) lastMove[4];
            Piece capturedPiece = (Piece) lastMove[2];
            String infoMove = (String) lastMove[3];

            if(infoMove.equalsIgnoreCase("enPassant")){
                // position

                this.boardPiecesPositions[target[0]][target[1]] = null;
                this.boardPiecesPositions[startPos[0]][startPos[1]] = piece;
                piece.position = new int[]{startPos[0], startPos[1]};

                this.boardPiecesPositions[capturedPiece.position[0]][capturedPiece.position[1]] = capturedPiece;


            } else if (infoMove.equalsIgnoreCase("promotion")) {
                // normalement c'est bon
                this.boardPiecesPositions[startPos[0]][startPos[1]] = capturedPiece;
                capturedPiece.position = new int[]{startPos[0], startPos[1]};
                this.boardPiecesPositions[target[0]][target[1]] = null;
                // To undo a promotion, the function needs to run twice,
                // once on the promotion,
                // once on putting piece at previous position
                // Therefore the recursive call
                undoMove();

            }else if (infoMove.equalsIgnoreCase("castle")) {
                this.boardPiecesPositions[startPos[0]][startPos[1]] = piece;
                piece.position = new int[]{startPos[0], startPos[1]};
                this.boardPiecesPositions[target[0]][target[1]] = null;



                if(boardPiecesPositions[startPos[0]][startPos[1]].getClass().getSimpleName().equals("King")){
                    piece  = boardPiecesPositions[startPos[0]][startPos[1]];

                    if(boardPiecesPositions[startPos[0]][startPos[1]].color.equalsIgnoreCase("white")){
                        whiteKingPos = piece.position;
                        whiteCastle = true;
                    } else if (boardPiecesPositions[startPos[0]][startPos[1]].color.equalsIgnoreCase("black")) {
                        blackKingPos = piece.position;
                        blackCastle = true;
                    }
                }

                undoMove();



            }else {
                this.boardPiecesPositions[startPos[0]][startPos[1]] = piece;
                piece.position = new int[]{startPos[0], startPos[1]};
                this.boardPiecesPositions[target[0]][target[1]] = capturedPiece;
            }

            if(capturedPiece!= null){
                if(capturedPiece.color.equalsIgnoreCase("white")){
                    whiteEatenPieces.remove(whiteEatenPieces.size()-1);
                }else{
                    blackEatenPieces.remove(blackEatenPieces.size()-1);
                }
            }
        }
    }



    /**
     * This method allows you to move backward on the board after a move
     * @return: the color of the next player
     */
    public String undoMove(){

        // value to return, needed in the board rendering logic to give turn to the right player
        // black by default, in case no undo is possible, the turn is white
        String colorPieceUndone = "black";

        if (this.lastMoves != null && !this.lastMoves.isEmpty()) {
            Object[] lastMove = this.lastMoves.remove(this.lastMoves.size() - 1);

            Piece piece = (Piece) lastMove[0];
            int[] startPos = (int[]) lastMove[1];
            int[] target = piece.position;
            Piece capturedPiece = (Piece) lastMove[2];
            String infoMove = (String) lastMove[3];

            if(infoMove.equalsIgnoreCase("enPassant")){
                // position

                this.boardPiecesPositions[target[0]][target[1]] = null;
                this.boardPiecesPositions[startPos[0]][startPos[1]] = piece;
                piece.position = new int[]{startPos[0], startPos[1]};

                this.boardPiecesPositions[capturedPiece.position[0]][capturedPiece.position[1]] = capturedPiece;


            } else if (infoMove.equalsIgnoreCase("promotion")) {
                // normalement c'est bon
                this.boardPiecesPositions[startPos[0]][startPos[1]] = capturedPiece;
                capturedPiece.position = new int[]{startPos[0], startPos[1]};
                this.boardPiecesPositions[target[0]][target[1]] = null;
                // To undo a promotion, the function needs to run twice,
                // once on the promotion,
                // once on putting piece at previous position
                // Therefore the recursive call
                undoMove();

            }else if (infoMove.equalsIgnoreCase("castle")) {
                this.boardPiecesPositions[startPos[0]][startPos[1]] = piece;
                piece.position = new int[]{startPos[0], startPos[1]};
                this.boardPiecesPositions[target[0]][target[1]] = null;



                if(boardPiecesPositions[startPos[0]][startPos[1]].getClass().getSimpleName().equals("King")){
                    piece  = boardPiecesPositions[startPos[0]][startPos[1]];

                    if(boardPiecesPositions[startPos[0]][startPos[1]].color.equalsIgnoreCase("white")){
                        whiteKingPos = piece.position;
                        whiteCastle = true;
                    } else if (boardPiecesPositions[startPos[0]][startPos[1]].color.equalsIgnoreCase("black")) {
                        blackKingPos = piece.position;
                        blackCastle = true;
                    }
                }

                undoMove();



            }else {
                this.boardPiecesPositions[startPos[0]][startPos[1]] = piece;
                piece.position = new int[]{startPos[0], startPos[1]};
                this.boardPiecesPositions[target[0]][target[1]] = capturedPiece;
            }

            if(capturedPiece!= null){
                if(capturedPiece.color.equalsIgnoreCase("white")){
                    whiteEatenPieces.remove(whiteEatenPieces.size()-1);
                }else{
                    blackEatenPieces.remove(blackEatenPieces.size()-1);
                }
            }

            colorPieceUndone = (piece.color.equals("white")) ? "black" : "white";
        }

        // controlCheck réinitialise les flags et appelle kingDead automatiquement
        Board.controlCheck(this);
        return colorPieceUndone;
    }

    /**
     * Check after each move to see if there is a check, checkmate, or draw
     * @param board : array containing the chessboard and the pieces
     */
    public  static void controlCheck(Board board){

        board.whiteCheckMate = false;
        board.blackCheckMate = false;

        if (!Piece.checkUnderCheck(board, "white", board.whiteKingPos).isEmpty()) {
            board.whiteCheck = true;
        } else {
            board.whiteCheck = false;
        }
        if (!Piece.checkUnderCheck(board, "black", board.blackKingPos).isEmpty()) {
            board.blackCheck = true;
        } else {
            board.blackCheck = false;
        }

        kingDead(board,"white");
        kingDead(board, "black");

        draw(board,"white");
        draw(board,"black");
        tripleSameMove(board);
        fiftyMove(board);

    }

    /**
     * helper for endGame - Checks whether the same move has been played three times (three-move rule)
     * @param board : array containing the chessboard and the pieces
     */
    private static void tripleSameMove(Board board){
        if (board.lastMoves.size() < 6) {
            return; // Pas assez de coups pour une triple répétition
        }

        // Récupérer le dernier coup joué
        Object[] lastMove = board.lastMoves.get(board.lastMoves.size() - 1);
        Piece lastPiece = (Piece) lastMove[0];
        int[] lastStart = (int[]) lastMove[1];
        int[] lastTarget = lastPiece.position;
        String lastMoveInfo = (String) lastMove[3];


        String lastMoveSignature = lastStart[0] + "," + lastStart[1] + "->" + lastTarget[0] + "," + lastTarget[1] + ":" + lastMoveInfo;

        // Compter combien de fois ce même coup a été joué dans les 6 derniers coups
        int count = 0;
        int checkCount = Math.min(6, board.lastMoves.size());

        for (int i = board.lastMoves.size() - checkCount; i < board.lastMoves.size(); i++) {
            Object[] move = board.lastMoves.get(i);
            Piece piece = (Piece) move[0];
            int[] start = (int[]) move[1];
            int[] target = piece.position;
            String moveInfo = (String) move[3];

            String moveSignature = start[0] + "," + start[1] + "->" + target[0] + "," + target[1] + ":" + moveInfo;

            if (moveSignature.equals(lastMoveSignature)) {
                count++;
            }
        }

        // Si le même coup s'est répété 3 fois, c'est un nul
        if (count >= 3) {
            board.draw = true;
        }
    }

    /**
     * Helper for endGame
     * @return true if the king is dead
     */
    private static void kingDead(Board board, String color){

        ArrayList<Piece> dangerousPiece = new ArrayList<>();
        ArrayList<int[]> protectCase = new ArrayList<>();

        boolean checkMate = false;
        int x = 0;
        int y = 0;
        int max;
        int min;

        if(color.equalsIgnoreCase("white") && board.whiteCheck) {
            x = board.whiteKingPos[0];
            y = board.whiteKingPos[1];

        } else if(color.equalsIgnoreCase("black") && board.blackCheck) {
            x = board.blackKingPos[0];
            y = board.blackKingPos[1];

        } else {
            return;
        }

        dangerousPiece = Piece.checkUnderCheck(board, color, color.equalsIgnoreCase("white") ? board.whiteKingPos : board.blackKingPos);

        if(board.boardPiecesPositions[x][y] == null){
            return;
        }

        // Calculer les mouvements LÉGAUX du roi SANS modifier ses possibilities
        board.boardPiecesPositions[x][y].checkPossibilities(board, false);
        ArrayList<int[]> kingLegalMoves = Piece.legalMove(board.boardPiecesPositions[x][y].possibilities, board, board.boardPiecesPositions[x][y]);

        // Si roi sans mouvement
        if(kingLegalMoves.isEmpty()){

            if(dangerousPiece.size() >= 2){
                checkMate = true;

            } else if(dangerousPiece.size() == 1) {
                // Vérifier si on peut capturer la pièce qui attaque
                boolean canCapture = false;

                for(Piece[] row : board.boardPiecesPositions){
                    for(Piece piece : row){
                        if(piece != null && piece.color.equalsIgnoreCase(color)){
                            piece.checkPossibilities(board, false);
                            ArrayList<int[]> legalMovesForPiece = Piece.legalMove(piece.possibilities, board, piece);

                            for(int[] move : legalMovesForPiece){
                                if(move[0] == dangerousPiece.get(0).position[0] && move[1] == dangerousPiece.get(0).position[1]){
                                    canCapture = true;
                                    break;
                                }
                            }
                            if(canCapture) break;
                        }
                    }
                    if(canCapture) break;
                }

                if(!canCapture){

                    if(dangerousPiece.get(0).getClass().getSimpleName().equals("Knight")){
                        checkMate = true;
                    } else {
                        // Chercher les cases entre le roi et l'attaquant
                        if(dangerousPiece.get(0).position[0] == x){
                            if(dangerousPiece.get(0).position[1] > y){
                                min = y;
                                max = dangerousPiece.get(0).position[1];
                            } else {
                                min = dangerousPiece.get(0).position[1];
                                max = y;
                            }
                            for(int i = min+1; i < max; i++){
                                protectCase.add(new int[]{x, i});
                            }

                        } else if(dangerousPiece.get(0).position[1] == y){
                            if(dangerousPiece.get(0).position[0] > x){
                                min = x;
                                max = dangerousPiece.get(0).position[0];
                            } else {
                                min = dangerousPiece.get(0).position[0];
                                max = x;
                            }
                            for(int i = min+1; i < max; i++){
                                protectCase.add(new int[]{i, y});
                            }

                        } else {
                            // Diagonale
                            int dx = (dangerousPiece.get(0).position[0] > x) ? 1 : -1;
                            int dy = (dangerousPiece.get(0).position[1] > y) ? 1 : -1;
                            int cx = x + dx;
                            int cy = y + dy;

                            while(cx != dangerousPiece.get(0).position[0]){
                                protectCase.add(new int[]{cx, cy});
                                cx += dx;
                                cy += dy;
                            }
                        }

                        // Vérifier si on peut bloquer
                        checkMate = true;
                        if(!protectCase.isEmpty()){

                            for(Piece[] row : board.boardPiecesPositions){
                                for(Piece piece : row){
                                    if(piece != null && piece.color.equalsIgnoreCase(color)){
                                        piece.checkPossibilities(board, false);
                                        ArrayList<int[]> legalMovesForPiece = Piece.legalMove(piece.possibilities, board, piece);

                                        for(int[] pos : protectCase){
                                            for(int[] move : legalMovesForPiece){
                                                if(move[0] == pos[0] && move[1] == pos[1]){
                                                    checkMate = false;
                                                    return;
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        if(checkMate){
            if(color.equalsIgnoreCase("white")){
                board.whiteCheckMate = true;
            } else {
                board.blackCheckMate = true;
            }
        }
    }


    /**
     * Check if it's a draw (not in check but with no legal moves)
     * @param board : array containing the chessboard and the pieces
     * @param color : color of the player
     */
    public static void draw(Board board, String color) {
        if((color.equalsIgnoreCase("white") && !board.whiteCheck) ||(color.equalsIgnoreCase("black") && !board.blackCheck)){
            boolean hasMove = false;
            for (Piece[] row : board.boardPiecesPositions) {
                for (Piece piece : row) {
                    if (piece != null && piece.color.equalsIgnoreCase(color)) {
                        piece.checkPossibilities(board, true);
                        if (!piece.possibilities.isEmpty()) {
                            hasMove = true;
                            break;
                        }
                    }
                }
                if (hasMove) break;
            }
            if (!hasMove) {
                board.draw = true;
            }
        }

    }


    /**
     * If 50 moves pass without a piece being captured or promoted, then drwa
     * @param board : array containing the chessboard and the pieces
     */
    public  static void fiftyMove(Board board){
        if(board.lastMoves.size()>=50){
            Object[] infolastMove;
        for(int i = 0 ; i < 50; i++){
              infolastMove = board.lastMoves.get(-i);

              if(infolastMove[2]!= null ||  infolastMove[3]!= ""){
                  board.draw = false;
                  break;
              }
            }
        }

    }


}