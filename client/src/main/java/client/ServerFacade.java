package client;

import com.google.gson.Gson;
import model.AuthData;
import model.GameData;
import model.UserData;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Collection;

public class ServerFacade {
    //base address of server
    private final String serverUrl;
    //reuse client and gson for each request
    private final HttpClient httpClient = HttpClient.newHttpClient();
    private final Gson gson = new Gson();

    //records to show the json the server expects and returns
    private record LoginRequest(String username, String password){}
    private record CreateGameRequest(String gameName) {}
    private record CreateGameResponse(int gameID) {}
    private record JoinGameRequest(String playerColor, int gameID) {}
    private record ListGamesResponse(Collection<GameData> games){}
    private record ErrorResponse(String message){}


    public ServerFacade(int port){
        serverUrl = "http://localhost:" + port;
    }

    //one method for each endpoint each calls makeRequest

    //DELETE /db - wipes the database
    public void clear() throws ResponseException {
        makeRequest("DELETE", "/db", null, null, null);
    }

    //POST /user - body is UserData response is AuthData
    public AuthData register(String username, String password, String email) throws ResponseException{
        var body = new UserData(username, password, email);
        return makeRequest("POST", "/user", body, null, AuthData.class);
    }

    //POST /session - is register with no email
    public AuthData login(String username, String password) throws ResponseException {
        var body = new LoginRequest(username, password);
        return makeRequest("POST", "/session", body, null, AuthData.class);
    }

    //DELETE /session - no body and nothing is returned
    public void logout(String authToken) throws ResponseException{
        makeRequest("DELETE", "/session", null, authToken, null);
    }

    //POST /game - returns new gameID
    public int createGame(String authToken, String gameName) throws ResponseException {
        var body = new CreateGameRequest(gameName);
        CreateGameResponse response = makeRequest("POST", "/game", body, authToken, CreateGameResponse.class);
        return response.gameID();
    }

    //GET /game - server sends list this unwraps the list
    public Collection<GameData> listGames(String authToken) throws ResponseException{
        ListGamesResponse response = makeRequest("GET", "/game", null, authToken, ListGamesResponse.class);
        return response.games();
    }

    //PUT /game - playercolor is white or black
    public void joinGame(String authToken, String playerColor, int gameID) throws ResponseException {
        var body = new JoinGameRequest(playerColor, gameID);
        makeRequest("PUT", "/game", body, authToken, null);
    }

    //talk to HTTP

    //pass AuthData.class and get AuthData back
    private <T> T makeRequest(String method, String path, Object body, String authToken, Class<T> responseClass) throws ResponseException {
        //Start building request with full address
        HttpRequest.Builder builder = HttpRequest.newBuilder().uri(URI.create(serverUrl + path));

        if (authToken != null) {
            builder.header("Authorization", authToken);
        }

        //first body goes to json
        HttpRequest.BodyPublisher publisher = HttpRequest.BodyPublishers.noBody();
        if (body != null) {
            publisher = HttpRequest.BodyPublishers.ofString(gson.toJson(body));
            builder.header("Content-Type", "application/json");
        }
        builder.method(method, publisher);

        //send it and read whole response as a String
        HttpResponse<String> response;
        try {
            response = httpClient.send(builder.build(), HttpResponse.BodyHandlers.ofString());
        } catch (IOException | InterruptedException exception) {
            throw new ResponseException("Error: couldn't get to the server");
        }

        //fails outside 200-299
        if (response.statusCode() / 100 != 2) {
            throw new ResponseException(readErrorMessage(response.body()));
        }

        //response json turns into java object
        if (responseClass == null) {
            return null;
        }
        return gson.fromJson(response.body(), responseClass);
    }

    //make an easy to read error message
    private String readErrorMessage(String responseBody){
        try {
            ErrorResponse error = gson.fromJson(responseBody, ErrorResponse.class);
            if (error != null && error.message() != null) {
                return error.message();
            }
        } catch (RuntimeException exception) {
            //body not json so fail
        }
        return "Error: request failed";
    }
}
