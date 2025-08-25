package org.design.tictactoe.model;

import org.design.tictactoe.playerStrategy.Player;

public class Move {
    Player player;
    int row;
    int column;


    public Move(Player player, int row, int column) {
        this.row = row;
        this.column = column;
        this.player = player;
    }

    public int getRow() {
        return row;
    }

    public int getColumn() {
        return column;
    }

    public Player getPlayer() {
        return player;
    }
}
