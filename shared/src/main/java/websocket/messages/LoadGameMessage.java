package websocket.messages;

import chess.ChessGame;

//sent by server when a client needs to build or redraw the board
public class LoadGameMessage extends ServerMessage{
    private final ChessGame game;
    public LoadGameMessage(ChessGame game){
        super(ServerMessageType.LOAD_GAME);
        this.game = game;
    }

    public ChessGame getGame() {
        return game;
    }
}
