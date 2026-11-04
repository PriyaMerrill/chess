package server;

import com.google.gson.Gson;
import dataaccess.DataAccessException;
import service.AlreadyTakenException;
import service.BadRequestException;
import service.GameService;
import io.javalin.http.Context;
import service.UnauthorizedActionException;

import java.util.Map;

public class GameHandler {
    private final GameService service;
    private final Gson gson = new Gson();

    //the request bodies. using json keys
    private record CreateGameRequest(String gameName){

    }
    private record JoinGameRequest(String playerColor, int gameID) {

    }
    public GameHandler(GameService service){
        this.service = service;
    }

    public void listGames(Context context) throws UnauthorizedActionException, DataAccessException {
        String token = context.header("authorization");
        var gamesCollection = service.listGames(token);
        responseBody(context, Map.of("games", gamesCollection));
    }

    public void createGame(Context context) throws UnauthorizedActionException, BadRequestException, DataAccessException {
        String token = context.header("authorization");
        CreateGameRequest request = gson.fromJson(context.body(), CreateGameRequest.class);
        int gameid = service.createGame(token, request.gameName());
        responseBody(context, Map.of("gameID", gameid));
    }

    public void joinGame(Context context) throws UnauthorizedActionException, BadRequestException, AlreadyTakenException, DataAccessException{
        String token = context.header("authorization");
        JoinGameRequest request = gson.fromJson(context.body(), JoinGameRequest.class);
        service.joinGame(token, request.playerColor(), request.gameID());
        responseBody(context, Map.of());
    }

    private void responseBody(Context context, Object body) {
        context.contentType("application/json");
        context.result(gson.toJson(body));
    }
}
