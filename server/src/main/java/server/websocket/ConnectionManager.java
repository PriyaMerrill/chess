package server.websocket;

import com.mysql.cj.Session;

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
}
