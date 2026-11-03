package service;

import dataaccess.*;
import model.UserData;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public class ClearServiceTests {
    @Test
    public void clearEmptiesEverything() throws Exception {
        //build the 3 DAOs once to share
        UserDAO userDAO = new MemoryUserDAO();
        AuthDAO authDAO = new MemoryAuthDAO();
        GameDAO gameDAO = new MemoryGameDAO();

        UserService userService = new UserService(userDAO, authDAO);
        GameService gameService = new GameService(authDAO, gameDAO);
        ClearService clearService = new ClearService(userDAO, authDAO, gameDAO);

        UserData user = new UserData("priya", "password", "priya@email.com");
        String token = userService.register(user).authToken();
        gameService.createGame(token, "game1");
        clearService.clear();

        Assertions.assertThrows(UnauthorizedActionException.class, () -> userService.login(user));
        Assertions.assertThrows(UnauthorizedActionException.class, () -> gameService.listGames(token));
    }
}
