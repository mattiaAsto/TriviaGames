package object_classes.pieces;

import object_classes.Piece;

import java.util.ArrayList;

public class Bishop extends Piece {

    public Bishop(String color, int[]position, String id){
        super(color,position, id);
    }

    public void checkPossibilities(Piece [][] board) {
        this.possibilities.clear();
        this.possibilities=possibilitiesBishop(board,this.color,this.position);

    }
    protected static ArrayList<int[]> possibilitiesBishop(Piece [][] board, String color, int[]position){
        ArrayList<int[]> possibilities = new ArrayList<>();
        int j;

        // Diagonale Haut-Droite (i--, j++)
        if(position[0]!= 0 && position[1] != 7){
            j = position[1];
            for(int i = position[0]-1; i >= 0 && j < 7; i--){
                j++;
                if(board[i][j] == null){
                    possibilities.add(new int[]{i,j});
                } else if(!board[i][j].color.equals(color)) {
                    possibilities.add(new int[]{i,j});
                    break;
                } else {
                    break;
                }
            }
        }

        // Diagonale Haut-Gauche (i--, j--)
        if(position[0]!= 0 && position[1] != 0){
            j = position[1];
            for(int i = position[0]-1; i >= 0 && j > 0; i--){
                j--;
                if(board[i][j] == null){
                    possibilities.add(new int[]{i,j});
                } else if(!board[i][j].color.equals(color)) {
                    possibilities.add(new int[]{i,j});
                    break;
                } else {
                    break;
                }
            }
        }

        // Diagonale Bas-Droite (i++, j++)
        if(position[0]!= 7 && position[1] != 7){
            j = position[1];

            for(int i = position[0]+1; i < 8 && j < 7; i++){
                j++;
                if(board[i][j] == null){
                    possibilities.add(new int[]{i,j});
                } else if(!board[i][j].color.equals(color)) {
                    possibilities.add(new int[]{i,j});
                    break;
                } else {
                    break;
                }
            }
        }

        // Diagonale Bas-Gauche (i++, j--)
        if(position[0]!= 7 && position[1] != 0){
            j = position[1];

            for(int i = position[0]+1; i < 8 && j > 0; i++){
                j--;
                if(board[i][j] == null){
                    possibilities.add(new int[]{i,j});
                } else if(!board[i][j].color.equals(color)) {
                    possibilities.add(new int[]{i,j});
                    break;
                } else {
                    break;
                }
            }
        }
        return possibilities;
    }

}
