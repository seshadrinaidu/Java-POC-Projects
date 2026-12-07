package com.tictactoe;
import java.util.Scanner;
public class TicTacToe {
    static char[][] board = new char[3][3];
    static char player = 'X';
    static Scanner sc = new Scanner(System.in);
    static void main() {
        for (int i = 0; i < board.length; i++) {
            for (int j = 0; j < board[i].length; j++) {
                board[i][j] = ' ';
            }
        }
        while (true) {
            printBoard();
            System.out.println("----------------------------------------");
            System.out.println(player + " Your Turn!!!");
            System.out.print("Please choose row (0 - 2): ");
            int row = sc.nextInt();
            System.out.print("Please choose column (0 - 2): ");
            int col = sc.nextInt();
            if (row < 0 || row > 2 || col < 0 || col > 2
                    || board[row][col] != ' ') {
                System.out.println("Invalid Move! Please choose again!!!");
                continue;
            }
            board[row][col] = player;
            if (checkWinner()) {
                printBoard();
                System.out.println("Congratulations Player "
                        + player + " Won the Game!");
                break;
            }
            if (isBoardFull()) {
                printBoard();
                System.out.println("Game ended in a Draw!");
                break;
            }
            player = (player == 'X') ? 'O' : 'X';
        }
        sc.close();
    }

    private static boolean isBoardFull() {
        for (int i = 0; i < board.length; i++) {
            for (int j = 0; j < board[i].length; j++) {
                if (board[i][j] == ' ') {
                    return false;
                }
            }
        }
        return true;
    }
    private static void printBoard() {
        System.out.println(" -------------");
        for (int i = 0; i < board.length; i++) {
            System.out.print(" | ");
            for (int j = 0; j < board[i].length; j++) {
                char cell = board[i][j];
                System.out.print(cell + " | ");
            }
            System.out.println();
            System.out.println(" -------------");
        }
    }
    private static boolean checkWinner() {
        // Check rows
        for (int i = 0; i < board.length; i++) {
            if (board[i][0] == player
                    && board[i][1] == player
                    && board[i][2] == player) {
                return true;
            }
        }
        // Check columns
        for (int i = 0; i < board.length; i++) {
            if (board[0][i] == player
                    && board[1][i] == player
                    && board[2][i] == player) {
                return true;
            }
        }
        // Check primary diagonal
        if (board[0][0] == player
                && board[1][1] == player
                && board[2][2] == player) {
            return true;
        }
        // Check secondary diagonal
        if (board[0][2] == player
                && board[1][1] == player
                && board[2][0] == player) {
            return true;
        }
        return false;
    }
}