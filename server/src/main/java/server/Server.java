package server;

import com.google.gson.Gson;
import dataaccess.*;
import dataaccess.sql.*;
import dataaccess.sql.MySqlAuthDAO;
import dataaccess.sql.MySqlGameDAO;
import dataaccess.sql.MySqlUserDAO;
import io.javalin.*;
import server.websocket.WebSocketHandler;
import service.*;
import io.javalin.http.Context;

import java.util.Map;

public class Server {

    private final Javalin javalin;
    private final Gson gson = new Gson();

    // Register endpoints and exception handlers
    public Server() {
        try {
            DatabaseInitialize.createTables();
        } catch (DataAccessException ex){
            throw new RuntimeException(ex);
        }

        //changed to sql DAOs
        UserDAO userDAO = new MySqlUserDAO();
        AuthDAO authDAO = new MySqlAuthDAO();
        GameDAO gameDAO = new MySqlGameDAO();

        UserService userService = new UserService(userDAO, authDAO);
        GameService gameService = new GameService(authDAO, gameDAO);
        ClearService clearService = new ClearService(userDAO, authDAO, gameDAO);

        ClearHandler clearHandler = new ClearHandler(clearService);
        UserHandler userHandler = new UserHandler(userService);
        GameHandler gameHandler = new GameHandler(gameService);


        javalin = Javalin.create(config -> config.staticFiles.add("web"));

        //method and path to handler method
        javalin.delete("/db", clearHandler::clear);
        javalin.post("/user", userHandler::register);
        javalin.post("/session", userHandler::login);
        javalin.delete("/session", userHandler::logout);
        javalin.get("/game", gameHandler::listGames);
        javalin.post("/game", gameHandler::createGame);
        javalin.put("/game", gameHandler::joinGame);

        //every websocket message sent to /ws goes to onMessage
        WebSocketHandler webSocketHandler = new WebSocketHandler(authDAO, gameDAO);
        javalin.ws("/ws", ws ->
                ws.onMessage(webSocketHandler::onMessage));

        //Exception to status code
        javalin.exception(BadRequestException.class, (e,context) -> error(context, 400, e.getMessage()));
        javalin.exception(UnauthorizedActionException.class,(e, context) -> error(context, 401, e.getMessage()));
        javalin.exception(AlreadyTakenException.class, (e, context) -> error(context, 403, e.getMessage()));
        javalin.exception(DataAccessException.class, (e,context) -> error(context, 500, e.getMessage()));
        javalin.exception(Exception.class, (e, context) -> error(context, 500, "Error: " + e.getMessage()));

    }

    //easier to write the message with error method to use
    private void error(Context context, int status, String message){
        context.status(status);
        context.contentType("application/json");
        context.result(gson.toJson(Map.of("message", message)));
    }

    public int run(int desiredPort) {
        javalin.start(desiredPort);
        return javalin.port();
    }

    public void stop() {
        javalin.stop();
    }
}
