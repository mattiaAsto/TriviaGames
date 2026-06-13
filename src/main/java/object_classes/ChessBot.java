package object_classes;

import java.util.ArrayList;


//The AI was a big help in creating this class.
//The logic is exactly as we had envisioned, but the AI was especially helpful in optimizing the code.

/**
 * Class used for simulationg a player
 * The initial version of the bot vas created from scratch, AI was used to optimize code
 * Optimizations done are: MINMAX and alpha-beta pruning, see runNextMove javadoc for more infos
 */
public class ChessBot {

    private final int futureMovesIterations = 3;
    public String botColor;
    Board boardUnderAnalysis;

    /**
     * Constructor for the bot
     *
     * @param color color chosen for the bot
     * @param board Board to analyse, attribute is never used as runNexMove method takes a board as argument
     *              This choice was one to prevend thread syncronizations related to javafx UI
     */
    public ChessBot(String color, Board board) {
        this.botColor = color;
        boardUnderAnalysis = board;
    }


    /**
     * Methods that simulates all possible 4 moves starting from a board and chooses ther runs a specific move
     * The method uss both a MINMAX and alpha-beta prining algorithmo optimization suggested by AI
     * MINMAX : helps choose tzhe best moves for the bot and playier in the siimulation
     * Alpha-beta pruning : slims down runtime by avoiding exploration of un-helpful branches of the simulation (Big O reduction)
     *
     * @param scenario starting state of the board
     * @return color of the piece moved, needed for UI logic.
     */
    public String runNextMove(Board scenario) {

        int[] targetPieceToMove = new int[2];
        int[] positionPieceToMove = new int[2];
        int botMoneyFinal = Integer.MIN_VALUE;

        String secondColor = botColor.equals("white") ? "black" : "white";

        ArrayList<Object[]> firstLayerOfMoves = generateMovesFromScenario(scenario, botColor);

        int alpha = Integer.MIN_VALUE;
        int beta = Integer.MAX_VALUE;

        for (int i = 0; i < firstLayerOfMoves.size(); i++) {
            int firstMoney = (int) firstLayerOfMoves.get(i)[1];
            Board firstBoard = (Board) firstLayerOfMoves.get(i)[0];


            int[] botTargetPos = (int[]) firstLayerOfMoves.get(i)[3];

            int bestWorstCase = Integer.MAX_VALUE;  // MIN

            ArrayList<Object[]> secondLayerOfMoves = generateMovesFromScenario(firstBoard, secondColor);

            if (secondLayerOfMoves.isEmpty()) {
                // Si l'arbre s'arrête ici (ex: mat ou pat), on évalue ce premier plateau
                bestWorstCase = firstMoney + positionalBonus(botTargetPos, botColor, firstBoard);
            }

            for (int j = 0; j < secondLayerOfMoves.size(); j++) {
                int secondMoney = (int) secondLayerOfMoves.get(j)[1];
                Board secondBoard = (Board) secondLayerOfMoves.get(j)[0];

                int worstForBot_atJ = Integer.MIN_VALUE;  // MAX

                ArrayList<Object[]> thirdLayerOfMoves = generateMovesFromScenario(secondBoard, botColor);

                if (thirdLayerOfMoves.isEmpty()) {
                    // Si l'arbre s'arrête ici, on évalue le plateau actuel (secondBoard)
                    worstForBot_atJ = firstMoney - secondMoney + positionalBonus(botTargetPos, botColor, secondBoard);
                }

                for (int k = 0; k < thirdLayerOfMoves.size(); k++) {
                    int thirdMoney = (int) thirdLayerOfMoves.get(k)[1];
                    Board thirdBoard = (Board) thirdLayerOfMoves.get(k)[0];

                    int bestForBot_atK = Integer.MAX_VALUE;  // MIN

                    ArrayList<Object[]> fourthLayerOfMoves = generateMovesFromScenario(thirdBoard, secondColor);

                    if (fourthLayerOfMoves.isEmpty()) {
                        bestForBot_atK = firstMoney + thirdMoney - secondMoney + positionalBonus(botTargetPos, botColor, thirdBoard);
                    }

                    for (int l = 0; l < fourthLayerOfMoves.size(); l++) {
                        int fourthMoney = (int) fourthLayerOfMoves.get(l)[1];

                        Board fourthBoard = (Board) fourthLayerOfMoves.get(l)[0];

                        int net = (firstMoney + thirdMoney) - (secondMoney + fourthMoney);
                        net += positionalBonus(botTargetPos, botColor, fourthBoard);

                        bestForBot_atK = Math.min(bestForBot_atK, net);

                        if (bestForBot_atK <= alpha) break;
                    }

                    worstForBot_atJ = Math.max(worstForBot_atJ, bestForBot_atK);

                    if (worstForBot_atJ >= beta) break;
                }

                bestWorstCase = Math.min(bestWorstCase, worstForBot_atJ);

                if (bestWorstCase <= alpha) break;
            }

            if (bestWorstCase > botMoneyFinal) {
                botMoneyFinal = bestWorstCase;
                positionPieceToMove = (int[]) firstLayerOfMoves.get(i)[2];
                targetPieceToMove = (int[]) firstLayerOfMoves.get(i)[3];
            }

            alpha = Math.max(alpha, botMoneyFinal);
        }

        System.out.println("Location: " + positionPieceToMove[0] + ":" + positionPieceToMove[1]);
        System.out.println("Target: " + targetPieceToMove[0] + ":" + targetPieceToMove[1]);
        System.out.println("Netto garantito: " + botMoneyFinal);

        // Exécution du mouvement final
        Piece pieceToMove = scenario.getPceFromPosition(positionPieceToMove[0], positionPieceToMove[1]);
        pieceToMove.checkPossibilities(scenario, true);
        pieceToMove.move(scenario, targetPieceToMove);

        return pieceToMove.color;

    }


    /**
     * Method used to generate a bonus for specific moves and positions, used to
     *
     * @param targetPosition possible target fo the piece
     * @param color          color of the piece
     * @param boardState     current depth of simulation state
     * @return value of the bonus based on the situation
     * Code generated by AI, but understood by humans ;)
     */
    private int positionalBonus(int[] targetPosition, String color, Board boardState) {

        // ========== 0. MAT (Priorité Absolue) ==========
        if (color.equals("white")) {
            if (boardState.blackCheckMate) return 100000;
            if (boardState.whiteCheckMate) return -100000;
        } else if (color.equals("black")) {
            if (boardState.whiteCheckMate) return 100000;
            if (boardState.blackCheckMate) return -100000;
        }

        int bonus = 0;
        int row = targetPosition[0];
        int col = targetPosition[1];
        boolean isBot = color.equals(this.botColor);

        // ========== 1. IDENTIFICATION DE LA PIÈCE ET PHASE DE JEU ==========
        Piece piece = boardState.getPceFromPosition(row, col);

        int pieceCount = 0;
        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) {
                if (boardState.getPceFromPosition(r, c) != null) {
                    pieceCount++;
                }
            }
        }
        boolean isEndgame = (pieceCount <= 10);

        // ========== 2. COURSE À LA PROMOTION (Pour les pions) ==========
        // Si la pièce est un pion et qu'elle s'approche de la fin, on lui donne très envie d'avancer
        if (piece != null && piece.getClass().getSimpleName().equals("Pawn")) {
            if (color.equals("white") && row <= 2) bonus += 5; // Le pion blanc sent la promotion
            if (color.equals("black") && row >= 5) bonus += 5; // Le pion noir sent la promotion
        }

        // ========== 3. DÉVELOPPEMENT (Forcer à sortir toutes les pièces) ==========
        if (!isEndgame) {
            if (color.equals("white")) {
                // Malus si les Cavaliers ou Fous blancs n'ont pas bougé (Ligne 7)
                if (boardState.getPceFromPosition(7, 1) != null) bonus -= 2; // Cavalier B1
                if (boardState.getPceFromPosition(7, 2) != null) bonus -= 2; // Fou C1
                if (boardState.getPceFromPosition(7, 5) != null) bonus -= 2; // Fou F1
                if (boardState.getPceFromPosition(7, 6) != null) bonus -= 2; // Cavalier G1
                // Bonus pour la sortie des pions centraux
                if (row <= 5 && (col == 3 || col == 4)) bonus += 1;
            } else if (color.equals("black")) {
                // Malus si les Cavaliers ou Fous noirs n'ont pas bougé (Ligne 0)
                if (boardState.getPceFromPosition(0, 1) != null) bonus -= 2; // Cavalier B8
                if (boardState.getPceFromPosition(0, 2) != null) bonus -= 2; // Fou C8
                if (boardState.getPceFromPosition(0, 5) != null) bonus -= 2; // Fou F8
                if (boardState.getPceFromPosition(0, 6) != null) bonus -= 2; // Cavalier G8
                // Bonus pour la sortie des pions centraux
                if (row >= 2 && (col == 3 || col == 4)) bonus += 1;
            }
        }

        // ========== 4. RÈGLES GÉNÉRALES DE MILIEU DE PARTIE ==========
        if (!isEndgame) {
            // CENTRE
            if ((row == 3 || row == 4) && (col == 3 || col == 4)) bonus += 3;
            else if (row >= 2 && row <= 5 && col >= 2 && col <= 5) bonus += 1;

            // MALUS DES BORDS ET COINS
            if (col == 0 || col == 7) bonus -= 2;
            if (row == 0 || row == 7) bonus -= 1;
            if ((row == 0 || row == 7) && (col == 0 || col == 7)) bonus -= 3;

            // SÉCURITÉ DU ROI
            int[] wKing = boardState.whiteKingPos;
            int[] bKing = boardState.blackKingPos;
            boolean whiteKingSafe = (wKing != null) && (wKing[1] >= 6 || wKing[1] <= 2);
            boolean blackKingSafe = (bKing != null) && (bKing[1] >= 6 || bKing[1] <= 2);

            if (color.equals("white")) {
                if (whiteKingSafe) bonus += 3;
                if (!whiteKingSafe && blackKingSafe) bonus -= 3;
            } else if (color.equals("black")) {
                if (blackKingSafe) bonus += 3;
                if (!blackKingSafe && whiteKingSafe) bonus -= 3;
            }
        }

        // ========== 5. FIN DE PARTIE : LA TRAQUE DU ROI ==========
        if (isEndgame) {
            int[] oppKing = color.equals("white") ? boardState.blackKingPos : boardState.whiteKingPos;
            int[] myKing = color.equals("white") ? boardState.whiteKingPos : boardState.blackKingPos;

            if (oppKing != null) {
                // 1. Pousser le Roi adverse vers les bords/coins
                double distanceToCenterX = Math.abs(oppKing[0] - 3.5);
                double distanceToCenterY = Math.abs(oppKing[1] - 3.5);
                bonus += (int) ((distanceToCenterX + distanceToCenterY) * 3);

                // 2. Rapprocher notre propre Roi (Opposition)
                if (myKing != null) {
                    int distanceKingsX = Math.abs(myKing[0] - oppKing[0]);
                    int distanceKingsY = Math.abs(myKing[1] - oppKing[1]);
                    bonus -= (distanceKingsX + distanceKingsY) * 2;
                }
            }
        }

        // ========== 6. CONTRÔLE DES LONGUES DIAGONALES ==========
        if ((row + col) % 2 == 0 && isOnLongDiagonal(row, col)) {
            bonus += 1;
        }

        return bonus;
    }


    /**
     * Checks if piece occupies long diagonal
     *
     * @param row
     * @param col
     * @return true/false
     */
    private boolean isOnLongDiagonal(int row, int col) {
        if (row == col) return true;
        if (row + col == 7) return true;
        return Math.abs(row - col) <= 1 || Math.abs(row + col - 7) <= 1;
    }

    /**
     * Helper for runNextMove, creates all possible moves for every piece starting from a given board state and a given "tomove" color
     *
     * @param startingScenario starting state
     * @param specificBotColor color to move
     * @return ArraList of Object array
     * 0: Board  with move done
     * 1: Value of a possible eaten piece (called money)
     * 2: starting pos. of piece
     * 3: ending pos. of piece
     */
    private ArrayList<Object[]> generateMovesFromScenario(Board startingScenario, String specificBotColor) {
        ArrayList<Object[]> allPossibleScenarios = new ArrayList<>();

        Board currentBoardStatus = startingScenario.copyOfBoard();

        for (int i = 0; i < 8; i++) {
            for (int j = 0; j < 8; j++) {

                Piece piece = currentBoardStatus.getPceFromPosition(i, j);

                if (piece != null && piece.color.equals(specificBotColor)) {

                    piece.checkPossibilities(currentBoardStatus, true);

                    if (piece.possibilities.isEmpty()) continue;

                    for (int k = 0; k < piece.possibilities.size(); k++) {

                        Board tempBoard = currentBoardStatus.copyOfBoard();
                        Piece tempPiece = tempBoard.getPceFromPosition(i, j);
                        tempPiece.checkPossibilities(tempBoard, true);

                        int money = 0;
                        int[] start = tempPiece.position;
                        int[] target = tempPiece.possibilities.get(k);

                        // Argent gagné en mangeant une pièce
                        if (tempBoard.getPceFromPosition(target[0], target[1]) != null) {
                            money += tempBoard.getPceFromPosition(target[0], target[1]).botValue;
                        }


                        if (tempPiece.getClass().getSimpleName().equals("Pawn")) {
                            if (target[0] == 0 || target[0] == 7) {
                                money += 80;
                            }
                        }

                        tempPiece.move(tempBoard, target);

                        Object[] infos = new Object[]{tempBoard, money, start, target};
                        allPossibleScenarios.add(infos);
                    }
                }
            }
        }
        return allPossibleScenarios;
    }
}