package dataaccess;

import model.GameData;

import java.util.Collection;
import java.util.HashMap;

public class MemoryGameDAO implements GameDAO{
    private final HashMap<Integer, GameData> games = new HashMap<>();

    //make sure IDs arent repeating
    private int nextID = 1;

    @Override
    public GameData getGame(int gameID){
        return games.get(gameID);
    }

    @Override
    public int createGame(GameData game){
        int id = nextID;
        nextID++;
        //new identical Record with different ID
        GameData storedData = new GameData(id, game.whiteUsername(), game.blackUsername(), game.gameName(), game.game());
        games.put(id, storedData);
        return id;
    }

    @Override
    public Collection<GameData> listGames(){
        return games.values();
    }

    @Override
    public void updateGame(GameData game){
        //replaces the entry with the latest version of the same game
        games.put(game.gameID(), game);
    }

    @Override
    public void clear(){
        games.clear();
    }


}