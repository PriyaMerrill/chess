package websocket.messages;

import chess.ChessGame;

//sent by server to one client when command is invalid
public class ErrorMessage extends ServerMessage{
    private final String errorMessage;
    public ErrorMessage(String errorMessage){
        super(ServerMessageType.ERROR);
        this.errorMessage = errorMessage;
    }

    public String getErrorMessage() {
        return errorMessage;
    }
}
