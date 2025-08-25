package org.design.tictactoe.model;

import org.design.tictactoe.enums.Symbol;

public class Cell {
    int row;
    int column;
    Symbol symbol;

    public Cell(int row, int column) {
        this.row = row;
        this.column = column;
        this.symbol = Symbol.EMPTY;
    }

    boolean isEmpty() {
        return this.symbol == Symbol.EMPTY;
    }

    public void setSymbol(Symbol symbol) {
        this.symbol = symbol;
    }

    public Symbol getSymbol() {
        return symbol;
    }
}
