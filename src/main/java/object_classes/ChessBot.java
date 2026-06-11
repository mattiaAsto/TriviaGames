package object_classes;

import java.util.ArrayList;

public class ChessBot {

    private final int futureMovesIterations = 3;
    public String botColor;
    Board boardUnderAnalysis;

    public ChessBot(String color, Board board) {
        this.botColor = color;
        boardUnderAnalysis = board;
    }

    public String old_runNextMove(Board scenario) {

        int[] targetPieceToMove = new int[2];
        int[] positionPieceToMove = new int[2];
        int botMoneyFinal = Integer.MIN_VALUE;

        scenario.printBoard();

        String secondColor = botColor.equals("white") ? "black" : "white";

        ArrayList<Object[]> firstLayerOfMoves = generateMovesFromScenario(scenario, botColor);

        for (int i = 0; i < firstLayerOfMoves.size(); i++) {
            int firstMoney = (int) firstLayerOfMoves.get(i)[1];
            Board firstBoard = (Board) firstLayerOfMoves.get(i)[0];

            // player minimizza → inizia a MAX_VALUE
            int bestWorstCase = Integer.MAX_VALUE;

            ArrayList<Object[]> secondLayerOfMoves = generateMovesFromScenario(firstBoard, secondColor);

            for (int j = 0; j < secondLayerOfMoves.size(); j++) {
                int secondMoney = (int) secondLayerOfMoves.get(j)[1];
                Board secondBoard = (Board) secondLayerOfMoves.get(j)[0];

                // bot massimizza → inizia a MIN_VALUE
                int worstForBot_atJ = Integer.MIN_VALUE;

                ArrayList<Object[]> thirdLayerOfMoves = generateMovesFromScenario(secondBoard, botColor);

                for (int k = 0; k < thirdLayerOfMoves.size(); k++) {
                    int thirdMoney = (int) thirdLayerOfMoves.get(k)[1];
                    Board thirdBoard = (Board) thirdLayerOfMoves.get(k)[0];

                    // player minimizza → inizia a MAX_VALUE
                    int bestForBot_atK = Integer.MAX_VALUE;

                    ArrayList<Object[]> fourthLayerOfMoves = generateMovesFromScenario(thirdBoard, secondColor);

                    for (int l = 0; l < fourthLayerOfMoves.size(); l++) {
                        int fourthMoney = (int) fourthLayerOfMoves.get(l)[1];

                        int net = (firstMoney + thirdMoney) - (secondMoney + fourthMoney);

                        net += positionalBonus((int[]) firstLayerOfMoves.get(i)[3], botColor);


                        // layer 4: player minimizza
                        bestForBot_atK = Math.min(bestForBot_atK, net);
                    }

                    // layer 3: bot massimizza
                    worstForBot_atJ = Math.max(worstForBot_atJ, bestForBot_atK);
                }

                // layer 2: player minimizza
                bestWorstCase = Math.min(bestWorstCase, worstForBot_atJ);
            }

            // layer 1: bot sceglie la mossa con il netto garantito più alto
            if (bestWorstCase > botMoneyFinal) {
                botMoneyFinal = bestWorstCase;
                positionPieceToMove = (int[]) firstLayerOfMoves.get(i)[2];
                targetPieceToMove = (int[]) firstLayerOfMoves.get(i)[3];
            }
        }

        System.out.println("Location: " + positionPieceToMove[0] + ":" + positionPieceToMove[1]);
        System.out.println("Target: " + targetPieceToMove[0] + ":" + targetPieceToMove[1]);
        System.out.println("Balance: " + botMoneyFinal);
        Piece pieceToMove = scenario.getPceFromPosition(positionPieceToMove[0], positionPieceToMove[1]);
        pieceToMove.move(scenario, targetPieceToMove);

        return pieceToMove.color;
    }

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

            // 📌 Recuperiamo la coordinata di destinazione della prima mossa del bot per il bonus
            int[] botTargetPos = (int[]) firstLayerOfMoves.get(i)[3];

            int bestWorstCase = Integer.MAX_VALUE;  // MIN

            ArrayList<Object[]> secondLayerOfMoves = generateMovesFromScenario(firstBoard, secondColor);

            if (secondLayerOfMoves.isEmpty()) {
                // Se non ci sono mosse successive, il valore è il guadagno immediato + il bonus posizionale
                bestWorstCase = firstMoney + positionalBonus(botTargetPos, botColor);
            }

            for (int j = 0; j < secondLayerOfMoves.size(); j++) {
                int secondMoney = (int) secondLayerOfMoves.get(j)[1];
                Board secondBoard = (Board) secondLayerOfMoves.get(j)[0];

                int worstForBot_atJ = Integer.MIN_VALUE;  // MAX

                ArrayList<Object[]> thirdLayerOfMoves = generateMovesFromScenario(secondBoard, botColor);

                if (thirdLayerOfMoves.isEmpty()) {
                    // Includiamo il bonus anche nei casi in cui l'albero si interrompe prima
                    worstForBot_atJ = firstMoney - secondMoney + positionalBonus(botTargetPos, botColor);
                }

                for (int k = 0; k < thirdLayerOfMoves.size(); k++) {
                    int thirdMoney = (int) thirdLayerOfMoves.get(k)[1];
                    Board thirdBoard = (Board) thirdLayerOfMoves.get(k)[0];

                    int bestForBot_atK = Integer.MAX_VALUE;  // MIN

                    ArrayList<Object[]> fourthLayerOfMoves = generateMovesFromScenario(thirdBoard, secondColor);

                    if (fourthLayerOfMoves.isEmpty()) {
                        bestForBot_atK = firstMoney + thirdMoney - secondMoney + positionalBonus(botTargetPos, botColor);
                    }

                    for (int l = 0; l < fourthLayerOfMoves.size(); l++) {
                        int fourthMoney = (int) fourthLayerOfMoves.get(l)[1];

                        // 💸 Calcolo del netto + Bonus Posizionale della mossa iniziale (i)
                        int net = (firstMoney + thirdMoney) - (secondMoney + fourthMoney);
                        net += positionalBonus(botTargetPos, botColor);

                        bestForBot_atK = Math.min(bestForBot_atK, net);

                        // ✂️ beta cutoff layer 4
                        if (bestForBot_atK <= alpha) break;
                    }

                    worstForBot_atJ = Math.max(worstForBot_atJ, bestForBot_atK);

                    // ✂️ alpha cutoff layer 3
                    if (worstForBot_atJ >= beta) break;
                }

                bestWorstCase = Math.min(bestWorstCase, worstForBot_atJ);

                // ✂️ beta cutoff layer 2
                if (bestWorstCase <= alpha) break;
            }

            if (bestWorstCase > botMoneyFinal) {
                botMoneyFinal = bestWorstCase;
                positionPieceToMove = (int[]) firstLayerOfMoves.get(i)[2];
                targetPieceToMove = (int[]) firstLayerOfMoves.get(i)[3];
            }

            // aggiorna alpha layer 1
            alpha = Math.max(alpha, botMoneyFinal);
        }

        System.out.println("Location: " + positionPieceToMove[0] + ":" + positionPieceToMove[1]);
        System.out.println("Target: " + targetPieceToMove[0] + ":" + targetPieceToMove[1]);
        System.out.println("Netto garantito: " + botMoneyFinal);

        // 💡 NOTA: Ricordati di aggiungere l'esecuzione effettiva della mossa come facevi nella vecchia versione!
        Piece pieceToMove = scenario.getPceFromPosition(positionPieceToMove[0], positionPieceToMove[1]);
        pieceToMove.checkPossibilities(scenario, true);
        pieceToMove.move(scenario, targetPieceToMove);

        return pieceToMove.color;

    }

    //Claude AI has proposed this solution to avoid 0 balance moves
    private int positionalBonus(int[] targetPosition, String color) {
        int bonus = 0;
        int row = targetPosition[0];
        int col = targetPosition[1];

        // bonus per controllo del centro (colonne 3,4 e righe centrali)
        if (col >= 2 && col <= 5) bonus += 1;
        if (col >= 3 && col <= 4) bonus += 1;

        // bonus per avanzare verso il nemico
        if (color.equals("white") && row <= 4) bonus += 1;
        if (color.equals("black") && row >= 3) bonus += 1;

        return bonus;
    }

    private boolean takeMove(int botMoney, int playerMoney, int botMoneyFinal, int playerMoneyFinal) {
        return (botMoney - playerMoney) > (botMoneyFinal - playerMoneyFinal);
    }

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

                        if (tempBoard.getPceFromPosition(tempPiece.possibilities.get(k)[0], tempPiece.possibilities.get(k)[1]) != null) {
                            money += tempBoard.getPceFromPosition(target[0], target[1]).botValue;
                        }


                        tempPiece.move(tempBoard, tempPiece.possibilities.get(k));


                        Object[] infos = new Object[]{tempBoard, money, start, target};
                        allPossibleScenarios.add(infos);
                    }

                }

            }
        }

        return allPossibleScenarios;

    }
}
