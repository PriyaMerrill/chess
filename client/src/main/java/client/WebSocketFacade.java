package client;

import com.google.gson.Gson;
import jakarta.websocket.*;
import websocket.messages.ErrorMessage;
import websocket.messages.LoadGameMessage;
import websocket.messages.NotificationMessage;
import websocket.messages.ServerMessage;

import java.net.URI;

import chess.ChessMove;
import websocket.commands.MakeMoveCommand;
import websocket.commands.UserGameCommand;

public class WebSocketFacade extends Endpoint {
    private final Session session;
    private final ServerMessageObserver observer;
    private final Gson gson = new Gson();

    public WebSocketFacade(int port, ServerMessageObserver observer) throws ResponseException{
        this.observer = observer;
        try {
            //ws is the path the server listens on
            URI uri = new URI("ws://localhost:" + port + "/ws");
            WebSocketContainer container = ContainerProvider.getWebSocketContainer();
            session = container.connectToServer(this, uri);
            //runs whenever server sends text
            session.addMessageHandler(new MessageHandler.Whole<String>() {
                @Override
                public void onMessage(String json){
                    handleMessage(json);
                }
            });
        } catch (Exception exception){
            throw new ResponseException("Error: couldn't connect to the game server");
        }
    }

    //Endpoint requirement
    @Override
    public void onOpen(Session session, EndpointConfig config){

    }

    //turn json into the right kind of message
    private void handleMessage(String json){
        //first find type then get full message
        ServerMessage message = gson.fromJson(json, ServerMessage.class);
        switch (message.getServerMessageType()){
            case LOAD_GAME -> observer.notify(gson.fromJson(json, LoadGameMessage.class));
            case ERROR -> observer.notify(gson.fromJson(json, ErrorMessage.class));
            case NOTIFICATION -> observer.notify(gson.fromJson(json, NotificationMessage.class));
        }
    }

    //every command goes out by object to json and json over the connection
    private void send(UserGameCommand command) throws ResponseException{
        try{
            session.getBasicRemote().sendText(gson.toJson(command));
        } catch (Exception exception) {
            throw new ResponseException("Error: lost connection to the game server");
        }
    }

    public void connect(String authToken, int gameID) throws ResponseException{
        send(new UserGameCommand(UserGameCommand.CommandType.CONNECT, authToken, gameID));
    }

    public void makeMove(String authToken, int gameID, ChessMove move) throws ResponseException{
        send(new MakeMoveCommand(authToken, gameID, move));
    }

    public void resign(String authToken, int gameID) throws ResponseException{
        send(new UserGameCommand(UserGameCommand.CommandType.RESIGN, authToken, gameID));
    }

    //close connection
    public void leave(String authToken, int gameID) throws ResponseException{
        send(new UserGameCommand(UserGameCommand.CommandType.LEAVE, authToken, gameID));
        try {
            session.close();
        } catch (Exception exception){
            throw new ResponseException("Error: couldn't close connection");
        }
    }
}
