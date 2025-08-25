package org.design.tictactoe.playerStrategy;

import org.design.tictactoe.enums.Symbol;
import org.design.tictactoe.model.Board;
import org.design.tictactoe.model.Move;

import java.util.Scanner;

public class HumanPlayer extends Player {

    public HumanPlayer(String playerName, Symbol symbol) {
        super(playerName, symbol);
    }

    @Override
    public Move makeMove(Board board) {
        Scanner sc = new Scanner(System.in);
        int row;
        int column;

        while (true) {
            System.out.print(STR."\{playerName} (\{symbol}), enter row and column (0-based index): ");
            row = sc.nextInt();
            column = sc.nextInt();

            if (row >= 0 && row < board.getSize() && column >= 0 && column < board.getSize() &&
                    board.getCell(row, column).getSymbol().equals(Symbol.EMPTY)) {
                break;
            } else {
                System.out.println("Invalid Move... Try Again...!");
            }
        }
        return new Move(this, row, column);
    }
}
