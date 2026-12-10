package server.websocket;

import org.eclipse.jetty.websocket.api.Session;

import java.io.IOException;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

//remembers which open connections are watching which game
public class ConnectionManager {
    //gameid maps to every connection in that game
    //concurrent version is safe when multiple clients can send at the same time
    private final Map<Integer, Set<Session>> connections = new ConcurrentHashMap<>();

    //put a connection into a game's group
    public void add(int gameID, Session session){
        //computeIfAbsent means if this game has no set yet then make one
        connections.computeIfAbsent(gameID, id -> ConcurrentHashMap.newKeySet()).add(session);
    }
    //take a connection out of a game's group
    public void remove(int gameID, Session session){
        Set<Session> sessions = connections.get(gameID);
        if (sessions != null){
            sessions.remove(session);
        }
    }

    //send message to everyone in a game except one connection
    public void broadcast(int gameID, Session exclude, String json) throws IOException{
        Set<Session> sessions = connections.get(gameID);
        if(sessions == null){
            return;
        }
        for (Session session : sessions) {
            //skip connections that have closed and excluded one
            if (session.isOpen() && !session.equals(exclude)) {
                session.getRemote().sendString(json);
            }
        }
    }
}
