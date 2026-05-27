package object_classes;

import object_classes.pieces.*;

import java.util.ArrayList;
import java.util.HashMap;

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
    public String blackPlayer;
    public boolean blackCheck = false;

    // saves last 8 moves, 4w, 4b, in the following format: 'getFormattedName__yx'
    public HashMap<Piece, int[]> lastMoves = new HashMap<>();


    /**
     * Constructor for the class, calls board initialization by default
     */
    public Board(){

        whitePlayer = "Marco";
        blackPlayer = "Amaury";

        initializeBoard();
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

        Rook blackRook1 = new Rook(boardPiecesPositions, "black", new int[]{0,0});
        Knight blackKnight1 = new Knight(boardPiecesPositions, "black", new int[]{0,1});
        Bishop blackBishop1 = new Bishop(boardPiecesPositions, "black", new int[]{0,2});
        Queen blackQueen = new Queen(boardPiecesPositions, "black", new int[]{0,3});
        King blackKing = new King(boardPiecesPositions, "black", new int[]{0,4});
        Bishop blackBishop2 = new Bishop(boardPiecesPositions, "black", new int[]{0,5});
        Knight blackKnight2 = new Knight(boardPiecesPositions, "black", new int[]{0,6});
        Rook blackRook2 = new Rook(boardPiecesPositions, "black", new int[]{0,7});

        Pawn blackPawn1 = new Pawn(boardPiecesPositions, "black", new int[]{1,0});
        Pawn blackPawn2 = new Pawn(boardPiecesPositions, "black", new int[]{1,1});
        Pawn blackPawn3 = new Pawn(boardPiecesPositions, "black", new int[]{1,2});
        Pawn blackPawn4 = new Pawn(boardPiecesPositions, "black", new int[]{1,3});
        Pawn blackPawn5 = new Pawn(boardPiecesPositions, "black", new int[]{1,4});
        Pawn blackPawn6 = new Pawn(boardPiecesPositions, "black", new int[]{1,5});
        Pawn blackPawn7 = new Pawn(boardPiecesPositions, "black", new int[]{1,6});
        Pawn blackPawn8 = new Pawn(boardPiecesPositions, "black", new int[]{1,7});

        Pawn whitePawn1 = new Pawn(boardPiecesPositions, "white", new int[]{6,0});
        Pawn whitePawn2 = new Pawn(boardPiecesPositions, "white", new int[]{6,1});
        Pawn whitePawn3 = new Pawn(boardPiecesPositions, "white", new int[]{6,2});
        Pawn whitePawn4 = new Pawn(boardPiecesPositions, "white", new int[]{6,3});
        Pawn whitePawn5 = new Pawn(boardPiecesPositions, "white", new int[]{6,4});
        Pawn whitePawn6 = new Pawn(boardPiecesPositions, "white", new int[]{6,5});
        Pawn whitePawn7 = new Pawn(boardPiecesPositions, "white", new int[]{6,6});
        Pawn whitePawn8 = new Pawn(boardPiecesPositions, "white", new int[]{6,7});

        Rook whiteRook1 = new Rook(boardPiecesPositions, "white", new int[]{7,0});
        Knight whiteKnight1 = new Knight(boardPiecesPositions, "white", new int[]{7,1});
        Bishop whiteBishop1 = new Bishop(boardPiecesPositions, "white", new int[]{7,2});
        Queen whiteQueen = new Queen(boardPiecesPositions, "white", new int[]{7,3});
        King whiteKing = new King(boardPiecesPositions, "white", new int[]{7,4});
        Bishop whiteBishop2 = new Bishop(boardPiecesPositions, "white", new int[]{7,5});
        Knight whiteKnight2 = new Knight(boardPiecesPositions, "white", new int[]{7,6});
        Rook whiteRook2 = new Rook(boardPiecesPositions, "white", new int[]{7,7});

    }

    public void endGame() {

    }

    /**
     * helper for endGame
     * @return true if the players played same moves three times
      */
    private boolean tripleSameMove(){
        return true;
    }

    /**
     * Herlper for endGame
     * @return true if the king is dead
     */
    private boolean kingDead(){
        return true;
    }

}