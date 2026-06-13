package game_2;

//Import all the javafx we need

import javafx.animation.PauseTransition;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.StackPane;
import javafx.scene.media.AudioClip;
import javafx.stage.Stage;
import javafx.util.Duration;
import object_classes.Board;
import object_classes.Level;
import object_classes.Piece;
import object_classes.pieces.*;

import java.util.ArrayList;
import java.util.Objects;


/**
 * Controller for Game 2 (Training / Puzzle Mode).
 * Handles strict move validation, audio feedback, instant bot auto-play, and UI updates.
 */
public class Game_2_Controller {

    // Creating the chess board
    private static final int BOARD_SIZE = 8;
    private final StackPane[][] squares = new StackPane[BOARD_SIZE][BOARD_SIZE];
    // Initialising FXML
    @FXML
    private GridPane chessBoard;
    @FXML
    private ComboBox<String> levelComboBox;
    @FXML
    private Label instructionLabel;
    @FXML
    private Label errorLabel;
    @FXML
    private Button toggleHelpButton;
    @FXML
    private Button hintButton;
    @FXML
    private Button toggleSoundButton;
    private StackPane selectedSquare = null;

    private Board board;
    private ArrayList<Level> allLevels;

    //Choosing the lvl
    private Level currentLevel;

    // Tracks the progression inside the expected moves array
    private int currentMoveIndex = 0;

    // Feature toggles
    private boolean useHelpPossibilities = true;
    private boolean isSoundEnabled = true;

    // Audio players for sound effects
    private AudioClip wrongSound;
    private AudioClip successSound;

    @FXML
    public void initialize() {
        // Load sound files
        try {
            wrongSound = new AudioClip(getClass().getResource("/sounds/wrong.mp3").toExternalForm());
            successSound = new AudioClip(getClass().getResource("/sounds/success.mp3").toExternalForm());
        } catch (Exception e) {
            System.out.println("Warning: Sound files not found in /sounds/ folder.");
        }

        resetBoardStyle();

        // Load the levels from the JSON file
        allLevels = Level.generateLevels();

        // Populate the drop-down menu
        for (Level lvl : allLevels) {
            levelComboBox.getItems().add(lvl.levelName);
        }

        // Use for user selection in the ComboBox
        levelComboBox.setOnAction(event -> {
            int selectedIndex = levelComboBox.getSelectionModel().getSelectedIndex();
            if (selectedIndex >= 0) {
                loadLevel(allLevels.get(selectedIndex));
            }
        });
    }

    /**
     * Initializes the visual grid of the chessboard and removes any highlights.
     */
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

    /**
     * Loads a specific level, spawns the required pieces, and resets the board state.
     *
     * @param level The Level object containing piece data and expected moves.
     */
    private void loadLevel(Level level) {
        // Clean the board styles (removes hints and green selections)
        resetBoardStyle();
        selectedSquare = null;

        this.currentLevel = level;
        this.currentMoveIndex = 0;
        this.instructionLabel.setText(level.instruction);
        this.errorLabel.setText("");

        // Create an empty board (false prevents default piece generation)
        board = new Board(false);
        for (int i = 0; i < 8; i++) {
            for (int j = 0; j < 8; j++) {
                board.boardPiecesPositions[i][j] = null;
            }
        }

        // Disable castling by default to prevent unexpected engine behavior in puzzles
        board.whiteCastle = false;
        board.blackCastle = false;

        // Spawn custom pieces based on the JSON configuration
        for (Object[] pieceData : level.initialPieces) {
            String type = (String) pieceData[0];
            String color = (String) pieceData[1];
            int[] originalPos = (int[]) pieceData[2];

            // Create a strict copy of the array so moving the piece
            // doesn't overwrite the Level's initial database memory
            int[] pos = new int[]{originalPos[0], originalPos[1]};

            switch (type) {
                case "King":
                    new King(board.boardPiecesPositions, color, pos);
                    // Used to bypass the orignial pos in the King class
                    if (color.equals("white")) {
                        board.whiteKingPos = pos;
                    } else {
                        board.blackKingPos = pos;
                    }
                    break;
                case "Queen":
                    new Queen(board.boardPiecesPositions, color, pos);
                    break;
                case "Rook":
                    new Rook(board.boardPiecesPositions, color, pos);
                    break;
                case "Bishop":
                    new Bishop(board.boardPiecesPositions, color, pos);
                    break;
                case "Knight":
                    new Knight(board.boardPiecesPositions, color, pos);
                    break;
                case "Pawn":
                    new Pawn(board.boardPiecesPositions, color, pos);
                    break;
            }
        }

        renderBoard();
    }

    /**
     * Reset the level to the beginning when the reset button is clicked
     */
    @FXML
    protected void handleRestartLevel() {
        if (currentLevel != null) {
            loadLevel(currentLevel);
        }
    }

    /**
     * Clears old images and renders the pieces currently stored in the Board logic.
     */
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

    /**
     * Helper method to attach an image to a specific square.
     */
    private void addPieceToSquare(int row, int col, String imageName) {
        try {
            ImageView pieceView = new ImageView();
            pieceView.setFitWidth(60);
            pieceView.setFitHeight(60);
            pieceView.setPreserveRatio(true);

            Image img = new Image(Objects.requireNonNull(getClass().getResourceAsStream("/game_1/pictures/" + imageName)));
            pieceView.setImage(img);
            squares[row][col].getChildren().add(pieceView);
        } catch (Exception e) {
            System.out.println("Error: Image not found - /game_1/pictures/" + imageName);
        }
    }

    /**
     * Handles user clicks on the board. Strictly verifies the input against the solution.
     */
    private void handleSquareClick(StackPane clickedSquare) {
        if (currentLevel == null || currentMoveIndex >= currentLevel.expectedMoves.size()) {
            return; // Puzzle not started or already completed
        }

        int targetY = GridPane.getRowIndex(clickedSquare);
        int targetX = GridPane.getColumnIndex(clickedSquare);

        // CASE 1: Selecting a piece
        if (selectedSquare == null) {
            if (!clickedSquare.getChildren().isEmpty()) {
                Piece selectedPiece = board.getPceFromPosition(targetY, targetX);

                // Allow selection of White pieces only
                if (selectedPiece != null && selectedPiece.color.equals("white")) {
                    selectedSquare = clickedSquare;

                    // Highlight the selected square
                    String currentStyle = (String) clickedSquare.getUserData();
                    clickedSquare.setStyle(currentStyle + "-fx-border-color: #00FF00; -fx-border-width: 3px;");
                    errorLabel.setText("");

                    // Display possible moves if the helper is active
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
        // CASE 2: Attempting a move
        else {
            int startY = GridPane.getRowIndex(selectedSquare);
            int startX = GridPane.getColumnIndex(selectedSquare);

            //If the user clicks the exact same square, cancel move, so with that there's no error when deselectionning the piece
            if (startY == targetY && startX == targetX) {
                selectedSquare = null;
                resetBoardStyle();
                renderBoard();
                errorLabel.setText("");
                return;
            }

            // Retrieve the required move from the sequence
            int[][] expectedMove = currentLevel.expectedMoves.get(currentMoveIndex);

            // Clean up visual selection
            resetBoardStyle();
            renderBoard();
            selectedSquare = null;

            // Validate user input against the expected solution
            if (startY == expectedMove[0][0] && startX == expectedMove[0][1] &&
                    targetY == expectedMove[1][0] && targetX == expectedMove[1][1]) {

                //Correct move
                Piece pieceToMove = board.getPceFromPosition(startY, startX);
                pieceToMove.checkPossibilities(board, true); // Update possibilities before moving
                pieceToMove.move(board, new int[]{targetY, targetX});

                currentMoveIndex++;
                renderBoard();

                // Check if player's move finished the puzzle
                if (currentMoveIndex >= currentLevel.expectedMoves.size()) {
                    displayVictory();
                    return;
                }

                // Delayed bot response
                int[][] botMove = currentLevel.expectedMoves.get(currentMoveIndex);
                Piece botPiece = board.getPceFromPosition(botMove[0][0], botMove[0][1]);
                PauseTransition pause = new PauseTransition(Duration.seconds(0.5));

                pause.setOnFinished(event -> {
                    if (botPiece != null) {
                        botPiece.checkPossibilities(board, true);

                        botPiece.move(board, new int[]{botMove[1][0], botMove[1][1]});

                        currentMoveIndex++;
                        renderBoard();
                    }
                });

                pause.play();
                // Check if bot's move finished the puzzle
                if (currentMoveIndex >= currentLevel.expectedMoves.size()) {
                    displayVictory();
                }

            } else {
                //Wrong move
                errorLabel.setStyle("-fx-text-fill: #FF5555;");
                errorLabel.setText("Wrong move! Try again.");

                // Play audio feedback only if sound is enabled
                if (isSoundEnabled && wrongSound != null) {
                    wrongSound.play();
                }
            }
        }
    }

    /**
     * Helper method to handle UI updates when a puzzle is successfully completed.
     */
    private void displayVictory() {
        instructionLabel.setText("Puzzle Solved! Great Job!");
        errorLabel.setStyle("-fx-text-fill: #00FF00;");
        errorLabel.setText("Completed.");

        // Play victory audio only if sound is enabled
        if (isSoundEnabled && successSound != null) {
            successSound.play();
        }
    }

    /**
     * Toggles the display of green possible move indicators.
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
     * Toggles the audio playback on and off.
     */
    @FXML
    protected void handleToggleSound() {
        isSoundEnabled = !isSoundEnabled;

        if (isSoundEnabled) {
            toggleSoundButton.setText("Sound: ON");
        } else {
            toggleSoundButton.setText("Sound: OFF");
        }
    }

    /**
     * Highlights the correct piece and its target destination in gold.
     */
    @FXML
    protected void handleHint() {
        if (currentLevel == null || currentMoveIndex >= currentLevel.expectedMoves.size()) {
            return; // Game over or not started
        }

        resetBoardStyle();
        renderBoard();
        selectedSquare = null;

        // Extract the correct move from the solution array
        int[][] expectedMove = currentLevel.expectedMoves.get(currentMoveIndex);
        int startY = expectedMove[0][0];
        int startX = expectedMove[0][1];
        int targetY = expectedMove[1][0];
        int targetX = expectedMove[1][1];

        // Apply a golden highlight to the piece and its destination
        StackPane pieceSquare = squares[startY][startX];
        StackPane targetSquare = squares[targetY][targetX];

        pieceSquare.setStyle(pieceSquare.getUserData() + "-fx-border-color: #FFD700; -fx-border-width: 4px;");
        targetSquare.setStyle("-fx-background-color: #FFFACD; -fx-border-color: #FFD700; -fx-border-width: 4px;");
    }

    /**
     * Returns the user to the main menu.
     */
    @FXML
    protected void handleBackToMenu() {

        Stage stage = (Stage) levelComboBox.getScene().getWindow();
        stage.close();

    }
}
/*
                                @@@@@
                                @@@@@@   @@@@@
                          @@@@  @@@@@@  @@@@@@
                         @@@@@@ @@@@@@@@@@@@@@
                          @@@@@@ @@@@@@@@@@@@
          @@@             @@@@@@@@@@@@@@@@@@@
          @@@@@            @@@@@@@@@@@@@@@@@@
          @@@@@@@           @@@@@@@@@@@@@@@@@
          @@@@@@@@@          @@@@@@@@@@@@@@@@@
          @@@@@@@@@@@        @@@@@@@@@@@@@@@@@
          @@@@@@@@@@@@@   @@@@@@@@@@@@@@@@@@@
          @@@@@@@@@@@@@@  @@@@@@@@@@@@@@@@@@
          @@@@@@@@@@@@@@@@ @@@@ @@@@@@@@@@
          @@@@@@@@@@@@@@@@@          @@@@
          @@@@@@@@@@@@@@@@@@@         @@@
          @@@@@@@@@@@@@@@@@@@@        @@@
          @@@@@@@@@@%###%@@@@@@        @@
          @@@@@@@=-==++****@@@@@       @@
          @@@@@=:.:-==+****#@@-@@@    @@@
          @@@@*=---==++*****@@.:@@@@@@@@
          @@@@*++=++++*****#@#  .@@@@@@
         @@@@@@**++*******#@@.   :@@@@@
         @@@- @@%********@@*      -@@@@
        @@@+   :%@@@@@@@%-         -@@@
       @@@@:                       .*@@
      @@@@#                          %@@
     @@@@@-                          .@@@
   @@@@@@@.                           =@@@
   @@@ @@#                            .@@@
  @@@ @@@.                             :@@@
   @@ @@%                              .%@@
   @@@@@*                               :@@
   @@@@@:                                %@@
    @@@%                                 +@@
   @@@@*                                 -@@
   @@@@-                                 .@@@
 @@@@@@.                                  @@@
@@@@@@#              .::-:.               @@@
@@@@@@+           =%@@@@@@@@@*.           @@@
 @@@@@-        -%@@@@@     @@@@%.        .@@@
    @@:      -@@@@            @@@+       :@@@
    @@:   .=@@@@                @@%.     =@@@
    @@*.:*@@@                    @@@:    #@@
    @@@@@@@                       @@@*.:*@@
                                    @@@@@@
 */