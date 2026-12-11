package ui;

import chess.ChessBoard;
import chess.ChessGame;
import chess.ChessPiece;
import chess.ChessPosition;

import java.util.Set;
import static ui.EscapeSequences.*;

public class DrawBoard {
    private static final int BOARD_LENGTH = 8;
    private static final String BOARD_COLORS = SET_BG_COLOR_LIGHT_GREY + SET_TEXT_COLOR_BLACK;

    private static final String COLORS_RESET = RESET_BG_COLOR + RESET_TEXT_COLOR;

    //draw board method, direction is side at the bottom of the screen
    public static String draw(ChessBoard board, ChessGame.TeamColor direction){
        //no highlighting: nothing selected and no targets
        return draw(board, direction, null, Set.of());
    }
    //same board but the selected square is yellow and the target squares are green
    public static String draw(ChessBoard board, ChessGame.TeamColor direction,
                              ChessPosition selected, Set<ChessPosition> targets){
        boolean whitePOV = direction != ChessGame.TeamColor.BLACK;
        StringBuilder output = new StringBuilder();
        columnLabels(output, whitePOV);
        //top of screen to bottom of screen
        for (int step=0; step<BOARD_LENGTH; step++){
            int row = whitePOV ? BOARD_LENGTH - step : step + 1;
            addRow(output, board, row, whitePOV, selected, targets);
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
        output.append("   ").append(COLORS_RESET).append("\n");
    }

    //add a row to the board. row number, 8 squares, row number again
    private static void addRow(StringBuilder output, ChessBoard board, int row, boolean whitePOV,
                               ChessPosition selected, Set<ChessPosition> targets){
        String rowLabel = BOARD_COLORS + " " + row + " ";
        output.append(rowLabel);
        for (int step=0; step<BOARD_LENGTH; step++){
            //pieces sit under the right letter
            int col = whitePOV ? step + 1 : BOARD_LENGTH - step;
            ChessPosition position = new ChessPosition(row, col);
            output.append(squareColor(position, selected, targets));
            addPiece(output, board.getPiece(position));
        }
        output.append(rowLabel).append(COLORS_RESET).append("\n");
    }
    //picks the background: yellow for the chosen piece, green for where it can go
    private static String squareColor(ChessPosition position, ChessPosition selected, Set<ChessPosition> targets){
        if (position.equals(selected)){
            return SET_BG_COLOR_YELLOW;
        }
        boolean lightSquare = (position.getRow() + position.getColumn()) % 2 == 1;
        if (targets.contains(position)){
            return lightSquare ? SET_BG_COLOR_GREEN : SET_BG_COLOR_DARK_GREEN;
        }
        return lightSquare ? SET_BG_COLOR_WHITE : SET_BG_COLOR_BLACK;
    }

    //adds the piece letter in its color, or blank space for an empty square
    private static void addPiece(StringBuilder output, ChessPiece piece){
        if (piece == null){
            output.append("   ");
            return;
        }
        //red letters are white's blue letters are black's
        boolean whitePiece = piece.getTeamColor() == ChessGame.TeamColor.WHITE;
        output.append(whitePiece ? SET_TEXT_COLOR_RED : SET_TEXT_COLOR_BLUE);
        output.append(" ").append(pieceLetter(piece.getPieceType())).append(" ");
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
