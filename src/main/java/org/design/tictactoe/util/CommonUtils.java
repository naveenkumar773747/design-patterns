package org.design.tictactoe.util;

import org.design.tictactoe.enums.Symbol;

public class CommonUtils {
    public static String getCharacterFromSymbol(Symbol symbol) {
        if (symbol == Symbol.X) {
            return "X";
        } else if (symbol == Symbol.O) {
            return "O";
        } else {
            return "-";
        }
    }
}
