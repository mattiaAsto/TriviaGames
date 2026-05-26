package object_classes;

import object_classes.pieces.*;

import java.util.ArrayList;

/**
 * Class to have control of the whole board, stores pieces positions
 */

public class Board {

    public Piece[][] boardPiecesPositions = new Piece[8][8];

    public ArrayList<Piece> whiteEatenPieces = new ArrayList<>();
    public ArrayList<Piece> blackEatenPieces = new ArrayList<>();

    public String whitePlayer;
    public boolean whiteCheck = false;
    public String blackPlayer;
    public boolean blackCheck = false;

    public Board(){

        whitePlayer = "Marco";
        blackPlayer = "Amaury";

        initializeBoard();
    }

    public Piece getPceFromPosition(int y, int x){
        return boardPiecesPositions[y][x];
    }


    public void initializeBoard(){

        Rook blackRook1 = new Rook("black", new int[]{0,0});
        boardPiecesPositions[0][0] = blackRook1;
        Knight blackKnight1 = new Knight("black", new int[]{0,1});
        boardPiecesPositions[0][1] = blackKnight1;
        Bishop blackBishop1 = new Bishop("black", new int[]{0,2});
        boardPiecesPositions[0][2] = blackBishop1;
        Queen blackQueen = new Queen("black", new int[]{0,3});
        boardPiecesPositions[0][3] = blackQueen;
        King blackKing = new King("black", new int[]{0,4});
        boardPiecesPositions[0][4] = blackKing;
        Bishop blackBishop2 = new Bishop("black", new int[]{0,5});
        boardPiecesPositions[0][5] = blackBishop2;
        Knight blackKnight2 = new Knight("black", new int[]{0,6});
        boardPiecesPositions[0][6] = blackKnight2;
        Rook blackRook2 = new Rook("black", new int[]{0,7});
        boardPiecesPositions[0][7] = blackRook2;

        Pawn blackPawn1 = new Pawn("black", new int[]{1,0});
        boardPiecesPositions[1][0] = blackPawn1;
        Pawn blackPawn2 = new Pawn("black", new int[]{1,1});
        boardPiecesPositions[1][1] = blackPawn2;
        Pawn blackPawn3 = new Pawn("black", new int[]{1,2});
        boardPiecesPositions[1][2] = blackPawn3;
        Pawn blackPawn4 = new Pawn("black", new int[]{1,3});
        boardPiecesPositions[1][3] = blackPawn4;
        Pawn blackPawn5 = new Pawn("black", new int[]{1,4});
        boardPiecesPositions[1][4] = blackPawn5;
        Pawn blackPawn6 = new Pawn("black", new int[]{1,5});
        boardPiecesPositions[1][5] = blackPawn6;
        Pawn blackPawn7 = new Pawn("black", new int[]{1,6});
        boardPiecesPositions[1][6] = blackPawn7;
        Pawn blackPawn8 = new Pawn("black", new int[]{1,7});
        boardPiecesPositions[1][7] = blackPawn8;

        Pawn whitePawn1 = new Pawn("white", new int[]{6,0});
        boardPiecesPositions[6][0] = whitePawn1;
        Pawn whitePawn2 = new Pawn("white", new int[]{6,1});
        boardPiecesPositions[6][1] = whitePawn2;
        Pawn whitePawn3 = new Pawn("white", new int[]{6,2});
        boardPiecesPositions[6][2] = whitePawn3;
        Pawn whitePawn4 = new Pawn("white", new int[]{6,3});
        boardPiecesPositions[6][3] = whitePawn4;
        Pawn whitePawn5 = new Pawn("white", new int[]{6,4});
        boardPiecesPositions[6][4] = whitePawn5;
        Pawn whitePawn6 = new Pawn("white", new int[]{6,5});
        boardPiecesPositions[6][5] = whitePawn6;
        Pawn whitePawn7 = new Pawn("white", new int[]{6,6});
        boardPiecesPositions[6][6] = whitePawn7;
        Pawn whitePawn8 = new Pawn("white", new int[]{6,7});
        boardPiecesPositions[6][7] = whitePawn8;

        Rook whiteRook1 = new Rook("white", new int[]{7,0});
        boardPiecesPositions[7][0] = whiteRook1;
        Knight whiteKnight1 = new Knight("white", new int[]{7,1});
        boardPiecesPositions[7][1] = whiteKnight1;
        Bishop whiteBishop1 = new Bishop("white", new int[]{7,2});
        boardPiecesPositions[7][2] = whiteBishop1;
        Queen whiteQueen = new Queen("white", new int[]{7,3});
        boardPiecesPositions[7][3] = whiteQueen;
        King whiteKing = new King("white", new int[]{7,4});
        boardPiecesPositions[7][4] = whiteKing;
        Bishop whiteBishop2 = new Bishop("white", new int[]{7,5});
        boardPiecesPositions[7][5] = whiteBishop2;
        Knight whiteKnight2 = new Knight("white", new int[]{7,6});
        boardPiecesPositions[7][6] = whiteKnight2;
        Rook whiteRook2 = new Rook("white", new int[]{7,7});
        boardPiecesPositions[7][7] = whiteRook2;



    }

    public void endGame() {

    }

    // helper for endGame
    private boolean tripleSameMove(){
        return true;
    }

    // helper for endGame
    private boolean kingDead(){
        return true;
    }

}
