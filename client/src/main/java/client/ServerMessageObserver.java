package client;

import websocket.messages.ServerMessage;


//anything to put in a message when server gets a websocket message
public interface ServerMessageObserver {
    void notify(ServerMessage message);
}
