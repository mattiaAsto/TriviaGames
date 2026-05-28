package game_1;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.StackPane;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Objects;

import object_classes.Board;
import object_classes.Piece;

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

    // --- State Variables ---
    private static final int BOARD_SIZE = 8;
    private StackPane[][] squares = new StackPane[BOARD_SIZE][BOARD_SIZE];
    private StackPane selectedSquare = null;

    // white always plays first
    private String lastPlayingColor = "black";

    Board board = new Board(true);

    @FXML
    public void initialize() {

        resetBoardStyle();

        renderBoard(board.boardPiecesPositions);

    }

    @FXML
    protected void handleUndo(){System.out.println("ciao");}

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

        for (int i = 0; i < BOARD_SIZE; i++){
            for (int j = 0; j < BOARD_SIZE; j++){

                if (piecesPositions[i][j] != null){
                    String imagePath = piecesPositions[i][j].getFormattedName() + ".png";
                    addPieceToSquare(i, j, imagePath);
                }

            }
        }

    }

    private void NEWhandleSquareClick(StackPane clickedSquare){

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

            squares[row][col].getChildren().add(pieceView);
        } catch (Exception e) {
            System.out.println("Image not found: pictures/" + imageName);
        }
    }

    /**
     *
     */
    private void handleSquareClick(StackPane clickedSquare) {
        // CASE 1: No piece is currently selected, highlight border and possible positions
        if (selectedSquare == null) {
            System.out.println("First selection");
            if (!clickedSquare.getChildren().isEmpty()) {

                selectedSquare = clickedSquare;

                int y = GridPane.getRowIndex(clickedSquare);
                int x = GridPane.getColumnIndex(clickedSquare);

                Piece selectedPiece = board.getPceFromPosition(y, x);
                if (selectedPiece.color.equals(lastPlayingColor)){
                    return;
                }


                selectedPiece.checkPossibilities(board, true);

                // make the square border green
                String currentStyle = (String) clickedSquare.getUserData();
                clickedSquare.setStyle(currentStyle + "-fx-border-color: #00FF00; -fx-border-width: 3px;");



                ArrayList<int[]> piecePossibilities = selectedPiece.possibilities;

                for (int i = 0; i < piecePossibilities.size(); i++){
                    int y_square = piecePossibilities.get(i)[0];
                    int x_square = piecePossibilities.get(i)[1];

                    StackPane squareToHiglight = squares[y_square][x_square];

                    squareToHiglight.setStyle(currentStyle + "-fx-border-color: #00FF00; -fx-border-width: 3px;");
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

    /**
     * Restores the original CSS background and border colors for a deselected square.
     */
    private void clearSelection() {
        if (selectedSquare != null) {
            String baseStyle = (String) selectedSquare.getUserData();
            selectedSquare.setStyle(baseStyle);
            selectedSquare = null;
        }
    }
}