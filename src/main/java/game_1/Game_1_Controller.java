package game_1;

import javafx.animation.AnimationTimer;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import main_page.MainPageApplication;
import object_classes.Board;
import object_classes.ChessBot;
import object_classes.Piece;
import object_classes.pieces.Bishop;
import object_classes.pieces.Knight;
import object_classes.pieces.Queen;
import object_classes.pieces.Rook;
import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Objects;

/**
 * Controller class for the JavaFX Chess Game.
 * Dynamically generates the 64 squares and places the 32 pieces for standalone UI testing.
 */
public class Game_1_Controller {

    private static final int BOARD_SIZE = 8;
    @FXML
    public Label player2Label;
    @FXML
    public VBox sidePanel;
    Board board = new Board(true);
    ChessBot chessBot = new ChessBot("black", board);
    boolean useBot = false;
    long[] lastUpdate = {0};
    // --- UI Components injected from FXML ---
    @FXML
    private GridPane chessBoard;
    @FXML
    private StackPane boardContainer;
    @FXML
    private Label turnLabel;
    @FXML
    private FlowPane whiteDeadBox;
    @FXML
    private FlowPane blackDeadBox;
    @FXML
    private Label checkLabel;
    @FXML
    private Label player1Label;
    @FXML
    private Label clockLabel;
    private StackPane[][] squares = new StackPane[BOARD_SIZE][BOARD_SIZE];
    private StackPane selectedSquare = null;
    private double tileSize = 80; // computed as boardContainer height / 8
    private final boolean boardFlipped = false;
    private boolean useHelpPossibilities = true;
    private JSONObject jsonSettings = new JSONObject();
    private JSONArray jsonUsers = new JSONArray();
    private int player1Index;
    private int player2Index;
    // white always plays first
    private String lastPlayingColor = "black";
    private String promotionChoice = null;
    private String player1Username;
    private String player2Username;
    private int secondsPlayer1;
    private int secondsPlayer2;
    private int timePlayed;

    @FXML
    public void initialize() {

        // !!! Hellou dear professor, you are indeed looking for a way not to wait 5 fu*ing minutes to see if
        // the game stops by itself when player time runs out, well, you're in the right place ;)
        // Change here --\/--
        secondsPlayer1 = 5 * 60;
        secondsPlayer2 = 5 * 60;
        try {
            String content = new String(
                    Files.readAllBytes(
                            Paths.get("src/main/databases/settings.json")));
            jsonSettings = new JSONObject(content);

        } catch (IOException e) {
            e.getStackTrace();
        }

        player1Username = jsonSettings.getString("player1");
        player2Username = jsonSettings.getString("player2");

        // load the players json and search their index
        try {
            String content = new String(Files.readAllBytes(Paths.get("src/main/databases/stats.json")));
            jsonUsers = new JSONArray(content);

            for (int i = 0; i < jsonUsers.length(); i++) {
                if (jsonUsers.getJSONObject(i).getString("username").equals(player1Username)) {
                    player1Index = i;
                }

                if (jsonUsers.getJSONObject(i).getString("username").equals(player2Username)) {
                    player2Index = i;
                }
            }

        } catch (IOException e) {
            e.printStackTrace();
        }

        player1Username = jsonSettings.getString("player1");
        player2Username = jsonSettings.getString("player2");

        useHelpPossibilities = jsonSettings.getBoolean("useHelpers");
        player1Label.setText(player1Username);
        player2Label.setText(player2Username);

        resetBoardStyle();

        useBot = jsonSettings.getBoolean("funnyMode");

        // compute tileSize based on available container height and render afterwards
        Platform.runLater(() -> {
            computeTileSizeFromContainer();
            applyTileSizeToSquares();
            renderBoard(board.boardPiecesPositions);

            // update on container height changes so board keeps taking max height
            if (boardContainer != null) {
                boardContainer.heightProperty().addListener((obs, oldV, newV) -> {
                    computeTileSizeFromContainer();
                    applyTileSizeToSquares();
                    // resize existing pieces and graveyard
                    renderBoard(board.boardPiecesPositions);
                });
            }
        });

        // Initializing as array because yes
        AnimationTimer[] timer = {null};
        //DONT ASK WHY, BUT THIS WORKS, OKAY ?!
        // I wantt to cry, this makes no sense (actually it does but I wanted to write something funny)

        timer[0] = new AnimationTimer() {
            @Override
            public void handle(long now) {

                if (secondsPlayer1 <= 0) {
                    timer[0].stop();
                    board.whiteCheckMate = true;
                    checkEndOfGame();
                    return;
                } else if (secondsPlayer2 <= 0) {
                    timer[0].stop();
                    board.blackCheckMate = true;
                    checkEndOfGame();
                    return;
                } else if (timePlayed >= 7200) {
                    timer[0].stop();
                    System.out.println("they been playing for two hours and still no checkmate, wtff");
                    board.draw = true;
                    checkEndOfGame();
                    return;
                }

                if (now - lastUpdate[0] >= 1_000_000_000L) {
                    lastUpdate[0] = now;

                    if (jsonSettings.getBoolean("useChrono")) {
                        if (lastPlayingColor.equals("white")) {
                            secondsPlayer2--;

                            long minutes = secondsPlayer2 / 60;
                            long seconds = secondsPlayer2 % 60;

                            String formatted = String.format("%02d:%02d", minutes, seconds);
                            clockLabel.setText("Time remaining: " + formatted);

                        } else {
                            secondsPlayer1--;

                            long minutes = secondsPlayer1 / 60;
                            long seconds = secondsPlayer1 % 60;

                            String formatted = String.format("%02d:%02d", minutes, seconds);
                            clockLabel.setText("Time remaining: " + formatted);
                        }
                    } else {
                        timePlayed++;

                        long minutes = timePlayed / 60;
                        long seconds = timePlayed % 60;

                        String formatted = String.format("%02d:%02d", minutes, seconds);
                        clockLabel.setText("Time: " + formatted);
                    }

                }

            }
        };
        timer[0].start();
    }

    @FXML
    protected void handleUndo() {
        if (useBot) board.undoMove();
        lastPlayingColor = board.undoMove();
        resetBoardStyle();
        renderBoard(board.boardPiecesPositions);
        populateGraveyard();

    }

    @FXML
    protected void handleTie() throws InterruptedException {
        board.draw = true;
        renderBoard(board.boardPiecesPositions);
    }


    protected void runReplay() throws InterruptedException {
        // Add the last "screen" of the table to the allPositions
        board.allPosition.add(board.boardPiecesPositions);
        resetBoardStyle();
        //Render the start of the match
        renderBoard(board.allPosition.getFirst());

        new Thread(() -> {

            int iterations = board.allPosition.size();
            int total_time = iterations + 10; // wait 10s on checkmate scene

            // Skip the first position since its already displayed before the for loop
            for (int i = 1; i <= total_time; i++) {
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }

                int currentStep = i;

                Platform.runLater(() -> {
                    if (currentStep == total_time) {

                        Stage stage = (Stage) chessBoard.getScene().getWindow();
                        stage.close();
                    } else if (currentStep <= iterations) {
                        Piece[][] situation = board.allPosition.get(currentStep);

                        resetBoardStyle();
                        renderBoard(situation);
                    }
                });
            }


        }).start();


    }


    protected void old_runReplay() throws InterruptedException {

        Board historyBoard = new Board(true);
        ArrayList<Object[]> replayMoves = new ArrayList<>(board.lastMoves);

        sidePanel.getChildren().clear();

        resetBoardStyle();
        renderBoard(historyBoard.boardPiecesPositions);

        new Thread(() -> {

            int iterations = replayMoves.size();
            int total_time = iterations + 10; // wait 10s on checkmate scene

            for (int i = 0; i <= total_time; i++) {
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }

                int currentStep = i;

                Platform.runLater(() -> {
                    if (currentStep == total_time) {

                        Stage stage = (Stage) chessBoard.getScene().getWindow();
                        stage.close();
                    } else if (currentStep < iterations) {
                        historyBoard.doMoveOnReplay(currentStep, replayMoves);

                        resetBoardStyle();
                        renderBoard(historyBoard.boardPiecesPositions);
                    }
                });
            }


        }).start();


    }

    @FXML
    protected void handleForfeit() {
        if (lastPlayingColor.equals("white")) {

            board.blackCheckMate = true;
            resetBoardStyle();
            renderBoard(board.boardPiecesPositions);

        } else {
            board.whiteCheckMate = true;
            resetBoardStyle();
            renderBoard(board.boardPiecesPositions);
        }
    }


    /**
     * Dynamically generates the 64 chessboard squares and adds them to the FXML GridPane.
     */
    private void resetBoardStyle() {
        chessBoard.getChildren().clear();
        squares = new StackPane[BOARD_SIZE][BOARD_SIZE];

        for (int row = 0; row < BOARD_SIZE; row++) {
            for (int col = 0; col < BOARD_SIZE; col++) {
                StackPane square = new StackPane();
                square.setPrefSize(80, 80); // initial pref; will be overridden by computed tileSize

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
     * Compute tile size from the board container's current height and set chessBoard to be square.
     */
    private void computeTileSizeFromContainer() {
        if (boardContainer == null) return;
        double availableHeight = boardContainer.getHeight();
        if (availableHeight <= 0) {
            // fallback: use chessBoard prefHeight if available
            availableHeight = chessBoard.getPrefHeight() > 0 ? chessBoard.getPrefHeight() : 640;
        }

        double computed = Math.floor(availableHeight / BOARD_SIZE);
        if (computed <= 0) computed = 80;
        tileSize = computed;

        // make chessBoard square by setting its pref size
        double boardSize = tileSize * BOARD_SIZE;
        chessBoard.setPrefWidth(boardSize);
        chessBoard.setPrefHeight(boardSize);
    }

    /**
     * Apply the computed `tileSize` to each square's pref/min/max sizes.
     */
    private void applyTileSizeToSquares() {
        for (int row = 0; row < BOARD_SIZE; row++) {
            for (int col = 0; col < BOARD_SIZE; col++) {
                StackPane square = squares[row][col];
                if (square != null) {
                    square.setPrefSize(tileSize, tileSize);
                    square.setMinSize(tileSize, tileSize);
                    square.setMaxSize(tileSize, tileSize);
                }
            }
        }
    }

    /**
     * Checks if one board has true variables on check, checkmate and draw
     *
     */
    private void checkEndOfGame() {

        if (board.whiteCheckMate) {
            checkLabel.setText("White checkmate");

            if (!player2Username.equals("No player selected")) {
                // Incrementing winner wins
                JSONObject player = jsonUsers.getJSONObject(player2Index);
                player.put("wins", player.getInt("wins") + 1);

                // Incrementing loser losses
                player = jsonUsers.getJSONObject(player1Index);
                player.put("losses", player.getInt("losses") + 1);

                try {
                    Files.write(Paths.get("src/main/databases/stats.json"), jsonUsers.toString(4).getBytes());
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }


            endGamePopUp("Black", "Checkmate");
        }

        if (board.blackCheckMate) {

            checkLabel.setText("Black checkmate");

            if (!player2Username.equals("No player selected")) {

                // Incrementing winner wins
                JSONObject player = jsonUsers.getJSONObject(player1Index);
                player.put("wins", player.getInt("wins") + 1);

                // Incrementing loser losses
                player = jsonUsers.getJSONObject(player2Index);
                player.put("losses", player.getInt("losses") + 1);

                try {
                    Files.write(Paths.get("src/main/databases/stats.json"), jsonUsers.toString(4).getBytes());
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }

            endGamePopUp("White", "Checkmate");
        }

        if (board.draw) {
            checkLabel.setText("Draw, no one wins");

            if (!player2Username.equals("No player selected")) {


                // Incrementing winner wins
                JSONObject player = jsonUsers.getJSONObject(player1Index);
                player.put("ties", player.getInt("ties") + 1);

                // Incrementing loser losses
                player = jsonUsers.getJSONObject(player2Index);
                player.put("ties", player.getInt("ties") + 1);

                try {
                    Files.write(Paths.get("src/main/databases/stats.json"), jsonUsers.toString(4).getBytes());
                } catch (IOException e) {
                    e.printStackTrace();
                }

            }

            endGamePopUp("White", "Draw");
        }

    }

    /**
     * Method to render the pieces on the board
     *
     * @param piecesPositions 2d table with the positio ns
     */
    private void renderBoard(Piece[][] piecesPositions) {
        applyTileSizeToSquares();

        String colorTurn = (lastPlayingColor.equals("white")) ? "Player turn: Black" : "Player turn: White";
        turnLabel.setText(colorTurn);

        checkLabel.setText("");
        if (board.whiteCheck) {
            checkLabel.setText("White is checked");
        }
        if (board.blackCheck) {
            checkLabel.setText("Black is checked");
        }

        checkEndOfGame();

        for (int i = 0; i < BOARD_SIZE; i++) {
            for (int j = 0; j < BOARD_SIZE; j++) {
                if (squares[i][j] != null) {
                    squares[i][j].getChildren().clear();
                }

                if (piecesPositions[i][j] != null) {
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
            double size = (tileSize > 0) ? tileSize * 0.85 : 60;
            pieceView.setFitWidth(size);
            pieceView.setFitHeight(size);
            pieceView.setPreserveRatio(true);

            Image img = new Image(Objects.requireNonNull(getClass().getResourceAsStream("pictures/" + imageName)));
            pieceView.setImage(img);

            if (jsonSettings.getBoolean("tabletMode") && imageName.contains("b_")) {
                pieceView.setRotate(180);
            }


            squares[row][col].getChildren().add(pieceView);
        } catch (Exception e) {
            System.out.println("Image not found: pictures/" + imageName);
        }
    }

    private void highlightSquares(StackPane clickedSquare) {
        int y = GridPane.getRowIndex(clickedSquare);
        int x = GridPane.getColumnIndex(clickedSquare);

        Piece selectedPiece = board.getPceFromPosition(y, x);

        if (selectedPiece == null) {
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
        if (useHelpPossibilities) {
            for (int i = 0; i < piecePossibilities.size(); i++) {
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


    /**
     * Handles the user inputs on the board
     */
    private void handleSquareClick(StackPane clickedSquare) {

        // CASE 1: No piece is currently selected, highlight border and possible positions
        if (selectedSquare == null) {
            if (!clickedSquare.getChildren().isEmpty()) {

                int y = GridPane.getRowIndex(clickedSquare);
                int x = GridPane.getColumnIndex(clickedSquare);

                Piece selectedPiece = board.getPceFromPosition(y, x);

                if (selectedPiece.color.equals(lastPlayingColor)) {
                    return;
                }

                selectedSquare = clickedSquare;

                highlightSquares(clickedSquare);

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

                ArrayList<int[]> piecePossibilities = selectedPiece.possibilities;

                boolean targetIsAcceptable = false;

                for (int i = 0; i < piecePossibilities.size(); i++) {
                    if (Arrays.equals(target, piecePossibilities.get(i))) {
                        targetIsAcceptable = true;
                        break;
                    }
                }

                if (targetIsAcceptable) {
                    selectedPiece.move(board, target);

                    lastPlayingColor = (chessBot.botColor.equals("white")) ? "black" : "white";

                    if (!useBot) {
                        lastPlayingColor = selectedPiece.color;
                    }
                    selectedPiece.getInfo();

                    resetBoardStyle();
                    renderBoard(board.boardPiecesPositions);

                    selectedSquare = null;

                    detectPromotion(selectedPiece);

                    lastUpdate[0] = 1_000_000_000L;

                    if (useBot) {

                        new Thread(() -> {
                            lastPlayingColor = chessBot.runNextMove(board);

                            Platform.runLater(() -> {
                                autoPromoteBotPawns();
                                resetBoardStyle();
                                renderBoard(board.boardPiecesPositions);
                                selectedSquare = null;
                            });
                        }).start();


                    }
                } else if (board.getPceFromPosition(y_target, x_target) != null && !board.getPceFromPosition(y_target, x_target).color.equals(lastPlayingColor)) {
                    // click on same color but different piece
                    selectedSquare = clickedSquare;

                    resetBoardStyle();
                    renderBoard(board.boardPiecesPositions);

                    highlightSquares(squares[y_target][x_target]);

                } else {
                    // Not acceptable square or same square = deselect
                    selectedSquare = null;
                    resetBoardStyle();
                    renderBoard(board.boardPiecesPositions);
                }
            }

        }
    }

    /**
     * Fill the graveyard on the UI with the eaten pieces
     */
    private void populateGraveyard() {

        whiteDeadBox.getChildren().clear();
        blackDeadBox.getChildren().clear();

        ArrayList<Piece> blackEatenPieces = board.blackEatenPieces;
        ArrayList<Piece> whiteEatenPieces = board.whiteEatenPieces;

        if (!blackEatenPieces.isEmpty()) {
            for (int i = 0; i < blackEatenPieces.size(); i++) {
                Piece piece = blackEatenPieces.get(i);


                ImageView pieceView = new ImageView();
                double graveSize = (tileSize > 0) ? tileSize * 0.7 : 60;
                pieceView.setFitWidth(graveSize);
                pieceView.setFitHeight(graveSize);
                pieceView.setPreserveRatio(true);

                Image img = new Image(Objects.requireNonNull(getClass().getResourceAsStream("pictures/" + piece.getFormattedName() + ".png")));
                pieceView.setImage(img);

                blackDeadBox.getChildren().add(pieceView);

            }
        }

        if (!whiteEatenPieces.isEmpty()) {
            for (int i = 0; i < whiteEatenPieces.size(); i++) {
                Piece piece = whiteEatenPieces.get(i);


                ImageView pieceView = new ImageView();
                double graveSize2 = (tileSize > 0) ? tileSize * 0.7 : 60;
                pieceView.setFitWidth(graveSize2);
                pieceView.setFitHeight(graveSize2);
                pieceView.setPreserveRatio(true);

                Image img = new Image(Objects.requireNonNull(getClass().getResourceAsStream("pictures/" + piece.getFormattedName() + ".png")));
                pieceView.setImage(img);

                whiteDeadBox.getChildren().add(pieceView);

            }
        }


    }

    /**
     * Checks and manages the promotion of a pawn
     *
     * @param piece does a board refresh after promotion
     */
    private void detectPromotion(Piece piece) {
        if (piece.getFormattedName().contains("PA")) {
            if (piece.color.equals("black") && piece.get_y() == 7) {
                promotionPopUp("black", piece.get_y(), piece.get_x());
            }
            if (piece.color.equals("white") && piece.get_y() == 0) {
                promotionPopUp("white", piece.get_y(), piece.get_x());
            }

            resetBoardStyle();
            renderBoard(board.boardPiecesPositions);

        }
    }

    @FXML
    private void promotionPopUp(String color, int y, int x) {
        // As default put a queen
        promoteOnTheBoard("QU", color, y, x);

        FXMLLoader fxmlLoader = new FXMLLoader(MainPageApplication.class.getResource("/game_1/game-1-scene-2.fxml"));
        try {

            Parent root = fxmlLoader.load();

            Game_1_PopUp_Controller popupController = fxmlLoader.getController();
            popupController.setOnConfirm(result -> {
                promotionChoice = result;// "QU", "BI", "KN", "RO"
                promoteOnTheBoard(promotionChoice, color, y, x);
            });

            Stage stage = new Stage();
            Scene scene = new Scene(root);


            if (!jsonSettings.getBoolean("tabletMode")) {
                scene.getStylesheets().add(getClass().getResource("/game_1/style1.css").toExternalForm());
            } else {
                scene.getStylesheets().add(getClass().getResource("/game_1/style1.css").toExternalForm());
            }

            stage.setScene(scene);
            stage.setTitle("Game 1 scene");

            stage.show();

        } catch (IOException e) {
            e.printStackTrace();
        }

    }

    @FXML
    private void endGamePopUp(String color, String reason) {

        FXMLLoader fxmlLoader = new FXMLLoader(MainPageApplication.class.getResource("/game_1/game-1-scene-3.fxml"));
        try {


            Stage stage = new Stage();
            Scene scene = new Scene(fxmlLoader.load());

            Game1_EndGame_Controller ctrlr = fxmlLoader.getController();
            ctrlr.setController(this);

            if (reason.equals("Draw")) {
                ctrlr.winnerLabel.setText("Tie game");
                ctrlr.reasonLabel.setText("Draw");
            } else {
                ctrlr.winnerLabel.setText(color + " wins !!");
                ctrlr.reasonLabel.setText(reason);
            }


            if (!jsonSettings.getBoolean("tabletMode")) {
                //scene.getStylesheets().add(getClass().getResource("/game_1/style1.css").toExternalForm());
            } else {
                //scene.getStylesheets().add(getClass().getResource("/game_1/style1.css").toExternalForm());
            }

            stage.setScene(scene);
            stage.setMaximized(false);
            stage.setMaximized(true);
            stage.setTitle("Game 1 endgame");

            stage.show();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void promoteOnTheBoard(String type, String color, int y, int x) {
        int[] position = new int[]{y, x};
        Piece oldPiece = board.boardPiecesPositions[y][x];

        board.boardPiecesPositions[y][x] = null;

        Piece newPiece = null;

        switch (type) {
            case "QU":
                newPiece = new Queen(board.boardPiecesPositions, color, position);
                break;
            case "KN":
                newPiece = new Knight(board.boardPiecesPositions, color, position);
                break;
            case "BI":
                newPiece = new Bishop(board.boardPiecesPositions, color, position);
                break;
            case "RO":
                newPiece = new Rook(board.boardPiecesPositions, color, position);
                break;
        }

        if (newPiece != null) {
            // Sauvegarder la promotion dans l'historique des coups
            Piece.saveMove(board, newPiece, oldPiece.position, oldPiece, "promotion", position);

            // Recalculer l'état du jeu (check, checkmate, draw)
            Board.controlCheck(board);

            resetBoardStyle();
            renderBoard(board.boardPiecesPositions);
        }
    }

    /**
     * Scans the bot's promotion row and automatically promotes its pieces to queens     *
     */
    private void autoPromoteBotPawns() {
        int botPromotionRow = chessBot.botColor.equals("white") ? 0 : 7;

        for (int col = 0; col < BOARD_SIZE; col++) {
            Piece piece = board.getPceFromPosition(botPromotionRow, col);

            if (piece != null && piece.color.equals(chessBot.botColor) && piece.getFormattedName().contains("PA")) {
                promoteOnTheBoard("QU", chessBot.botColor, botPromotionRow, col);
            }
        }
    }
}