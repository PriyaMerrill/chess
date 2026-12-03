package client;

import model.AuthData;
import org.junit.jupiter.api.*;
import server.Server;

import static org.junit.jupiter.api.Assertions.*;


public class ServerFacadeTests {

    private static Server server;
    static ServerFacade facade;

    @BeforeAll
    public static void init() {
        server = new Server();
        var port = server.run(0);
        System.out.println("Started test HTTP server on " + port);
        facade = new ServerFacade(port);
    }

    @AfterAll
    static void stopServer() {
        server.stop();
    }

    @BeforeEach
    void clearDatabase() throws ResponseException{
        facade.clear();
    }

    //register tests
    @Test
    void registerPositive() throws ResponseException{
        AuthData authData = facade.register("player1", "password", "player1@email.com");
        assertNotNull(authData.authToken());
        assertTrue(authData.authToken().length() > 10);
        assertEquals("player1", authData.username());
    }
    @Test
    void registerNegative() throws ResponseException{
        facade.register("player1", "password", "player1@email.com");
        assertThrows(ResponseException.class, () -> facade.register("player1", "wrongPassword", "wrongEmail@email.com"));
    }

    //login tests
    @Test
    void loginPositive() throws ResponseException{
        var registerAuth = facade.register("player1", "password", "player1@email.com");
        var loginAuth = facade.login("player1", "password");
        assertEquals("player1", loginAuth.username());
        assertNotNull(loginAuth.authToken());
        assertFalse(loginAuth.authToken().isEmpty());
        assertNotEquals(registerAuth.authToken(), loginAuth.authToken());
    }
    @Test
    void loginNegative() throws ResponseException{
        facade.register("player1", "password", "player1@email.com");
        assertThrows(ResponseException.class, () -> facade.login("player1", "wrongPassword"));
    }

    //logout tests
    @Test
    void logoutPositive() throws ResponseException{
        var token = testUserAndToken();
        assertDoesNotThrow(() -> facade.logout(token));
        assertThrows(ResponseException.class, () -> facade.listGames(token));
    }
    @Test
    void logoutNegative(){
        var token = "invalidToken";
        assertThrows(ResponseException.class, () -> facade.logout(token));
    }

    //create game tests
    @Test
    void createGamePositive() throws ResponseException{
        var token = testUserAndToken();
        int gameID = facade.createGame(token, "Test Game");
        assertTrue(gameID > 0);
    }
    @Test
    void createGameNegative(){
        var token = "invalidToken";
        assertThrows(ResponseException.class, () -> facade.createGame(token, "Test Game"));
    }

    //list games tests
    @Test
    void listGamesPositive() throws ResponseException{
        var token = testUserAndToken();
        facade.createGame(token, "Test Game");
        var games = facade.listGames(token);
        assertEquals(1, games.size());
        var game = games.iterator().next();
        assertEquals("Test Game", game.gameName());
    }
    @Test
    void listGamesNegative(){
        var token = "invalidToken";
        assertThrows(ResponseException.class, () -> facade.listGames(token));
    }
    @Test
    void listGamesEmpty() throws ResponseException{
        var token = testUserAndToken();
        var games = facade.listGames(token);
        assertTrue(games.isEmpty());
    }

    //join game tests
    @Test
    void joinGamePositive() throws ResponseException{
        var token = testUserAndToken();
        int gameID = facade.createGame(token, "Test Game");
        facade.joinGame(token, "WHITE", gameID);
        var game = facade.listGames(token).iterator().next();
        assertEquals("player1", game.whiteUsername());
    }
    @Test
    void joinGameNegative() throws ResponseException{
        var token1 = testUserAndToken();
        var token2 = facade.register("player2", "password", "player2@email.com").authToken();
        int gameID = facade.createGame(token1, "Test Game");
        facade.joinGame(token1, "WHITE", gameID);
        assertThrows(ResponseException.class, () -> facade.joinGame(token2, "WHITE", gameID));
    }

    //clear test
    @Test
    void clearPositive() throws ResponseException{
        var token = facade.register("player1", "password", "player1@email.com").authToken();
        facade.createGame(token, "TestGame");
        facade.clear();
        assertThrows(ResponseException.class, () -> facade.listGames(token));
        assertThrows(ResponseException.class, () -> facade.login("player1", "password"));
        var newToken = facade.register("player2", "password", "player2@email.com").authToken();
        var games = facade.listGames(newToken);
        assertTrue(games.isEmpty());
    }


    //stop rewriting the test user information and auth token repeatedly
    //logged in user for tests to use to stop repeating that initialization in every test
    private String testUserAndToken() throws ResponseException{
        return facade.register("player1", "password", "player1@email.com").authToken();
    }
}
