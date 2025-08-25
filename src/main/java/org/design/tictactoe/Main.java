package org.design.tictactoe;

import org.design.tictactoe.enums.Symbol;
import org.design.tictactoe.model.Board;
import org.design.tictactoe.playerStrategy.HumanPlayer;
import org.design.tictactoe.playerStrategy.Player;

public class Main {
    public static void main(String[] args) {
        Player p1 = new HumanPlayer("Alice", Symbol.X);
        Player p2 = new HumanPlayer("Bob", Symbol.O);
        Board board = new Board(3);
        board.printBoard();
        TicTacToeGame game = new TicTacToeGame(p1, p2, board); // 3x3 board
        game.startGame();
    }
}
