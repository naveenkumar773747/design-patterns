package org.design.tictactoe.model;

import org.design.tictactoe.enums.GameStatusEnum;
import org.design.tictactoe.enums.Symbol;

import static org.design.tictactoe.util.CommonUtils.getCharacterFromSymbol;

public class Board {
    int size;
    Cell[][] cells;

    public Board(int size) {
        this.size = size;
        cells = new Cell[size][size];
        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                cells[i][j] = new Cell(i, j);
            }
        }
    }

    public int getSize() {
        return size;
    }

    public Cell[][] getCells() {
        return cells;
    }

    public Cell getCell(int row, int col) {
        return cells[row][col];
    }

    public void printBoard() {
        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                String s = getCharacterFromSymbol(cells[i][j].getSymbol());
                System.out.print(STR."\{s} ");
            }
            System.out.println();
        }
    }

    public boolean isFull() {
        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                if (cells[i][j].isEmpty())
                    return false;
            }
        }
        return true;
    }

    public boolean placeSymbol(Move move) {
        if (cells[move.getRow()][move.getColumn()].isEmpty()) {
            cells[move.getRow()][move.getColumn()].setSymbol(move.getPlayer().getSymbol());
            return true;
        }
        return false;
    }

    public GameStatusEnum checkWinner(Move move) {
        Symbol sym = move.getPlayer().getSymbol();
        int row = move.getRow();
        int col = move.getColumn();

        // Check row
        boolean win = true;
        for (int j = 0; j < size; j++)
            if (cells[row][j].getSymbol() != sym)
                win = false;
        if (win) return sym == Symbol.X ? GameStatusEnum.X_WINS : GameStatusEnum.O_WINS;


        // Check column
        win = true;
        for (int i = 0; i < size; i++)
            if (cells[i][col].getSymbol() != sym)
                win = false;
        if (win) return sym == Symbol.X ? GameStatusEnum.X_WINS : GameStatusEnum.O_WINS;

        // Check diagonal
        if (row == col) {
            win = true;
            for (int i = 0; i < size; i++)
                if (cells[i][i].getSymbol() != sym)
                    win = false;
            if (win) return sym == Symbol.X ? GameStatusEnum.X_WINS : GameStatusEnum.O_WINS;
        }

        // Check anti-diagonal
        if (row + col == size - 1) {
            win = true;
            for (int i = 0; i < size; i++)
                if (cells[i][size - 1 - i].getSymbol() != sym)
                    win = false;
            if (win) return sym == Symbol.X ? GameStatusEnum.X_WINS : GameStatusEnum.O_WINS;
        }

        return isFull() ? GameStatusEnum.DRAW : GameStatusEnum.IN_PROGRESS;
    }

    public GameStatusEnum checkWinnerTrial(Move move) {
        Symbol symbol = move.getPlayer().getSymbol();
        int row = move.getRow();
        int col = move.getColumn();

        //check for row
        boolean win = true;
        for (int j = 0; j < size; j++) {
            if (symbol != Symbol.EMPTY && symbol != cells[row][j].getSymbol()) {
                win = false;
            }
        }
        if (win) {
            return symbol == Symbol.X ? GameStatusEnum.X_WINS : GameStatusEnum.O_WINS;
        }

        //check for column
        win = true;
        for (int j = 0; j < size; j++) {
            if (symbol != cells[j][col].getSymbol()) {
                win = false;
            }
        }
        if (win) {
            return symbol == Symbol.X ? GameStatusEnum.X_WINS : GameStatusEnum.O_WINS;
        }

        //check for diagonal
        if (row == col) {
            win = true;
            for (int j = 0; j < size; j++) {
                if (symbol != cells[j][j].getSymbol()) {
                    win = false;
                }
            }
        }
        if (win) {
            return symbol == Symbol.X ? GameStatusEnum.X_WINS : GameStatusEnum.O_WINS;
        }


        return isFull() ? GameStatusEnum.DRAW : GameStatusEnum.IN_PROGRESS;
    }
}
