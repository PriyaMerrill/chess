package websocket.messages;

//sent by server to tell clients something happened in the game
public class NotificationMessage extends ServerMessage{
    private final String message;
    public NotificationMessage(String message){
        super(ServerMessageType.NOTIFICATION);
        this.message = message;
    }

    public String getMessage(){
        return message;
    }
}
