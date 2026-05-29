package game_1;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.StackPane;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Objects;

import object_classes.Board;
import object_classes.Piece;
import org.json.JSONObject;

/**
 * Controller class for the JavaFX Chess Game.
 * Dynamically generates the 64 squares and places the 32 pieces for standalone UI testing.
 */
public class Game_1_Controller {

    // --- UI Components injected from FXML ---
    @FXML private GridPane chessBoard;
    @FXML private Label turnLabel;
    @FXML private FlowPane whiteDeadBox;
    @FXML private FlowPane blackDeadBox;
    @FXML private Label checkLabel;
    @FXML private Label checkMateLabel;

    // --- State Variables ---
    private static final int BOARD_SIZE = 8;
    private StackPane[][] squares = new StackPane[BOARD_SIZE][BOARD_SIZE];
    private StackPane selectedSquare = null;
    private boolean boardFlipped = false;

    private boolean useHelpPossibilities = true;
    private JSONObject jsonSettings = new JSONObject();

    // white always plays first
    private String lastPlayingColor = "black";

    Board board = new Board(true);

    @FXML
    public void initialize() {

        try {
            String content = new String(
                    Files.readAllBytes(
                            Paths.get("src/main/databases/settings.json")));
            jsonSettings = new JSONObject(content);

        }catch (IOException e){
            e.getStackTrace();
        }

        useHelpPossibilities = jsonSettings.getBoolean("useHelpers");

        resetBoardStyle();

        renderBoard(board.boardPiecesPositions);

    }

    @FXML
    protected void handleUndo(){
        lastPlayingColor = board.undoMove();
        resetBoardStyle();
        renderBoard(board.boardPiecesPositions);
        populateGraveyard();
    }

    @FXML
    protected void handleTie(){System.out.println("ciao");}

    @FXML
    protected void handleForfeit(){System.out.println("ciao");}



    /**
     * Dynamically generates the 64 chessboard squares and adds them to the FXML GridPane.
     */
    private void resetBoardStyle() {
        for (int row = 0; row < BOARD_SIZE; row++) {
            for (int col = 0; col < BOARD_SIZE; col++) {
                StackPane square = new StackPane();
                square.setPrefSize(80, 80); // Force square size

                // Calculate alternating background colors
                String baseStyle = ((row + col) % 2 == 0) ?
                        "-fx-background-color: #FFFFFF; -fx-border-color: #e0e0e0; -fx-border-width: 1px;" :
                        "-fx-background-color: #808080; -fx-border-color: #e0e0e0; -fx-border-width: 1px;";

                square.setStyle(baseStyle);
                square.setUserData(baseStyle); // Save base color for selection reset

                // Attach click event
                square.setOnMouseClicked(event -> handleSquareClick(square));

                // add to square 2d array
                squares[row][col] = square;
                chessBoard.add(square, col, row);

            }
        }
    }

    /**
     * Method to render the pieces on the board
     * @param piecesPositions 2d table with the positions
     */
    private void renderBoard(Piece [][] piecesPositions){

        //resetBoardStyle();

        String colorTurn = (lastPlayingColor.equals("white")) ? "Player turn: Black" : "Player turn: White";
        turnLabel.setText(colorTurn);

        checkLabel.setText("");
        if (board.whiteCheck){
            checkLabel.setText("White is checked");
        }
        if (board.blackCheck){
            checkLabel.setText("Black is checked");
        }

        checkMateLabel.setText("");
        if (board.whiteCheckMate){
            checkMateLabel.setText("White checkmate");
        }
        if (board.blackCheckMate){
            checkMateLabel.setText("Black checkmate");
        }

        for (int i = 0; i < BOARD_SIZE; i++){
            for (int j = 0; j < BOARD_SIZE; j++){

                if (piecesPositions[i][j] != null){
                    String imagePath = piecesPositions[i][j].getFormattedName() + ".png";
                    addPieceToSquare(i, j, imagePath);
                }

            }
        }

        populateGraveyard();
    }



    /**
     * Helper method to load a piece image and place it on a specific square.
     */
    private void addPieceToSquare(int row, int col, String imageName) {
        try {
            ImageView pieceView = new ImageView();
            pieceView.setFitWidth(60);
            pieceView.setFitHeight(60);
            pieceView.setPreserveRatio(true);

            Image img = new Image(Objects.requireNonNull(getClass().getResourceAsStream("pictures/" + imageName)));
            pieceView.setImage(img);

            if (jsonSettings.getBoolean("tabletMode") && imageName.contains("b_")){
                pieceView.setRotate(180);
            }


            squares[row][col].getChildren().add(pieceView);
        } catch (Exception e) {
            System.out.println("Image not found: pictures/" + imageName);
        }
    }

    /**
     * Handles the user inputs on the board
     */
    private void handleSquareClick(StackPane clickedSquare) {
        // CASE 1: No piece is currently selected, highlight border and possible positions
        if (selectedSquare == null) {
            if (!clickedSquare.getChildren().isEmpty()) {

                selectedSquare = clickedSquare;

                int y = GridPane.getRowIndex(clickedSquare);
                int x = GridPane.getColumnIndex(clickedSquare);

                Piece selectedPiece = board.getPceFromPosition(y, x);
                if (selectedPiece.color.equals(lastPlayingColor)){
                    selectedSquare = null;
                    return;
                }


                selectedPiece.checkPossibilities(board, true);

                // make the square border green
                String currentStyle = (String) clickedSquare.getUserData();
                clickedSquare.setStyle(currentStyle +
                        "-fx-border-color: #e0e0e0, #00FF00; " +
                        "-fx-border-width: 1px, 3px; " +
                        "-fx-border-insets: 0px, 5px;");


                ArrayList<int[]> piecePossibilities = selectedPiece.possibilities;

                // higlight possible target locations for the piece
                if (useHelpPossibilities){
                    for (int i = 0; i < piecePossibilities.size(); i++){
                        int y_square = piecePossibilities.get(i)[0];
                        int x_square = piecePossibilities.get(i)[1];

                        StackPane squareToHiglight = squares[y_square][x_square];

                        String bgColor = ((GridPane.getRowIndex(squareToHiglight) + GridPane.getColumnIndex(squareToHiglight)) % 2 == 0)
                                ? "#FFFFFF" : "#808080";

                        squareToHiglight.setStyle(
                                "-fx-background-color: " + bgColor + "; " +
                                        "-fx-border-color: #e0e0e0, #00FF00; " +
                                        "-fx-border-width: 1px, 3px; " +
                                        "-fx-border-insets: 0px, 5px;"
                        );
                    }

                }
            }
        }
        // CASE 2: A piece is already selected
        else {
            // Action A: Cancel selection
            if (clickedSquare == selectedSquare) {
                selectedSquare = null;
                resetBoardStyle();
                renderBoard(board.boardPiecesPositions);

            }
            // Action B: Move / Capture
            else {

                int y_target = GridPane.getRowIndex(clickedSquare);
                int x_target = GridPane.getColumnIndex(clickedSquare);

                int[] target = new int[]{y_target, x_target};

                int y = GridPane.getRowIndex(selectedSquare);
                int x = GridPane.getColumnIndex(selectedSquare);

                Piece selectedPiece = board.getPceFromPosition(y, x);

                selectedPiece.checkPossibilities(board, true);

                ArrayList<int[]> piecePossibilities = selectedPiece.possibilities;

                boolean targetIsAcceptable = false;
                for (int i = 0; i < piecePossibilities.size(); i++){
                    if (Arrays.equals(target, piecePossibilities.get(i))){
                        targetIsAcceptable = true;
                    }
                }

                if (targetIsAcceptable) {
                    selectedPiece.move(board, target);

                    //flip the board for the player, still in developement
                    if (false) {
                        boardFlipped = (boardFlipped) ? false : true;
                        StackPane[][] newSquares = new StackPane[8][8];
                        for (int i = 0; i < 8; i++){
                            for (int j = 0; j < 8; j++){
                                newSquares[7-j][7-i] = squares[j][i];
                            }
                        }
                    }

                    lastPlayingColor = selectedPiece.color;

                    resetBoardStyle();
                    renderBoard(board.boardPiecesPositions);

                    selectedSquare = null;

                }else{
                    selectedSquare = null;
                    resetBoardStyle();
                    renderBoard(board.boardPiecesPositions);
                }
            }

        }
    }

    private void populateGraveyard(){

        whiteDeadBox.getChildren().clear();
        blackDeadBox.getChildren().clear();

        ArrayList<Piece> blackEatenPieces  = board.blackEatenPieces;
        ArrayList<Piece> whiteEatenPieces  = board.whiteEatenPieces;

        if (!blackEatenPieces.isEmpty()){
            for (int i = 0; i < blackEatenPieces.size();i++) {
                Piece piece = blackEatenPieces.get(i);


                ImageView pieceView = new ImageView();
                pieceView.setFitWidth(60);
                pieceView.setFitHeight(60);
                pieceView.setPreserveRatio(true);

                Image img = new Image(Objects.requireNonNull(getClass().getResourceAsStream("pictures/" + piece.getFormattedName() +".png")));
                pieceView.setImage(img);

                blackDeadBox.getChildren().add(pieceView);

            }
        }

        if (!whiteEatenPieces.isEmpty()){
            for (int i = 0; i < whiteEatenPieces.size();i++) {
                Piece piece = whiteEatenPieces.get(i);


                ImageView pieceView = new ImageView();
                pieceView.setFitWidth(60);
                pieceView.setFitHeight(60);
                pieceView.setPreserveRatio(true);

                Image img = new Image(Objects.requireNonNull(getClass().getResourceAsStream("pictures/" + piece.getFormattedName() +".png")));
                pieceView.setImage(img);

                whiteDeadBox.getChildren().add(pieceView);

            }
        }


    }



}