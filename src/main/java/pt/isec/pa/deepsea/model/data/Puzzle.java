package pt.isec.pa.deepsea.model.data;

import java.io.Serializable;
/**
 * Gere a lógica do minijogo "Jogo do 15" numa grelha 4x4.
 * Controla o estado do tabuleiro, a validade dos movimentos e o limite de jogadas.
 * * @author Miguel Silva (Pessoa 3)
 */
public class Puzzle implements Serializable{
    private int [][] board;
    private int movesLeft;
    private int emptyRow, emptyCol;

    public Puzzle(){
        this.board = new int [4][4];
        this.movesLeft = IGameConstants.PUZZLE_MAX_MOVES;;
        initBoard();
    }
    private void initBoard(){
        int value = 1;
        for(int i=0; i<4; i++){
            for(int j=0; j<4; j++){
                if(i == 3 && j==3){
                    board[i][j]=0;
                    emptyRow = 3;
                    emptyCol = 3;
                }else{
                    board[i][j] = value++;
                }
            }

        }
    }

    public boolean isSolved(){
        int expected = 1;
        for(int i=0; i<4;i++){
            for(int j=0;j<4;j++){
                if(i==3 && j==3) return board[i][j]==0;
                if(board[i][j]!= expected++) return false;
            }
        }
        return true;
    }

    public boolean slide (Direction dir){
        int targetRow = emptyRow;
        int targetCol = emptyCol;

        switch (dir) {
            case UP    -> targetRow--; // Sobe (vai para a linha de cima)
            case DOWN  -> targetRow++; // Desce
            case LEFT  -> targetCol--; // Esquerda (coluna anterior)
            case RIGHT -> targetCol++; // Direita
        }
        if(targetRow < 0 || targetRow >= 4 || targetCol <0 || targetCol >= 4){
            return false;
        }

        board[emptyRow][emptyCol] = board[targetRow][targetCol];
        board[targetRow][targetCol]=0;

        emptyRow = targetRow;
        emptyCol = targetCol;

        movesLeft--;
        return true;

    }

    public void shuffle(){
        initBoard();
        int tries = 0;
        while (tries<100){
            Direction[] dirs = Direction.values();
            Direction randomDir = dirs[(int)(Math.random()*dirs.length)];
            if(slide(randomDir)) tries++;
        }
        movesLeft = IGameConstants.PUZZLE_MAX_MOVES;
    }
    public void reset() {
        shuffle();
    }

    public int [][] getBoard(){
        int [][] copy = new int [4][4];
        for(int i=0; i<4; i++) {
            System.arraycopy(board[i], 0, copy[i], 0, 4);
        }
        return copy;
        }
        public int getMovesLeft() {return movesLeft;}
        public int getEmptyRow() {return emptyRow;}
        public int getEmptyCol() {return emptyCol;}
}
