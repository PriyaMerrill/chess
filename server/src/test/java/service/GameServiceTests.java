package service;

import dataaccess.AuthDAO;
import dataaccess.MemoryAuthDAO;
import dataaccess.MemoryGameDAO;
import dataaccess.MemoryUserDAO;
import model.AuthData;
import model.GameData;
import model.UserData;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class GameServiceTests {
    private GameService gameService;
    private String token;

    @BeforeEach
    public void setup() throws Exception{
        //services have to have the same AuthDAO or GameService
        AuthDAO authDAO = new MemoryAuthDAO();
        UserService userService = new UserService(new MemoryUserDAO(), authDAO);
        gameService = new GameService(authDAO, new MemoryGameDAO());

        AuthData auth = userService.register(new UserData("priya", "password", "priya@email.com"));
        token = auth.authToken();
    }

    @Test
    public void createGameWorks() throws Exception{
        int id = gameService.createGame(token, "game1");
        Assertions.assertTrue(id > 0);
    }

    @Test
    public void createGameBadTokenFails() {
        Assertions.assertThrows(UnauthorizedActionException.class, () -> gameService.createGame("bad", "game1"));
    }

    @Test
    public void listGamesWorks() throws Exception{
        gameService.createGame(token, "game1");
        gameService.createGame(token, "game2");

        Assertions.assertEquals(2, gameService.listGames(token).size());
    }

    @Test
    public void listGamesBadTokenFails(){
        Assertions.assertThrows(UnauthorizedActionException.class, () -> gameService.listGames("bad"));
    }

    @Test
    public void joinGameWorks() throws Exception{
        int id = gameService.createGame(token, "game1");
        gameService.joinGame(token, "WHITE", id);
        //read the game back to check it
        GameData game = gameService.listGames(token).iterator().next();
        Assertions.assertEquals("priya", game.whiteUsername());
        Assertions.assertNull(game.blackUsername());
    }

    @Test
    public void joinGameColorTakenFails() throws Exception{
        int id = gameService.createGame(token, "game1");
        gameService.joinGame(token, "WHITE", id);

        Assertions.assertThrows(AlreadyTakenException.class, () -> gameService.joinGame(token, "WHITE", id));
    }
}
