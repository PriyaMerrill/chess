package client;

public class ChessClient {
    private final ServerFacade facade;

    //logged in or logged out and get info from the last list

    public ChessClient(int port){
        facade = new ServerFacade(port);
    }

    //takes one line of input and returns the text to show
    public String eval(String input) {
        //parse
        //if logged out options are help, quit, login, register
        //if logged in options are help, logout, create, list, play, observe

    }

    //command methods

    private String help() {}

    private String register(String[] params) throws ResponseException{
        //check params lenght
    }

    private String login(String[] params) throws ResponseException{}
    private String logout() throws ResponseException{}
    private String createGame(String[] params) throws ResponseException{}
    private String listGames() throws ResponseException{}
    private String playGame(String[] params) throws ResponseException{}
    private String observeGame(String[] params) throws ResponseException{}

    //Repl builds prompt
    public boolean isLoggedIn(){}

}
