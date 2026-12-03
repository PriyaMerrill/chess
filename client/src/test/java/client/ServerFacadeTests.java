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


    @Test
    public void sampleTest() {
        Assertions.assertTrue(true);
    }

    //register tests
    @Test
    void registerPositive() throws ResponseException{
        AuthData authData = facade.register("player1", "password", "player1@email.com");
        Assertions.assertNotNull(authData.authToken());
        Assertions.assertTrue(authData.authToken().length() > 10);
        assertEquals("player1", authData.username());
    }
    @Test
    void registerNegative() throws ResponseException{
        facade.register("player1", "password", "player1@email.com");
        Assertions.assertThrows(ResponseException.class, () -> facade.register("player1", "wrongPassword", "wrongEmail@email.com"));
    }

    //login tests
    @Test
    void loginPositive() throws ResponseException{
        var registerAuth = facade.register("player1", "password", "player1@email.com");
        var loginAuth = facade.login("player1", "password");
        assertEquals("player1", loginAuth.username());
        assertNotNull(loginAuth.authToken().isEmpty());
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
        var authData = facade.register("player1", "password", "player1@email.com");
        var token = authData.authToken();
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
        var token = facade.register("player1", "password", "player1@email.com").authToken();
        int gameID = facade.createGame(token, "Test Game");
        assertTrue(gameID > 0);
    }
    @Test
    void createGameNegative(){
        var token = "invalidToken";
        assertThrows(ResponseException.class, () -> facade.createGame(token, "Test Game"));
    }
}
