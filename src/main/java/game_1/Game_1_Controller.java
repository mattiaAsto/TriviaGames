package game_1;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.StackPane;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import java.util.Objects;

import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Button;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.collections.FXCollections;

import java.io.IOException;

import object_classes.Board;
import object_classes.Piece;
import org.json.JSONArray;
import org.json.JSONObject;
import user_management.UserManagementStatistics;

import java.nio.file.Files;
import java.nio.file.Paths;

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

    Board board = new Board(true);

    @FXML
    public void initialize() {

        createBoard();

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
    private void createBoard() {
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

    private void renderBoard(Piece [][] piecesPositions){


        for (int i = 0; i < BOARD_SIZE; i++){
            for (int j = 0; j < BOARD_SIZE; j++){

                if (piecesPositions[i][j] != null){
                    System.out.print("Piece ");
                    addPieceToSquare(i, j, piecesPositions[i][j].getFormattedName());
                }else{
                    System.out.print("nopiece ");

                }

            }
            System.out.println("\n");
        }

    }

    private void handleSquareClick(StackPane clickedSquare){
        String y;
    }



    /**
     * Visually places the 32 standard chess pieces in their correct starting positions.
     */
    /*
    private void setupFullBoardUI() {
        String[] backRank = {"rook", "knight", "bishop", "queen", "king", "bishop", "knight", "rook"};

        for (int col = 0; col < BOARD_SIZE; col++) {
            // --- BLACK PIECES (Top) ---
            addPieceToSquare(0, col, "black_" + backRank[col] + ".png"); // Row 0
            addPieceToSquare(1, col, "black_pawn.png");                 // Row 1

            // --- WHITE PIECES (Bottom) ---
            addPieceToSquare(6, col, "white_pawn.png");                 // Row 6
            addPieceToSquare(7, col, "white_" + backRank[col] + ".png"); // Row 7
        }
    }
    */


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
     * Core UI logic for user interaction (select, move, capture).
     */
    private void oldhandleSquareClick(StackPane clickedSquare) {

        // CASE 1: No piece is currently selected
        if (selectedSquare == null) {
            if (!clickedSquare.getChildren().isEmpty()) {
                selectedSquare = clickedSquare;
                String currentStyle = (String) clickedSquare.getUserData();
                clickedSquare.setStyle(currentStyle + "-fx-border-color: #00FF00; -fx-border-width: 3px;");
            }
        }
        // CASE 2: A piece is already selected
        else {
            // Action A: Cancel selection
            if (clickedSquare == selectedSquare) {
                clearSelection();
            }
            // Action B: Move / Capture
            else {
                ImageView pieceToMove = (ImageView) selectedSquare.getChildren().get(0);

                // --- CAPTURE LOGIC (THE GRAVEYARD) ---
                if (!clickedSquare.getChildren().isEmpty()) {

                    ImageView capturedPieceView = (ImageView) clickedSquare.getChildren().get(0);
                    clickedSquare.getChildren().clear();

                    capturedPieceView.setFitWidth(35);
                    capturedPieceView.setFitHeight(35);

                    // Route to the correct graveyard based on the image filename
                    String imageUrl = capturedPieceView.getImage() != null ? capturedPieceView.getImage().getUrl() : "";
                    if (imageUrl != null && imageUrl.toLowerCase().contains("white")) {
                        whiteDeadBox.getChildren().add(capturedPieceView);
                    } else {
                        blackDeadBox.getChildren().add(capturedPieceView);
                    }
                }

                // --- MOVE LOGIC ---
                selectedSquare.getChildren().remove(pieceToMove);
                clickedSquare.getChildren().add(pieceToMove);

                clearSelection();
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