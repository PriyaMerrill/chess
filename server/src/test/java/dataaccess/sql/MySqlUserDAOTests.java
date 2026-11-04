package dataaccess.sql;

import dataaccess.DataAccessException;
import model.UserData;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class MySqlUserDAOTests {
    private MySqlUserDAO dao;

    @BeforeEach
    public void setup() throws DataAccessException {
        DatabaseInitialize.createTables();

        dao = new MySqlUserDAO();
        dao.clear();
    }

    @Test
    public void createAndGetUser() throws DataAccessException{
        UserData user = new UserData("priya", "hash", "priya@email.com");
        dao.createUser(user);

        UserData found = dao.getUser("priya");
        Assertions.assertEquals(user, found);
    }

    @Test
    public void getMissingUserReturnsNull() throws DataAccessException{
        Assertions.assertNull(dao.getUser("nobody"));
    }

    @Test
    public void createDuplicateUserFails() throws DataAccessException{
        dao.createUser(new UserData("priya", "hash", "priya@email.com"));

        Assertions.assertThrows(DataAccessException.class, () -> dao.createUser(new UserData("priya", "other", "wrong@email.com")));
    }

    @Test
    public void clearRemoveUsers() throws DataAccessException{
        dao.createUser(new UserData("priya", "hash", "priya@email.com"));
        dao.clear();
        Assertions.assertNull(dao.getUser("priya"));
    }
 }
