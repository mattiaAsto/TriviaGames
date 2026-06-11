package object_classes;

import java.util.ArrayList;

public class ChessBot {

    public String botColor;

    private final int futureMovesIterations = 3;

    Board boardUnderAnalysis;

    public ChessBot(String color, Board board){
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

                        net += positionalBonus((int[]) firstLayerOfMoves.get(i)[3], botColor, firstBoard);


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
                bestWorstCase = firstMoney + positionalBonus(botTargetPos, botColor, firstBoard);
            }

            for (int j = 0; j < secondLayerOfMoves.size(); j++) {
                int secondMoney = (int) secondLayerOfMoves.get(j)[1];
                Board secondBoard = (Board) secondLayerOfMoves.get(j)[0];

                int worstForBot_atJ = Integer.MIN_VALUE;  // MAX

                ArrayList<Object[]> thirdLayerOfMoves = generateMovesFromScenario(secondBoard, botColor);

                if (thirdLayerOfMoves.isEmpty()) {
                    // Includiamo il bonus anche nei casi in cui l'albero si interrompe prima
                    worstForBot_atJ = firstMoney - secondMoney + positionalBonus(botTargetPos, botColor, firstBoard);
                }

                for (int k = 0; k < thirdLayerOfMoves.size(); k++) {
                    int thirdMoney = (int) thirdLayerOfMoves.get(k)[1];
                    Board thirdBoard = (Board) thirdLayerOfMoves.get(k)[0];

                    int bestForBot_atK = Integer.MAX_VALUE;  // MIN

                    ArrayList<Object[]> fourthLayerOfMoves = generateMovesFromScenario(thirdBoard, secondColor);

                    if (fourthLayerOfMoves.isEmpty()) {
                        bestForBot_atK = firstMoney + thirdMoney - secondMoney + positionalBonus(botTargetPos, botColor, firstBoard);
                    }


                    for (int l = 0; l < fourthLayerOfMoves.size(); l++) {
                        int fourthMoney = (int) fourthLayerOfMoves.get(l)[1];

                        // 💸 Calcolo del netto + Bonus Posizionale della mossa iniziale (i)
                        int net = (firstMoney + thirdMoney) - (secondMoney + fourthMoney);
                        net += positionalBonus(botTargetPos, botColor, firstBoard);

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

    private int positionalBonus(int[] targetPosition, String color, Board boardState) {
        int bonus = 0;
        int row = targetPosition[0];
        int col = targetPosition[1];

        // Déterminer si c'est le bot qui joue
        boolean isBot = color.equals(this.botColor);

        // ========== 1. CENTRE ==========
        // Le super-centre (cases d4, e4, d5, e5) - LE CŒUR DE LA PARTIE
        if ((row == 3 || row == 4) && (col == 3 || col == 4)) {
            bonus += 3;
        }
        // Centre élargi (carré c3-f6)
        else if (row >= 2 && row <= 5 && col >= 2 && col <= 5) {
            bonus += 1;
        }

        // ========== 2. MALUS DES BORDS ET COINS ==========
        // "Un cavalier au bord est mort" - perte de mobilité catastrophique
        if (col == 0 || col == 7) {
            bonus -= 2; // Colonnes A et H
        }
        if (row == 0 || row == 7) {
            bonus -= 1; // Première et huitième traverse
        }
        if ((row == 0 || row == 7) && (col == 0 || col == 7)) {
            bonus -= 3; // Les 4 coins sont mortels
        }

        // ========== 3. CASES FAIBLES (TROUS) ==========
        // Cases stratégiques souvent non-défendables par l'adversaire
        if (color.equals("white")) {
            // Forts blancs : e5, d5, f4, c4
            if ((row == 3 && col == 4) || (row == 3 && col == 3) ||
                    (row == 4 && col == 5) || (row == 4 && col == 2)) {
                bonus += 2;
            }
            // e6 et d6 (avancées dangereuses)
            if ((row == 2 && col == 4) || (row == 2 && col == 3)) {
                bonus += 1;
            }
        } else if (color.equals("black")) {
            // Forts noirs : e4, d4, c5, f5
            if ((row == 4 && col == 4) || (row == 4 && col == 3) ||
                    (row == 3 && col == 2) || (row == 3 && col == 5)) {
                bonus += 2;
            }
            // e3 et d3 (avancées dangereuses)
            if ((row == 5 && col == 4) || (row == 5 && col == 3)) {
                bonus += 1;
            }
        }

        // ========== 4. CONTRÔLE DES LONGUES DIAGONALES ==========
        // Les longues diagonales a1-h8 et a8-h1 sont très puissantes
        if ((row + col) % 2 == 0) {
            if (isOnLongDiagonal(row, col)) {
                bonus += 1;
            }
        }

        // ========== 5. BONUS D'AVANCÉE TERRITORIALE ==========
        if (color.equals("white")) {
            // Les blancs avancent vers la 8ème traverse (index 0)
            if (row <= 4 && row >= 2) {
                bonus += 1; // Infiltration
            }
            if (row == 1) {
                bonus += 4; // 7ème traverse : position d'écrasement
            }
            if (row == 0) {
                bonus += 6; // 8ème traverse : promotion imminente
            }
            if (row == 2) {
                bonus += 2;
            }
        } else if (color.equals("black")) {
            // Les noirs avancent vers la 1ère traverse (index 7)
            if (row >= 3 && row <= 5) {
                bonus += 1; // Infiltration
            }
            if (row == 6) {
                bonus += 4; // 2ème traverse : position d'écrasement
            }
            if (row == 7) {
                bonus += 6; // 1ère traverse : promotion imminente
            }
            if (row == 5) {
                bonus += 2;
            }
        }

        // ========== 6. SÉCURITÉ ET SORTIE DU ROI ==========
        if (color.equals("white") && row >= 5) {
            bonus += 1; // Cases de fuite du roi blanc
        }
        if (color.equals("black") && row <= 2) {
            bonus += 1; // Cases de fuite du roi noir
        }

        // ========== 7. CASES DE PROMOTION - BONUS/MALUS MASSIF ==========
        if (color.equals("white")) {
            // BONUS POUR PROMOTION BLANCHE (si c'est notre pion)
            if (row == 1) {
                if (isBot) {
                    bonus += 8; // BOT: pousse AGRESSIVEMENT sa promotion
                } else {
                    bonus += 6; // PLAYER: encourage la promotion
                }
            }
            // MALUS AVANT PROMOTION (rang 2, quasi-certain)
            if (row == 2) {
                if (isBot) {
                    bonus += 4; // Le bot anticipe sa promotion
                } else {
                    bonus += 3; // Le joueur aussi
                }
            }

            // MALUS POUR PION NOIR PRÊT À ÊTRE PROMU (on doit l'arrêter!)
            if (row == 6) { // Pion noir au rang 2
                if (isBot) {
                    bonus -= 7; // BOT: TRÈS penalisé si noir peut promouvoir
                } else {
                    bonus -= 5; // PLAYER: pénalisé aussi
                }
            }
            if (row == 7) { // Pion noir déjà promu (catastrophe)
                if (isBot) {
                    bonus -= 10; // BOT: CATASTROPHIQUE
                } else {
                    bonus -= 8; // PLAYER: très mauvais
                }
            }
        } else if (color.equals("black")) {
            // BONUS POUR PROMOTION NOIRE (si c'est notre pion)
            if (row == 6) {
                if (isBot) {
                    bonus += 8; // BOT: pousse AGRESSIVEMENT sa promotion
                } else {
                    bonus += 6; // PLAYER: encourage la promotion
                }
            }
            // MALUS AVANT PROMOTION (rang 5, quasi-certain)
            if (row == 5) {
                if (isBot) {
                    bonus += 4; // Le bot anticipe sa promotion
                } else {
                    bonus += 3; // Le joueur aussi
                }
            }

            // MALUS POUR PION BLANC PRÊT À ÊTRE PROMU (on doit l'arrêter!)
            if (row == 1) { // Pion blanc au rang 7
                if (isBot) {
                    bonus -= 7; // BOT: TRÈS penalisé si blanc peut promouvoir
                } else {
                    bonus -= 5; // PLAYER: pénalisé aussi
                }
            }
            if (row == 0) { // Pion blanc déjà promu (catastrophe)
                if (isBot) {
                    bonus -= 10; // BOT: CATASTROPHIQUE
                } else {
                    bonus -= 8; // PLAYER: très mauvais
                }
            }
        }

        // ========== 8. BONUS SÉCURITÉ DU ROI (Positionnel) ==========
        int[] wKing = boardState.whiteKingPos;
        int[] bKing = boardState.blackKingPos;

        // Vrai si le roi est sur les colonnes g, h (roque côté roi) ou a, b, c (roque côté reine)
        boolean whiteKingSafe = (wKing != null) && (wKing[1] >= 6 || wKing[1] <= 2);
        boolean blackKingSafe = (bKing != null) && (bKing[1] >= 6 || bKing[1] <= 2);

        if (color.equals("white")) {
            if (whiteKingSafe) bonus += 3;
            if (blackKingSafe) bonus -= 2;
            if (!whiteKingSafe && blackKingSafe) bonus -= 3;
        } else if (color.equals("black")) {
            if (blackKingSafe) bonus += 3;
            if (whiteKingSafe) bonus -= 2;
            if (!blackKingSafe && whiteKingSafe) bonus -= 3;
        }

        // ========== 9. COLONNES CENTRALES vs COLONNES LATÉRALES ==========
        if (col >= 2 && col <= 5) {
            bonus += 1;
        } else if (col == 0 || col == 7) {
            bonus -= 1;
        }

        // ========== 10. POSITIONS DE BLOCAGE ==========
        if (color.equals("white")) {
            if (row <= 2 && (col == 3 || col == 4)) {
                bonus += 2;
            }
        } else if (color.equals("black")) {
            if (row >= 5 && (col == 3 || col == 4)) {
                bonus += 2;
            }
        }

        // ========== 11. CASES D'ATTAQUE DIRECTE ==========
        if (color.equals("white") && row <= 3 && col >= 2 && col <= 5) {
            bonus += 1;
        }
        if (color.equals("black") && row >= 4 && col >= 2 && col <= 5) {
            bonus += 1;
        }

        // ========== 12. ANTI-ISOLE ==========
        if (row >= 2 && row <= 5 && col >= 2 && col <= 5) {
            bonus += 1;
        }

        return bonus;
    }

    // ========== MÉTHODE HELPER POUR LES DIAGONALES LONGUES ==========
    private boolean isOnLongDiagonal(int row, int col) {
        // Grande diagonale a1-h8
        if (row == col) {
            return true;
        }
        // Grande diagonale a8-h1
        if (row + col == 7) {
            return true;
        }
        // Ou les diagonales proches (bonus dégradé)
        if (Math.abs(row - col) <= 1 || Math.abs(row + col - 7) <= 1) {
            return true;
        }
        return false;
    }


    private boolean takeMove(int botMoney, int playerMoney, int botMoneyFinal, int playerMoneyFinal){
        return (botMoney - playerMoney) > (botMoneyFinal - playerMoneyFinal);
    }

    private ArrayList<Object[]> generateMovesFromScenario(Board startingScenario, String specificBotColor){
        ArrayList<Object[]> allPossibleScenarios = new ArrayList<>();

        Board currentBoardStatus = startingScenario.copyOfBoard();

        for (int i = 0; i < 8; i++){
            for (int j = 0; j < 8; j++){

                Piece piece = currentBoardStatus.getPceFromPosition(i, j);

                if (piece != null && piece.color.equals(specificBotColor)){


                    piece.checkPossibilities(currentBoardStatus, true);

                    if (piece.possibilities.isEmpty()) continue;

                    for (int k = 0; k < piece.possibilities.size(); k++){

                        Board tempBoard = currentBoardStatus.copyOfBoard();

                        Piece tempPiece = tempBoard.getPceFromPosition(i, j);

                        tempPiece.checkPossibilities(tempBoard, true);

                        int money = 0  ;

                        int[] start = tempPiece.position;
                        int[] target = tempPiece.possibilities.get(k);

                        if (tempBoard.getPceFromPosition(tempPiece.possibilities.get(k)[0], tempPiece.possibilities.get(k)[1]) != null){
                            money += tempBoard.getPceFromPosition(target[0], target[1]).botValue;
                        }


                        tempPiece.move(tempBoard, tempPiece.possibilities.get(k));


                        Object[] infos = new Object[] {tempBoard, money, start, target};
                        allPossibleScenarios.add(infos);
                    }

                }

            }
        }

        return allPossibleScenarios;

    }
}