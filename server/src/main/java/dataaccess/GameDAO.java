package dataaccess;

import model.GameData;

import java.util.Collection;

//info for game storage set up by gameID
public interface GameDAO {
    //looks up a game by ID
    GameData getGame(int gameID) throws DataAccessException;

    //saves a new game and returns the ID it has
    //storage makes sure IDs are never reused
    int createGame(GameData game) throws DataAccessException;

    //returns every game
    Collection<GameData> listGames() throws DataAccessException;

    //replaces the stored game that has the same gameID
    void updateGame(GameData game) throws DataAccessException;

    //clears all games
    void clear() throws DataAccessException;
}
