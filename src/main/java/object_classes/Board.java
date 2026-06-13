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
    public ArrayList<Piece[][]> allPosition = new ArrayList<>();

    public ArrayList<Piece> whiteEatenPieces = new ArrayList<>();
    public ArrayList<Piece> blackEatenPieces = new ArrayList<>();

    // saves the moves
    public ArrayList<Object[]> lastMoves = new ArrayList<>();

    public boolean whiteCheck = false;
    public boolean whiteCheckMate = false;
    public int[] whiteKingPos = new int[2];
    public boolean whiteCastle = true;

    public boolean blackCheck = false;
    public boolean blackCheckMate = false;
    public int[] blackKingPos = new int[2];
    public boolean blackCastle = true;

    public boolean draw = false;

    /**
     * Constructor for the class, calls board initialization by default
     */
    public Board(boolean default_) {
        // Logic needed to initialize with a special case
        if (default_) {
            initializeBoard();
        } else {
            initializeEmptyBoard();
        }
    }

    /**
     * Check after each move to see if there is a check, checkmate, or draw
     *
     * @param board : array containing the chessboard and the pieces
     */
    public static void controlCheck(Board board) {
        // Réinitialiser les flags de checkmate AU DÉBUT
        board.whiteCheckMate = false;
        board.blackCheckMate = false;

        board.whiteCheck = !Piece.checkUnderCheck(board, "white", board.whiteKingPos).isEmpty();
        board.blackCheck = !Piece.checkUnderCheck(board, "black", board.blackKingPos).isEmpty();

        kingDead(board, "white");
        kingDead(board, "black");

        draw(board, "white");
        draw(board, "black");
        tripleSamePosition(board);
        fiftyMove(board);

    }

    /**
     * helper for endGame - Checks whether the same move has been played three times (three-move rule)
     */
    private static void tripleSamePosition(Board board) {
        // The board created for the "replay" has empty allPositions, if its empty skip the logic
        if (board.allPosition.isEmpty()) {
            return;
        }
        Piece[][] positionActuelle = board.allPosition.getLast();

        int compteur = 0;

        for (Piece[][] anciennePosition : board.allPosition) {
            if (Arrays.deepEquals(positionActuelle, anciennePosition)) {
                compteur++;
            }
        }
        if (compteur >= 3) {
            board.draw = true;
        }
    }

    /**
     * Helper for endGame
     *
     * @return true if the king is dead
     */
    private static void kingDead(Board board, String color) {

        ArrayList<Piece> dangerousPiece = new ArrayList<>();
        ArrayList<int[]> protectCase = new ArrayList<>();

        boolean checkMate = false;
        int x = 0;
        int y = 0;
        int max;
        int min;

        if (color.equalsIgnoreCase("white") && board.whiteCheck) {
            x = board.whiteKingPos[0];
            y = board.whiteKingPos[1];

        } else if (color.equalsIgnoreCase("black") && board.blackCheck) {
            x = board.blackKingPos[0];
            y = board.blackKingPos[1];

        } else {
            return;
        }

        dangerousPiece = Piece.checkUnderCheck(board, color, color.equalsIgnoreCase("white") ? board.whiteKingPos : board.blackKingPos);

        if (board.boardPiecesPositions[x][y] == null) {
            return;
        }

        // Calculer les mouvements LÉGAUX du roi SANS modifier ses possibilities
        board.boardPiecesPositions[x][y].checkPossibilities(board, false);
        ArrayList<int[]> kingLegalMoves = Piece.legalMove(board.boardPiecesPositions[x][y].possibilities, board, board.boardPiecesPositions[x][y]);

        // Si roi sans mouvement
        if (kingLegalMoves.isEmpty()) {

            if (dangerousPiece.size() >= 2) {
                checkMate = true;

            } else if (dangerousPiece.size() == 1) {
                // Vérifier si on peut capturer la pièce qui attaque
                boolean canCapture = false;

                for (Piece[] row : board.boardPiecesPositions) {
                    for (Piece piece : row) {
                        if (piece != null && piece.color.equalsIgnoreCase(color)) {
                            piece.checkPossibilities(board, false);
                            ArrayList<int[]> legalMovesForPiece = Piece.legalMove(piece.possibilities, board, piece);

                            for (int[] move : legalMovesForPiece) {
                                if (move[0] == dangerousPiece.get(0).position[0] && move[1] == dangerousPiece.get(0).position[1]) {
                                    canCapture = true;
                                    break;
                                }
                            }
                            if (canCapture) break;
                        }
                    }
                    if (canCapture) break;
                }

                if (!canCapture) {

                    if (dangerousPiece.get(0).getClass().getSimpleName().equals("Knight")) {
                        checkMate = true;
                    } else {
                        // Chercher les cases entre le roi et l'attaquant
                        if (dangerousPiece.get(0).position[0] == x) {
                            if (dangerousPiece.get(0).position[1] > y) {
                                min = y;
                                max = dangerousPiece.get(0).position[1];
                            } else {
                                min = dangerousPiece.get(0).position[1];
                                max = y;
                            }
                            for (int i = min + 1; i < max; i++) {
                                protectCase.add(new int[]{x, i});
                            }

                        } else if (dangerousPiece.get(0).position[1] == y) {
                            if (dangerousPiece.get(0).position[0] > x) {
                                min = x;
                                max = dangerousPiece.get(0).position[0];
                            } else {
                                min = dangerousPiece.get(0).position[0];
                                max = x;
                            }
                            for (int i = min + 1; i < max; i++) {
                                protectCase.add(new int[]{i, y});
                            }

                        } else {
                            // Diagonale
                            int dx = (dangerousPiece.get(0).position[0] > x) ? 1 : -1;
                            int dy = (dangerousPiece.get(0).position[1] > y) ? 1 : -1;
                            int cx = x + dx;
                            int cy = y + dy;

                            while (cx != dangerousPiece.get(0).position[0]) {
                                protectCase.add(new int[]{cx, cy});
                                cx += dx;
                                cy += dy;
                            }
                        }

                        // Vérifier si on peut bloquer
                        checkMate = true;
                        if (!protectCase.isEmpty()) {

                            for (Piece[] row : board.boardPiecesPositions) {
                                for (Piece piece : row) {
                                    if (piece != null && piece.color.equalsIgnoreCase(color)) {
                                        piece.checkPossibilities(board, true);
                                        ArrayList<int[]> legalMovesForPiece = Piece.legalMove(piece.possibilities, board, piece);

                                        for (int[] pos : protectCase) {
                                            for (int[] move : legalMovesForPiece) {
                                                if (move[0] == pos[0] && move[1] == pos[1]) {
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

        if (checkMate) {
            if (color.equalsIgnoreCase("white")) {
                board.whiteCheckMate = true;
            } else {
                board.blackCheckMate = true;
            }
        }
    }

    /**
     * Check if it's a draw (not in check but with no legal moves)
     *
     * @param board : array containing the chessboard and the pieces
     * @param color : color of the player
     */
    public static void draw(Board board, String color) {
        if ((color.equalsIgnoreCase("white") && !board.whiteCheck) || (color.equalsIgnoreCase("black") && !board.blackCheck)) {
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
     *
     * @param board : array containing the chessboard and the pieces
     */
    public static void fiftyMove(Board board) {
        if (board.lastMoves.size() >= 50) {
            Object[] infolastMove;
            for (int i = 0; i < 50; i++) {
                infolastMove = board.lastMoves.get(board.lastMoves.size() - 1 - i);

                if (infolastMove[2] != null || !infolastMove[3].equals("")) {
                    board.draw = false;
                    break;
                }
            }
        }

    }

    /**
     * Method used for temrinal debugging, prints out the status of the board
     */
    public void printBoard() {
        for (int i = 0; i < 8; i++) {
            for (int j = 0; j < 8; j++) {
                if (getPceFromPosition(i, j) == null) {
                    System.out.print("[----]");
                } else {
                    System.out.print("[" + getPceFromPosition(i, j).getFormattedName() + "]");
                }
                if (j == 7) {
                    System.out.print("\n");
                }
            }
        }
    }

    /**
     * Method needed in the bot logic, creating a copy is necesary because .clone vould create a shallow and not deep copy
     *
     * @return The new Board object
     */
    //(Yess dear prof, I had to read some stackExcange to realise why every time i was cloning a board the wohole thing was bugging"
    public Board copyOfBoard() {
        Board copiedBoard = new Board(false);


        copiedBoard.whiteCheck = this.whiteCheck;
        copiedBoard.blackCheck = this.blackCheck;
        copiedBoard.whiteKingPos = this.whiteKingPos.clone();
        copiedBoard.blackKingPos = this.blackKingPos.clone();
        copiedBoard.whiteCastle = this.whiteCastle;
        copiedBoard.blackCastle = this.blackCastle;

        for (int i = 0; i < 8; i++) {
            for (int j = 0; j < 8; j++) {
                Piece toCopy = this.getPceFromPosition(i, j);
                if (toCopy == null) continue;

                int[] pos = toCopy.position.clone();
                String color = toCopy.color;
                Piece[][] b = copiedBoard.boardPiecesPositions;

                copiedBoard.boardPiecesPositions[i][j] = switch (toCopy.getClass().getSimpleName()) {
                    case "Pawn" -> new Pawn(b, color, pos);
                    case "Queen" -> new Queen(b, color, pos);
                    case "Bishop" -> new Bishop(b, color, pos);
                    case "Knight" -> new Knight(b, color, pos);
                    case "King" -> new King(b, color, pos);
                    case "Rook" -> new Rook(b, color, pos);
                    default -> null;
                };
            }
        }

        return copiedBoard;
    }

    /**
     * Method to fill the board at the beginning of each game
     * Called in the constructor of the class
     */
    public void initializeBoard() {

        Rook blackRook1 = new Rook(boardPiecesPositions, "black", new int[]{0, 0});
        Knight blackKnight1 = new Knight(boardPiecesPositions, "black", new int[]{0, 1});
        Bishop blackBishop1 = new Bishop(boardPiecesPositions, "black", new int[]{0, 2});
        Queen blackQueen = new Queen(boardPiecesPositions, "black", new int[]{0, 3});
        King blackKing = new King(boardPiecesPositions, "black", new int[]{0, 4});
        blackKingPos = blackKing.position;
        Bishop blackBishop2 = new Bishop(boardPiecesPositions, "black", new int[]{0, 5});
        Knight blackKnight2 = new Knight(boardPiecesPositions, "black", new int[]{0, 6});
        Rook blackRook2 = new Rook(boardPiecesPositions, "black", new int[]{0, 7});


        for (int i = 0; i < 8; i++) {
            new Pawn(boardPiecesPositions, "black", new int[]{1, i});
        }

        for (int i = 0; i < 8; i++) {
            new Pawn(boardPiecesPositions, "white", new int[]{6, i});
        }

        Rook whiteRook1 = new Rook(boardPiecesPositions, "white", new int[]{7, 0});
        Knight whiteKnight1 = new Knight(boardPiecesPositions, "white", new int[]{7, 1});
        Bishop whiteBishop1 = new Bishop(boardPiecesPositions, "white", new int[]{7, 2});
        Queen whiteQueen = new Queen(boardPiecesPositions, "white", new int[]{7, 3});
        King whiteKing = new King(boardPiecesPositions, "white", new int[]{7, 4});
        whiteKingPos = whiteKing.position;
        Bishop whiteBishop2 = new Bishop(boardPiecesPositions, "white", new int[]{7, 5});
        Knight whiteKnight2 = new Knight(boardPiecesPositions, "white", new int[]{7, 6});
        Rook whiteRook2 = new Rook(boardPiecesPositions, "white", new int[]{7, 7});

    }

    /**
     * Initializhe a specific board for testing mode
     */
    public void initializeEmptyBoard() {
    }

    /**
     * This méthode allows you to go back after a move.
     * Code partially generated by Gemini
     *
     */
    public ArrayList<Object[]> reverseLastMoves() {
        ArrayList<Object[]> newArrayList = new ArrayList<>();
        for (int i = 0; i < lastMoves.size(); i++) {
            newArrayList.add(lastMoves.get(lastMoves.size() - i - 1));
        }

        return newArrayList;
    }

    /**
     * This method allows you to move backward on the board after a move
     *
     * @return: the color of the next player
     */
    public String undoMove() {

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

            if (infoMove.equalsIgnoreCase("enPassant")) {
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

            } else if (infoMove.equalsIgnoreCase("castle")) {
                this.boardPiecesPositions[startPos[0]][startPos[1]] = piece;
                piece.position = new int[]{startPos[0], startPos[1]};
                this.boardPiecesPositions[target[0]][target[1]] = null;


                if (boardPiecesPositions[startPos[0]][startPos[1]].getClass().getSimpleName().equals("King")) {
                    piece = boardPiecesPositions[startPos[0]][startPos[1]];

                    if (boardPiecesPositions[startPos[0]][startPos[1]].color.equalsIgnoreCase("white")) {
                        whiteKingPos = new int[]{piece.position[0], piece.position[1]};
                        whiteCastle = true;
                    } else if (boardPiecesPositions[startPos[0]][startPos[1]].color.equalsIgnoreCase("black")) {
                        blackKingPos = new int[]{piece.position[0], piece.position[1]};
                        blackCastle = true;
                    }
                }

                undoMove();


            } else {
                this.boardPiecesPositions[startPos[0]][startPos[1]] = piece;
                piece.position = new int[]{startPos[0], startPos[1]};
                this.boardPiecesPositions[target[0]][target[1]] = capturedPiece;
            }

            if (capturedPiece != null) {
                if (capturedPiece.color.equalsIgnoreCase("white")) {
                    whiteEatenPieces.remove(whiteEatenPieces.size() - 1);
                } else {
                    blackEatenPieces.remove(blackEatenPieces.size() - 1);
                }
            }

            colorPieceUndone = (piece.color.equals("white")) ? "black" : "white";
        }

        // controlCheck réinitialise les flags et appelle kingDead automatiquement
        Board.controlCheck(this);
        if (!allPosition.isEmpty()) {
            allPosition.removeLast();
        }
        return colorPieceUndone;
    }

    /**
     * This method allows you to watch the match replay at the end of the game
     */
    public void doMoveOnReplay(int index, ArrayList<Object[]> lastMoves1) {

        Object[] move = lastMoves1.get(index);

        int[] start = (int[]) move[1];
        String infoMove = (String) move[3];
        int[] target = (int[]) move[4];

        if (infoMove != null && infoMove.equalsIgnoreCase("promotion")) {
            Piece promotedPieceSample = (Piece) move[0];
            String promotedType = promotedPieceSample.getClass().getSimpleName();
            String color = promotedPieceSample.color;
            int[] promotionPos = new int[]{target[0], target[1]};

            this.boardPiecesPositions[promotionPos[0]][promotionPos[1]] = null;
            switch (promotedType) {
                case "Queen" -> new Queen(this.boardPiecesPositions, color, promotionPos);
                case "Rook" -> new Rook(this.boardPiecesPositions, color, promotionPos);
                case "Bishop" -> new Bishop(this.boardPiecesPositions, color, promotionPos);
                case "Knight" -> new Knight(this.boardPiecesPositions, color, promotionPos);
                default -> {
                }
            }

            Board.controlCheck(this);
            return;
        }

        Piece piece = this.getPceFromPosition(start[0], start[1]);
        if (piece != null) {
            if (infoMove != null && infoMove.equalsIgnoreCase("enPassant")) {
                Piece.doneMove(this, piece, target, false);
                Piece capturedPiece = (Piece) move[2];
                if (capturedPiece != null) {
                    int[] capturePos = capturedPiece.position;
                    this.boardPiecesPositions[capturePos[0]][capturePos[1]] = null;
                    if (capturedPiece.color.equalsIgnoreCase("white")) {
                        this.whiteEatenPieces.add(capturedPiece);
                    } else {
                        this.blackEatenPieces.add(capturedPiece);
                    }
                }
            } else if (infoMove != null && infoMove.equalsIgnoreCase("castle")) {
                Piece.doneMove(this, piece, target, false);
                int row = start[0];
                if (target[1] == 6) {
                    Piece rook = this.getPceFromPosition(row, 7);
                    if (rook != null) {
                        this.boardPiecesPositions[row][7] = null;
                        rook.position = new int[]{row, 5};
                        this.boardPiecesPositions[row][5] = rook;
                    }
                } else if (target[1] == 2) {
                    Piece rook = this.getPceFromPosition(row, 0);
                    if (rook != null) {
                        this.boardPiecesPositions[row][0] = null;
                        rook.position = new int[]{row, 3};
                        this.boardPiecesPositions[row][3] = rook;
                    }
                }
            } else {
                Piece.doneMove(this, piece, target, false);
            }
            Board.controlCheck(this);
        }


    }

    /**
     * @param y row number
     * @param x column number
     * @return the piece in the demanded position
     *
     */
    public Piece getPceFromPosition(int y, int x) {
        return this.boardPiecesPositions[y][x];
    }


}