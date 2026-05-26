package object_classes;

import object_classes.pieces.Bishop;

import java.util.ArrayList;

/**
 * Class to have control of the whole board, stores pieces positions
 */

public class Board {

    public Piece[][] boardPiecesPositions = new Piece[8][8];

    public ArrayList<Piece> whiteEatenPieces = new ArrayList<>();
    public ArrayList<Piece> blackEatenPieces = new ArrayList<>();

    public String whitePlayer;
    public String blackPlayer;

    public Board(){
    }


    public void initializeBoard(){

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
