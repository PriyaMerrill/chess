package client;

import model.AuthData;
import model.GameData;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

public class ChessClient {
    private final ServerFacade facade;

    //logged in or logged out and get info from the last list

    private String authToken = null;
    private List<GameData> lastGames = new ArrayList<>();

    public ChessClient(int port){
        facade = new ServerFacade(port);
    }

    //takes one line of input and returns the text to show
    public String eval(String input) {
        //parse
        //if logged out options are help, quit, login, register
        //if logged in options are help, logout, create, list, play, observe
        String[] tokens = input.trim().split("\\s+");
        //first word is command
        String command = tokens[0].toLowerCase();
        //everything after is arguments
        String[] params = Arrays.copyOfRange(tokens, 1, tokens.length);

        //What commands there are is based on the current state
        try {
            if(!isLoggedIn()){
                return switch(command){
                    case "register" -> register(params);
                    case "login" -> login(params);
                    case "quit" -> "quit";
                    default -> help();
                };
            }
            return switch (command) {
                case "logout" -> logout();
                case "create" -> createGame(params);
                case "list" -> listGames();
                case "play" -> playGame(params);
                case "observe" -> observeGame(params);
                default -> help();
            };
        } catch (ResponseException exception){
            //get facade message
            return exception.getMessage();
        }
    }

    //command methods

    private String help() {
        if(!isLoggedIn()){
            return """
                    register <USERNAME> <PASSWORD> <EMAIL> - create and account
                    login <USERNAME> <PASSWORD> - sign in
                    quit - exit
                    help - show list
                    """;
        }
        //when logged in
        return """
                create <NAME> - create a new game
                list - show all games
                play <NUMBER> <WHITE|BLACK> - join a game as picked color
                observe <NUMBER> - watch a game
                logout - sign out
                help - show list
                """;
    }

    private String register(String[] params) throws ResponseException{
        //check params lenght
    }

    private String login(String[] params) throws ResponseException{
        if (params.length != 2){
            return "Usage: login <USERNAME> <PASSWORD>";
        }
        AuthData auth = facade.login(params[0], params[1]);
        authToken = auth.authToken();
        return "Logged in as " + auth.username();
    }
    private String logout(String[] params) throws ResponseException{
        if (params.length != 0){
            return "Usage: logout";
        }
        facade.logout(authToken);
        authToken = null;
        return "Logged out";
    }
    private String createGame(String[] params) throws ResponseException{}
    private String listGames() throws ResponseException{}
    private String playGame(String[] params) throws ResponseException{}
    private String observeGame(String[] params) throws ResponseException{}

    //Repl builds prompt
    public boolean isLoggedIn(){
        return authToken != null;
    }

}
