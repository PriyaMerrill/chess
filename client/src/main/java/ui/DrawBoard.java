package ui;

import chess.ChessBoard;
import chess.ChessGame;
import chess.ChessPiece;
import chess.ChessPosition;

import static ui.EscapeSequences.*;

public class DrawBoard {
    private static final int BOARD_LENGTH = 8;
    private static final String BOARD_COLORS = SET_BG_COLOR_LIGHT_GREY + SET_TEXT_COLOR_BLACK;

    private static final String COLORS_RESET = RESET_BG_COLOR + RESET_TEXT_COLOR;

    //draw board method, direction is side at the bottom of the screen
    public static String draw(ChessBoard board, ChessGame.TeamColor direction){
        boolean whitePOV = direction != ChessGame.TeamColor.BLACK;
        StringBuilder output = new StringBuilder();
        columnLabels(output, whitePOV);
        //top of screen to bottom of screen
        for (int step=0; step<BOARD_LENGTH; step++){
            int row = whitePOV ? BOARD_LENGTH - step : step + 1;
            addRow(output, board, row, whitePOV);
        }
        columnLabels(output, whitePOV);
        return output.toString();
    }

    //write line of column letters for both screen sides
    private static void columnLabels(StringBuilder output, boolean whitePOV){
        //3 blank spaces on the left
        output.append(BOARD_COLORS).append(("   "));
        for (int step=0; step<BOARD_LENGTH; step++){
            int col = whitePOV ? step + 1 : BOARD_LENGTH - step;
            char letter = (char) ('a' + col-1);
            //space everything out
            output.append(" ").append(letter).append(" ");
        }
        output.append(" ").append(COLORS_RESET).append("\n");
    }

    //add a row to the board. row number, 8 squares, row number again
    private static void addRow(StringBuilder output, ChessBoard board, int row, boolean whitePOV){
        String rowLabel = BOARD_COLORS + " " + row + " ";
        output.append(rowLabel);
        for (int step=0; step<BOARD_LENGTH; step++){
            //pieces sit under the right letter
            int col = whitePOV ? step + 1 : BOARD_LENGTH - step;
            addSquare(output, board, row, col);
        }
        output.append(rowLabel).append(COLORS_RESET).append("\n");
    }
    //adds one square with its background color and the piece thats on it
    private static void addSquare(StringBuilder output, ChessBoard board, int row, int col){
        boolean lightSquare = (row + col) % 2 == 1;
        output.append(lightSquare ? SET_BG_COLOR_WHITE : SET_BG_COLOR_BLACK);
        ChessPiece piece = board.getPiece(new ChessPosition(row, col));
        //empty piece
        if (piece == null){
            output.append("   ");
            return;
        }
        //red letters are white's blue letters are black's
        boolean whitePiece = piece.getTeamColor() == ChessGame.TeamColor.WHITE;
        output.append(whitePiece ? SET_TEXT_COLOR_RED : SET_TEXT_COLOR_WHITE);
        output.append("   ").append(pieceLetter(piece.getPieceType())).append(" ");
    }

    //letter for each kind of piece
    private static String pieceLetter(ChessPiece.PieceType type){
        return switch (type){
            case KING -> "K";
            case QUEEN -> "Q";
            case BISHOP -> "B";
            case KNIGHT -> "N";
            case ROOK -> "R";
            case PAWN -> "P";
        };
    }
}
