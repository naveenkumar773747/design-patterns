package org.design.tictactoe.playerStrategy;

import org.design.tictactoe.enums.Symbol;
import org.design.tictactoe.model.Board;
import org.design.tictactoe.model.Move;

public abstract class Player {
    String playerName;
    Symbol symbol;

    public Player(String playerName, Symbol symbol) {
        this.playerName = playerName;
        this.symbol = symbol;
    }

    public String getPlayerName() {
        return playerName;
    }

    public Symbol getSymbol() {
        return symbol;
    }

    public abstract Move makeMove(Board board);
}
