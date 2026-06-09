package game_2;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.StackPane;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.Stage;
import javafx.animation.PauseTransition;
import javafx.util.Duration;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Objects;

import main_page.MainPageApplication;
import object_classes.Board;
import object_classes.Level;
import object_classes.Piece;
import object_classes.pieces.*;

/**
 * Controller for Game 2 (Training/Puzzle Mode).
 * Evaluates strict correct moves, auto-plays bot moves, and provides hints.
 */
public class Game_2_Controller {

    @FXML private GridPane chessBoard;
    @FXML private ComboBox<String> levelComboBox;
    @FXML private Label instructionLabel;
    @FXML private Label errorLabel;

    // New buttons
    @FXML private Button toggleHelpButton;
    @FXML private Button hintButton;

    private static final int BOARD_SIZE = 8;
    private StackPane[][] squares = new StackPane[BOARD_SIZE][BOARD_SIZE];
    private StackPane selectedSquare = null;

    private Board board;
    private ArrayList<Level> allLevels;
    private Level currentLevel;

    private int currentMoveIndex = 0;
    private boolean useHelpPossibilities = true;

    @FXML
    public void initialize() {
        resetBoardStyle();

        allLevels = Level.generateLevels();

        for (Level lvl : allLevels) {
            levelComboBox.getItems().add(lvl.levelName);
        }

        levelComboBox.setOnAction(event -> {
            int selectedIndex = levelComboBox.getSelectionModel().getSelectedIndex();
            if (selectedIndex >= 0) {
                loadLevel(allLevels.get(selectedIndex));
            }
        });
    }

    private void resetBoardStyle() {
        chessBoard.getChildren().clear();
        for (int row = 0; row < BOARD_SIZE; row++) {
            for (int col = 0; col < BOARD_SIZE; col++) {
                StackPane square = new StackPane();
                square.setPrefSize(80, 80);

                String baseStyle = ((row + col) % 2 == 0) ?
                        "-fx-background-color: #FFFFFF; -fx-border-color: #e0e0e0; -fx-border-width: 1px;" :
                        "-fx-background-color: #808080; -fx-border-color: #e0e0e0; -fx-border-width: 1px;";

                square.setStyle(baseStyle);
                square.setUserData(baseStyle);
                square.setOnMouseClicked(event -> handleSquareClick(square));

                squares[row][col] = square;
                chessBoard.add(square, col, row);
            }
        }
    }

    private void loadLevel(Level level) {
        this.currentLevel = level;
        this.currentMoveIndex = 0;
        this.instructionLabel.setText(level.instruction);
        this.errorLabel.setText("");

        /*board.whiteKingPos = null;
        board.blackKingPos = null;
        
         */

        board = new Board(true);
        for (int i = 0; i < 8; i++) {
            for (int j = 0; j < 8; j++) {
                board.boardPiecesPositions[i][j] = null;
            }
        }

        for (Object[] pieceData : level.initialPieces) {
            String type = (String) pieceData[0];
            String color = (String) pieceData[1];
            int[] pos = (int[]) pieceData[2];

            switch (type) {
                case "King":
                    new King(board.boardPiecesPositions, color, pos);
                    if(color.equalsIgnoreCase("white")){
                        board.whiteKingPos = pos;
                    }
                    else{
                        board.blackKingPos = pos;
                    }
                    break;
                case "Queen": new Queen(board.boardPiecesPositions, color, pos); break;
                case "Rook": new Rook(board.boardPiecesPositions, color, pos); break;
                case "Bishop": new Bishop(board.boardPiecesPositions, color, pos); break;
                case "Knight": new Knight(board.boardPiecesPositions, color, pos); break;
                case "Pawn": new Pawn(board.boardPiecesPositions, color, pos); break;
            }
        }

        renderBoard();
    }

    @FXML
    protected void handleRestartLevel() {
        if (currentLevel != null) {
            loadLevel(currentLevel);
        }
    }

    private void renderBoard() {
        for (int i = 0; i < BOARD_SIZE; i++) {
            for (int j = 0; j < BOARD_SIZE; j++) {
                squares[i][j].getChildren().clear();
                Piece piece = board.getPceFromPosition(i, j);
                if (piece != null) {
                    addPieceToSquare(i, j, piece.getFormattedName() + ".png");
                }
            }
        }
    }

    private void addPieceToSquare(int row, int col, String imageName) {
        try {
            ImageView pieceView = new ImageView();
            pieceView.setFitWidth(60);
            pieceView.setFitHeight(60);
            pieceView.setPreserveRatio(true);

            // Make sure this path matches your folder structure!
            Image img = new Image(Objects.requireNonNull(getClass().getResourceAsStream("/game_1/pictures/" + imageName)));
            pieceView.setImage(img);
            squares[row][col].getChildren().add(pieceView);
        } catch (Exception e) {
            System.out.println("Image not found: /game_1/pictures/" + imageName);
        }
    }

    private void handleSquareClick(StackPane clickedSquare) {
        if (currentLevel == null || currentMoveIndex >= currentLevel.expectedMoves.size()) {
            return;
        }

        int targetY = GridPane.getRowIndex(clickedSquare);
        int targetX = GridPane.getColumnIndex(clickedSquare);

        // CASE 1: Selecting a piece
        if (selectedSquare == null) {
            if (!clickedSquare.getChildren().isEmpty()) {
                Piece selectedPiece = board.getPceFromPosition(targetY, targetX);

                if (selectedPiece != null && selectedPiece.color.equals("white")) {
                    selectedSquare = clickedSquare;

                    // Highlight the selected piece
                    String currentStyle = (String) clickedSquare.getUserData();
                    clickedSquare.setStyle(currentStyle + "-fx-border-color: #00FF00; -fx-border-width: 3px;");
                    errorLabel.setText("");

                    // Display move helpers if enabled
                    if (useHelpPossibilities) {
                        selectedPiece.checkPossibilities(board, true);
                        for (int[] move : selectedPiece.possibilities) {
                            StackPane moveSquare = squares[move[0]][move[1]];
                            String bg = (String) moveSquare.getUserData();
                            moveSquare.setStyle(bg + "-fx-border-color: #e0e0e0, #00FF00; -fx-border-width: 1px, 3px; -fx-border-insets: 0px, 5px;");
                        }
                    }
                }
            }
        }
        // CASE 2: Executing a move
        else {
            int startY = GridPane.getRowIndex(selectedSquare);
            int startX = GridPane.getColumnIndex(selectedSquare);

            int[][] expectedMove = currentLevel.expectedMoves.get(currentMoveIndex);

            // Clean up styles
            resetBoardStyle();
            renderBoard();
            selectedSquare = null;

            if (startY == expectedMove[0][0] && startX == expectedMove[0][1] &&
                    targetY == expectedMove[1][0] && targetX == expectedMove[1][1]) {

                // CORRECT MOVE
                Piece pieceToMove = board.getPceFromPosition(startY, startX);
                pieceToMove.checkPossibilities(board, true); // Ensure piece knows it can move
                pieceToMove.move(board, new int[]{targetY, targetX});

                currentMoveIndex++;
                renderBoard();

                checkCompletionAndPlayBot();

            } else {
                // WRONG MOVE
                errorLabel.setStyle("-fx-text-fill: #FF5555;");
                errorLabel.setText("Wrong move! Try again.");
            }
        }
    }

    private void checkCompletionAndPlayBot() {
        if (currentMoveIndex >= currentLevel.expectedMoves.size()) {
            instructionLabel.setText("Puzzle Solved! Great Job!");
            errorLabel.setStyle("-fx-text-fill: #00FF00;");
            errorLabel.setText("Completed.");
            return;
        }

        int[][] botMove = currentLevel.expectedMoves.get(currentMoveIndex);
        Piece botPiece = board.getPceFromPosition(botMove[0][0], botMove[0][1]);

        if (botPiece != null) {
            // ==========================================
            // BUG FIX: The bot must calculate its possibilities before moving!
            // ==========================================
            botPiece.checkPossibilities(board, true);

            botPiece.move(board, new int[]{botMove[1][0], botMove[1][1]});
            currentMoveIndex++;
            renderBoard();
        }

        if (currentMoveIndex >= currentLevel.expectedMoves.size()) {
            instructionLabel.setText("Puzzle Solved! Great Job!");
            errorLabel.setStyle("-fx-text-fill: #00FF00;");
            errorLabel.setText("Completed.");
        }
    }

    /**
     * Toggles the green highlight helpers on and off.
     */
    @FXML
    protected void handleToggleHelp() {
        useHelpPossibilities = !useHelpPossibilities;

        if (useHelpPossibilities) {
            toggleHelpButton.setText("Disable Helpers");
        } else {
            toggleHelpButton.setText("Enable Helpers");
            if (selectedSquare != null) {
                selectedSquare = null;
                resetBoardStyle();
                renderBoard();
            }
        }
    }

    /**
     * Gives a hint by highlighting the exact piece you need to move to solve the puzzle.
     */
    @FXML
    protected void handleHint() {
        if (currentLevel == null || currentMoveIndex >= currentLevel.expectedMoves.size()) {
            return; // No hint if game is over or not started
        }

        resetBoardStyle();
        renderBoard();
        selectedSquare = null;

        // Get the exact correct move from the puzzle solution
        int[][] expectedMove = currentLevel.expectedMoves.get(currentMoveIndex);
        int startY = expectedMove[0][0];
        int startX = expectedMove[0][1];
        int targetY = expectedMove[1][0];
        int targetX = expectedMove[1][1];

        // Highlight the piece to move and where to put it in GOLD
        StackPane pieceSquare = squares[startY][startX];
        StackPane targetSquare = squares[targetY][targetX];

        pieceSquare.setStyle(pieceSquare.getUserData() + "-fx-border-color: #FFD700; -fx-border-width: 4px;");
        targetSquare.setStyle("-fx-background-color: #FFFACD; -fx-border-color: #FFD700; -fx-border-width: 4px;");
    }

    @FXML
    protected void handleBackToMenu() {
        FXMLLoader fxmlLoader = new FXMLLoader(MainPageApplication.class.getResource("/main_page/main-page-scene-1.fxml"));
        try {
            Stage stage = (Stage) levelComboBox.getScene().getWindow();
            Scene scene = new Scene(fxmlLoader.load());
            scene.getStylesheets().add(getClass().getResource("/main_page/style.css").toExternalForm());
            stage.setScene(scene);
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}