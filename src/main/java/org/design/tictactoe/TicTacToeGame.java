package org.design.tictactoe;

import org.design.tictactoe.enums.GameStatusEnum;
import org.design.tictactoe.model.Board;
import org.design.tictactoe.model.Move;
import org.design.tictactoe.playerStrategy.Player;

public class TicTacToeGame {
    private Board board;
    private Player[] players;
    private int currentTurn;
    private GameStatusEnum status;

    public TicTacToeGame(Player playerX, Player playerO, Board board) {
        this.players = new Player[]{playerX, playerO};
        this.board = board;
        this.currentTurn = 0;
        this.status = GameStatusEnum.IN_PROGRESS;
    }

    public void startGame() {
        System.out.println("Game started");
        while (status == GameStatusEnum.IN_PROGRESS) {
            Player currentPlayer = players[currentTurn];
            Move move = currentPlayer.makeMove(board);
            if (board.placeSymbol(move)) {
                board.printBoard();
                status = board.checkWinner(move);
                currentTurn = (currentTurn + 1) % 2;
            } else {
                System.out.println("Invalid move... Try Again...!");
            }
        }

        System.out.println(STR."Game Over! Result: \{status}");
    }
}
