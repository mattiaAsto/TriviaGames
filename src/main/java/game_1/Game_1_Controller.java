package game_1;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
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
import java.util.concurrent.TimeUnit;

import javafx.stage.Stage;
import main_page.MainPageApplication;
import object_classes.Board;
import object_classes.Piece;
import object_classes.pieces.Bishop;
import object_classes.pieces.Knight;
import object_classes.pieces.Queen;
import object_classes.pieces.Rook;
import org.json.JSONArray;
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
    @FXML private Label player1Label;
    @FXML private Label player2Label;


    private static final int BOARD_SIZE = 8;
    private StackPane[][] squares = new StackPane[BOARD_SIZE][BOARD_SIZE];
    private StackPane selectedSquare = null;
    private boolean boardFlipped = false;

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

        player1Username = jsonSettings.getString("player1");
        player2Username = jsonSettings.getString("player2");

        // load the players json and search their index
        try {
            String content = new String(Files.readAllBytes(Paths.get("src/main/databases/stats.json")));
            jsonUsers = new JSONArray(content);

            for (int i = 0; i < jsonUsers.length(); i++) {
                if (jsonUsers.getJSONObject(i).getString("username").equals(player1Username)){
                    player1Index = i;
                }

                if (jsonUsers.getJSONObject(i).getString("username").equals(player2Username)){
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
    protected void handleTie() throws InterruptedException {
        runReplay();
    }

    protected void runReplay() throws InterruptedException {
        ArrayList<Object[]> history = board.reverseLastMoves();
        Board historyBoard = new Board(true);
        historyBoard.lastMoves = history;

        this.board = historyBoard;

        resetBoardStyle();
        renderBoard(board.boardPiecesPositions);

        // DISCLAIMER, this part, using multi thread has been created with the help of AI
        new Thread(() -> {
            for (int i = 0; i < history.size(); i++) {
                try {
                    Thread.sleep(2000);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }

                // In JavaFX si usa Platform.runLater
                javafx.application.Platform.runLater(() -> {
                    historyBoard.doMoveOnReplay();
                    resetBoardStyle();
                    renderBoard(historyBoard.boardPiecesPositions);
                    populateGraveyard();
                });
            }
        }).start();
    }

    @FXML
    protected void handleForfeit(){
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
     * Checks if one board has true variables on check, checkmate and draw
     *
     */
    private void checkEndOfGame(){


        if (board.whiteCheckMate){
            checkLabel.setText("White checkmate");

            if (!player2Username.equals("No player selected")){
                // Incrementing winner wins
                JSONObject player = jsonUsers.getJSONObject(player2Index);
                player.put("wins", player.getInt("wins") + 1);

                // Incrementing loser losses
                player = jsonUsers.getJSONObject(player1Index);
                player.put("losses", player.getInt("losses") + 1);

                try {
                    Files.write(Paths.get("src/main/databases/stats.json"), jsonUsers.toString(4).getBytes());
                }catch (IOException e){
                    e.printStackTrace();
                }
            }


            endGamePopUp("Black", "Checkmate");
        }

        if (board.blackCheckMate){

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

        if (board.draw){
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
     * @param piecesPositions 2d table with the positio ns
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

        checkEndOfGame();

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

    private void highlightSquares(StackPane clickedSquare){
        int y = GridPane.getRowIndex(clickedSquare);
        int x = GridPane.getColumnIndex(clickedSquare);

        Piece selectedPiece = board.getPceFromPosition(y, x);

        // ✅ Vérifier que la pièce existe avant de calculer les possibilités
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

                if (selectedPiece.color.equals(lastPlayingColor)){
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

                    detectPromotion(selectedPiece);

                } else if (board.getPceFromPosition(y_target, x_target) != null && !board.getPceFromPosition(y_target, x_target).color.equals(lastPlayingColor)){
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

    /**
     * Checks and manages the promotion of a pawn
     * @param piece
     * does a board refresh after promotion
     */
    private void detectPromotion(Piece piece){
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
    private void promotionPopUp(String color, int y, int x){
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


            if (!jsonSettings.getBoolean("tabletMode")){
                scene.getStylesheets().add(getClass().getResource("/game_1/style1.css").toExternalForm());
            } else {
                scene.getStylesheets().add(getClass().getResource("/game_1/style1.css").toExternalForm());
            }

            stage.setScene(scene);
            stage.setTitle("Game 1 scene");

            stage.show();

        }catch (IOException e) {
            e.printStackTrace();
        }

    }

    @FXML
    private void endGamePopUp(String color, String reason){

        FXMLLoader fxmlLoader = new FXMLLoader(MainPageApplication.class.getResource("/game_1/game-1-scene-3.fxml"));
        try {


            Stage stage = new Stage();
            Scene scene = new Scene(fxmlLoader.load());

            Game1_EndGame_Controller ctrlr = fxmlLoader.getController();
            ctrlr.setController(this);

            if (reason.equals("Draw")){
                ctrlr.winnerLabel.setText("Tie game");
                ctrlr.reasonLabel.setText("Draw");
            }else {
                ctrlr.winnerLabel.setText(color + " wins !!");
                ctrlr.reasonLabel.setText(reason);
            }


            if (!jsonSettings.getBoolean("tabletMode")){
                //scene.getStylesheets().add(getClass().getResource("/game_1/style1.css").toExternalForm());
            } else {
                //scene.getStylesheets().add(getClass().getResource("/game_1/style1.css").toExternalForm());
            }

            stage.setScene(scene);
            stage.setMaximized(false);
            stage.setMaximized(true);
            stage.setTitle("Game 1 endgame");

            stage.show();

        }catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void promoteOnTheBoard(String type, String color, int y, int x){
        int[] position = new int[]{y, x};
        Piece oldPiece = board.boardPiecesPositions[y][x];

        // Nettoyer la position AVANT de créer la nouvelle pièce
        board.boardPiecesPositions[y][x] = null;

        Piece newPiece = null;

        switch (type){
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

}