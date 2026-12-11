package client;

import chess.ChessGame;
import chess.ChessMove;
import chess.ChessPiece;
import chess.ChessPosition;

import model.AuthData;
import model.GameData;
import ui.DrawBoard;

import java.util.*;

import websocket.messages.ErrorMessage;
import websocket.messages.LoadGameMessage;
import websocket.messages.NotificationMessage;
import websocket.messages.ServerMessage;

public class ChessClient implements ServerMessageObserver{
    private final ServerFacade facade;

    private final int port;
    private WebSocketFacade webSocket = null;
    private Integer gameID = null;
    private ChessGame game = null;
    private ChessGame.TeamColor direction = ChessGame.TeamColor.WHITE;
    private boolean confirmingResign = false;

    //logged in or logged out and get info from the last list

    private String authToken = null;
    private List<GameData> lastGames = new ArrayList<>();

    public ChessClient(int port){
        facade = new ServerFacade(port);
        this.port = port;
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
            if (confirmingResign){
                return answerResign(command);
            }
            if (inGame()){
                return switch (command){
                    case "redraw" -> redraw();
                    case "leave" -> leave();
                    case "move" -> move(params);
                    case "resign" -> resign();
                    case "highlight" -> highlight(params);
                    default -> help();
                };
            }
            if(!isLoggedIn()){
                return switch(command){
                    case "register" -> register(params);
                    case "login" -> login(params);
                    case "quit" -> "quit";
                    default -> help();
                };
            }
            return switch (command) {
                case "logout" -> logout(params);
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
                    register <USERNAME> <PASSWORD> <EMAIL> - create an account
                    login <USERNAME> <PASSWORD> - sign in
                    quit - exit
                    help - show list
                    """;
        }
        if(inGame()){
            return """
                    redraw - show the board again
                    move <FROM> <TO> [PIECE] - move a piece, like:
                        move e2 e4 (PIECE is only for pawn promotion)
                    highlight <SQUARE> - show where the piece on that square can move
                    resign - give up the game
                    leave - go back to the game list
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
        if(params.length != 3){
            return "Usage: register <USERNAME> <PASSWORD> <EMAIL>";
        }
        AuthData auth = facade.register(params[0], params[1], params[2]);
        authToken = auth.authToken();
        return "Registered and logged in as " + auth.username();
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
        lastGames = new ArrayList<>();
        return "Logged out";
    }

    private String createGame(String[] params) throws ResponseException{
        //needs the game name only
        if (params.length != 1){
            return "Usage: create <NAME>";
        }
        //server creates game and facade returns new game's id
        facade.createGame(authToken, params[0]);
        return "New game " + params[0];
    }

    private String listGames() throws ResponseException{
        //get all games from server and store them
        //make sure each game gets a fixed position that can be looked up later
        lastGames= new ArrayList<>(facade.listGames(authToken));
        if (lastGames.isEmpty()){
            return "No games yet. Use create <NAME> to make one.";
        }
        StringBuilder output = new StringBuilder();
        //build string piece by piece in a loop
        for (int i=0; i< lastGames.size(); i++){
            GameData game = lastGames.get(i);
            int number = i+1;
            //game shows number, name, and who has each color
            output.append(number).append(". ")
                    .append(game.gameName())
                    .append(" - White:")
                    .append(playerName(game.whiteUsername()))
                    .append(", Black:").append(playerName(game.blackUsername()))
                    .append("\n");
        }
        return output.toString();
    }
    //empty seat from server is null
    private String playerName(String username){
        if (username == null){
            return "open";
        }
        return username;
    }

    private String playGame(String[] params) throws ResponseException{
        //join a game from the last list and makes the board
        if(params.length != 2){
            return "Usage: play <NUMBER> <WHITE|BLACK>";
        }
        //make the real game
        GameData game = realGameNumber(params[0]);
        if(game == null){
            return "That's not a game number from the list. Check the list to see the games.";
        }
        //Accept all ways of whute and black
        String color = params[1].toUpperCase();
        if (!color.equals("WHITE") &&!color.equals("BLACK")){
            return "Color must be WHITE or BLACK.";
        }
        //talk to the server with the game id and draw up the game
        facade.joinGame(authToken, color, game.gameID());
        enterGame(game.gameID(), ChessGame.TeamColor.valueOf(color));
        return "Joined " + game.gameName() + " as " + color;
    }

    private String observeGame(String[] params) throws ResponseException{
        //just shows a game's board
        if (params.length != 1){
            return "Usage: observe <NUMBER>";
        }
        GameData game = realGameNumber(params[0]);
        if (game == null){
            return "That's not a game number from the list. Check the list to see the games.";
        }
        enterGame(game.gameID(), ChessGame.TeamColor.WHITE);
        return "Observing " + game.gameName();
    }

    //convert what they user entered into that game from the last list
    private GameData realGameNumber(String text){
        int number;
        try {
            number = Integer.parseInt(text);
        } catch (NumberFormatException exception){
            return null;
        }

        if(number < 1 || number > lastGames.size()){
            return null;
        }
        return lastGames.get(number - 1);
    }

    //opens websocket and tells server which game we're in
    private void enterGame(int joinedGameID, ChessGame.TeamColor side) throws ResponseException{
        webSocket = new WebSocketFacade(port, this);
        gameID = joinedGameID;
        direction = side;
        webSocket.connect(authToken, gameID);
    }

    //draws newest board from server
    private String redraw(){
        if (game == null){
            return ("The board is not here yet.");
        }
        return DrawBoard.draw(game.getBoard(), direction);
    }

    //tell server then forget the game
    private String leave() throws ResponseException{
        webSocket.leave(authToken, gameID);
        webSocket = null;
        gameID = null;
        game = null;
        return "You left the game";
    }

    //turns text into a position
    private ChessPosition parsePosition(String text){
        if (text.length() != 2){
            return null;
        }
        int col = Character.toLowerCase(text.charAt(0)) - 'a' + 1;
        int row = text.charAt(1) - '0';
        if (col<1 || col>8 || row<1 || row>8){
            return null;
        }
        return new ChessPosition(row, col);
    }

    //turns a word into a promo piece
    private ChessPiece.PieceType parsePromo(String text){
        return switch (text.toLowerCase()){
            case "queen" -> ChessPiece.PieceType.QUEEN;
            case "rook" -> ChessPiece.PieceType.ROOK;
            case "bishop" -> ChessPiece.PieceType.BISHOP;
            case "knight" -> ChessPiece.PieceType.KNIGHT;
            default -> null;
        };
    }

    //checks the typing then sends the move and server decides it move is good
    private String move(String[] params) throws ResponseException{
        if (params.length != 2 && params.length != 3){
            return "Usage: move <FROM> <TO> [PIECE]   like: move e2 e4";
        }
        ChessPosition start = parsePosition(params[0]);
        ChessPosition end = parsePosition(params[1]);
        if (start == null || end == null){
            return "Squares are a letter a-h then a number 1-8, like e2.";
        }
        ChessPiece.PieceType promotion = null;
        if (params.length == 3){
            promotion = parsePromo(params[2]);
            if (promotion == null){
                return "Promotion piece must be queen, rook, bishop or knight.";
            }
        }
        webSocket.makeMove(authToken, gameID, new ChessMove(start, end, promotion));
        return "";
    }

    //asks if player is resigning
    private String resign(){
        confirmingResign = true;
        return "Are you sure you want to resign? Type yes to resign, anything else to keep playing.";
    }

    //answers question about resigning
    private String answerResign(String answer) throws ResponseException{
        confirmingResign = false;
        if(!answer.equals("yes")){
            return "Resign cancelled";
        }
        webSocket.resign(authToken, gameID);
        return "";
    }


    private String highlight(String [] params) {
        if (params.length != 1) {
            return "Usage: highlight <SQUARE>   like: highlight e2";
        }
        ChessPosition start = parsePosition(params[0]);
        if (start == null) {
            return "Squares are a letter a-h then a number 1-8.";
        }
        if (game == null || game.getBoard().getPiece(start) == null) {
            return "There is no piece on that square.";
        }
        //collect squares that piece can end on
        Set<ChessPosition> targets = new HashSet<>();
        for (ChessMove legalMove : game.validMoves(start)) {
            targets.add(legalMove.getEndPosition());
        }
        return DrawBoard.draw(game.getBoard(), direction, start, targets);
    }

    //for WebSocketFacade whenever the server sends something
    @Override
    public void notify(ServerMessage message){
        String text = switch (message.getServerMessageType()){
            case LOAD_GAME -> loadGame((LoadGameMessage) message);
            case ERROR -> ((ErrorMessage) message).getErrorMessage();
            case NOTIFICATION -> ((NotificationMessage) message).getMessage();
        };
        System.out.print("\n" + text + "\n" + promptText());
    }

    //remember newest game and build board for user
    private String loadGame(LoadGameMessage message){
        game = message.getGame();
        return DrawBoard.draw(game.getBoard(), direction);
    }
    public boolean inGame(){
        return gameID != null;
    }

    //show what commands can be used
    public String promptText(){
        if(inGame()){
            return "\n[IN_GAME] >>> ";
        }
        if(isLoggedIn()){
            return "\n[LOGGED_IN] >>> ";
        }
        return "\n[LOGGED_OUT] >>> ";
    }

    //Repl builds prompt
    public boolean isLoggedIn(){
        return authToken != null;
    }

}
