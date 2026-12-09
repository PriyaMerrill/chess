package websocket.commands;

import chess.ChessMove;

//a normal command plus the move itself
public class MakeMoveCommand extends UserGameCommand {
    private final ChessMove move;

    public MakeMoveCommand(String authToken, Integer gameID, ChessMove move){
        //super will get the big command constructor, jsut has to include MakeMove
        super(CommandType.MAKE_MOVE, authToken, gameID);
        this.move = move;
    }

    public ChessMove getMove() {
        return move;
    }
}
