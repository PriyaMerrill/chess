package dataaccess.sql;

import chess.ChessGame;
import dataaccess.DataAccessException;
import model.GameData;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class MySqlGameDAOTests {
    private MySqlGameDAO dao;

    @BeforeEach
    public void setup() throws DataAccessException {
        DatabaseInitialize.createTables();
        dao = new MySqlGameDAO();
        dao.clear();
    }

    @Test
    public void createAndGetGame() throws DataAccessException {
        int id = dao.createGame(new GameData(0, null, null, "game1", new ChessGame()));
        GameData found = dao.getGame(id);
        Assertions.assertEquals(id, found.gameID());
        Assertions.assertEquals("game1", found.gameName());
        Assertions.assertNull(found.whiteUsername());

        //back from json
        Assertions.assertEquals(new ChessGame().getBoard(), found.game().getBoard());
    }

    @Test
    public void getMissingGameReturnsNull() throws DataAccessException {
        Assertions.assertNull(dao.getGame(999));
    }

    @Test
    public void createGameAssignsIncreasingIDs() throws DataAccessException {
        int first = dao.createGame(new GameData(0, null, null, "a", new ChessGame()));
        int second = dao.createGame(new GameData(0, null, null, "b", new ChessGame()));

        Assertions.assertTrue(second > first);
    }

    @Test
    public void createGameWithNullNameFails() {
        Assertions.assertThrows(DataAccessException.class, () -> dao.createGame(new GameData(0, null, null, null, new ChessGame())));
    }

    @Test
    public void listGamesReturnsAll() throws DataAccessException {
        dao.createGame(new GameData(0, null, null, "a", new ChessGame()));
        dao.createGame(new GameData(0, null, null, "b", new ChessGame()));
        Assertions.assertEquals(2, dao.listGames().size());
    }

    @Test
    public void listGamesEmptyWhenNone() throws DataAccessException {
        Assertions.assertEquals(0, dao.listGames().size());
    }

    @Test
    public void updateGameChangesPlayer() throws DataAccessException {
        int id = dao.createGame(new GameData(0, null, null, "game1", new ChessGame()));
        GameData before = dao.getGame(id);
        dao.updateGame(new GameData(id, "priya", null, "game1", before.game()));
        Assertions.assertEquals("priya", dao.getGame(id).whiteUsername());
    }

    @Test
    public void updateMissingGameChangesNothing() throws DataAccessException {
        dao.updateGame(new GameData(999, "priya", null, "ghost", new ChessGame()));
        Assertions.assertNull(dao.getGame(999));
    }

    @Test
    public void clearRemovesGames() throws DataAccessException {
        dao.createGame(new GameData(0, null, null, "a", new ChessGame()));
        dao.clear();
        Assertions.assertEquals(0, dao.listGames().size());
    }
}
