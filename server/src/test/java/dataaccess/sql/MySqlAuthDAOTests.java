package dataaccess.sql;

import dataaccess.DataAccessException;
import model.AuthData;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class MySqlAuthDAOTests {
    private MySqlAuthDAO dao;

    @BeforeEach
    public void setup() throws DataAccessException {
        DatabaseInitialize.createTables();
        dao = new MySqlAuthDAO();
        dao.clear();
    }

    @Test
    public void createAndGetAuth() throws DataAccessException {
        AuthData auth = new AuthData("token1234", "priya");
        dao.createAuth(auth);
        Assertions.assertEquals(auth, dao.getAuth("token1234"));
    }

    @Test
    public void getMissingAuthReturnsNull() throws DataAccessException {
        Assertions.assertNull(dao.getAuth("wrong"));
    }

    @Test
    public void deleteAuthRemovesIt() throws DataAccessException {
        dao.createAuth(new AuthData("token1234", "priya"));
        dao.deleteAuth("token1234");
        Assertions.assertNull(dao.getAuth("token1234"));
    }

    @Test
    public void createDuplicateTokenFails() throws DataAccessException {
        dao.createAuth(new AuthData("token1234", "priya"));
        Assertions.assertThrows(DataAccessException.class, () -> dao.createAuth(new AuthData("token1234", "someone")));
    }

    @Test
    public void clearRemovesAuths() throws DataAccessException {
        dao.createAuth(new AuthData("token1234", "priya"));
        dao.clear();
        Assertions.assertNull(dao.getAuth("token1234"));
    }
}
