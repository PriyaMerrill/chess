package server.websocket;

import com.google.gson.Gson;
import model.AuthData;
import model.GameData;
import org.eclipse.jetty.websocket.api.Session;
import dataaccess.AuthDAO;
import dataaccess.DataAccessException;
import dataaccess.GameDAO;
import io.javalin.websocket.WsMessageContext;
import service.BadRequestException;
import service.UnauthorizedActionException;
import websocket.commands.UserGameCommand;
import websocket.messages.ErrorMessage;
import websocket.messages.LoadGameMessage;
import websocket.messages.NotificationMessage;

import java.io.IOException;

import chess.ChessGame;
import chess.ChessMove;
import chess.ChessPosition;
import chess.InvalidMoveException;
import websocket.commands.MakeMoveCommand;


//receives every websocket message and decides what to do with it
public class WebSocketHandler {
    private final AuthDAO authDAO;
    private final GameDAO gameDAO;
    private final ConnectionManager connections = new ConnectionManager();
    private final Gson gson = new Gson();

    public WebSocketHandler(AuthDAO authDAO, GameDAO gameDAO){
        this.authDAO = authDAO;
        this.gameDAO = gameDAO;
    }

    //Javalin calls this each time any client sends stuff over the websocket
    public void onMessage(WsMessageContext context) throws IOException{
        //the connection from the root client
        Session session = context.session;
        try {
            //turn json text back to object
            UserGameCommand command = gson.fromJson(context.message(), UserGameCommand.class);
            switch (command.getCommandType()){
                case CONNECT -> connect(session, command);
                case MAKE_MOVE -> makeMove(session,
                        gson.fromJson(context.message(), MakeMoveCommand.class));
                case RESIGN -> resign(session, command);
                case LEAVE -> leave(session, command);
                default -> sendError(session, "Error: command not supported yet");
            }
        } catch (DataAccessException | UnauthorizedActionException | BadRequestException exception) {
            sendError(session, "Error: " + exception.getMessage());
        }
    }

    //sends an error message to one client only
    private void sendError(Session session, String text) throws IOException{
        session.getRemote().sendString(gson.toJson(new ErrorMessage(text)));
    }

    //looks up who sent the command
    private AuthData findAuth(String authToken) throws DataAccessException, UnauthorizedActionException{
        AuthData auth = authDAO.getAuth(authToken);
        if (auth == null){
            //sends error to root client
            throw new UnauthorizedActionException("unauthorized");
        }
        return auth;
    }
    //looks up the game
    private GameData findGame(int gameID) throws DataAccessException, BadRequestException{
        GameData gameData = gameDAO.getGame(gameID);
        if (gameData == null){
            throw new BadRequestException("game doesn't exist");
        }
        return gameData;
    }

    //client wants to start watching or playing a game
    private void connect(Session session, UserGameCommand command) throws DataAccessException, IOException{
        //user has to be logged in
        AuthData auth = authDAO.getAuth(command.getAuthToken());
        if (auth == null) {
            sendError(session, "Error: unauthorized");
            return;
        }
        //game has to exist
        GameData game = gameDAO.getGame(command.getGameID());
        if (game == null) {
            sendError(session, "Error: game doesn't exist");
            return;
        }
        //remember this connection
        connections.add(game.gameID(), session);
        //root client gets board
        session.getRemote().sendString(gson.toJson(new LoadGameMessage(game.game())));

        //message about who just joined
        String text = auth.username() + " joined the game as " + gameRole(auth.username(), game);
        connections.broadcast(game.gameID(), session, gson.toJson(new NotificationMessage(text)));
    }

    //a player wants to move a piece
    private void makeMove(Session session, MakeMoveCommand command) throws DataAccessException, IOException{
        //has to be logged in
        AuthData auth = authDAO.getAuth(command.getAuthToken());
        if (auth == null) {
            sendError(session, "Error: unauthorized");
            return;
        }
        //game has to exist
        GameData gameData = gameDAO.getGame(command.getGameID());
        if(gameData == null){
            sendError(session, "Error: game doesn't exist");
            return;
        }
        ChessGame game = gameData.game();
        //observers watch but dont move
        ChessGame.TeamColor color = playerColor(auth.username(), gameData);
        if (color == null){
            sendError(session, "Error: observers can't make moves");
            return;
        }
        //no moves after checkmate, stalemate, resign
        if (game.isGameOver()){
            sendError(session, "Error: the game is over");
            return;
        }
        //players can only move when its their turn
        if (color != game.getTeamTurn()){
            sendError(session, "Error: not your turn");
            return;
        }
        //chess rules see if move is allowed
        ChessMove move = command.getMove();
        try{
            game.makeMove(move);
        } catch (InvalidMoveException exception){
            sendError(session, "Error: move is not legal");
            return;
        }
        //see if check or checkmate
        String status = statusText(game, gameData);
        //save the changed game to database
        gameDAO.updateGame(gameData);
        int gameID = gameData.gameID();
        //everyone gets new board
        connections.broadcast(gameID, null, gson.toJson(new LoadGameMessage(game)));
        //everyone except current player gets told what the move is
        String text = auth.username() + " moved " +
                positionText(move.getStartPosition())
                + " to " + positionText(move.getEndPosition());
        connections.broadcast(gameID, session,
                gson.toJson(new NotificationMessage(text)));
        if (status != null){
            connections.broadcast(gameID, null,
                    gson.toJson(new NotificationMessage(status)));
        }
    }

    //a player gives up and the game ends
    private void resign(Session session, UserGameCommand command) throws
            DataAccessException, UnauthorizedActionException, BadRequestException, IOException{
        //throw if token or game id is bad
        AuthData auth = findAuth(command.getAuthToken());
        GameData gameData = findGame(command.getGameID());

        if (playerColor(auth.username(), gameData) == null){
            sendError(session, "Error: observers can't resign");
            return;
        }
        //can't resign a game that already ended
        if (gameData.game().isGameOver()){
            sendError(session, "Error: the game is already over");
            return;
        }
        //mark the game finished
        gameData.game().setGameOver(true);
        gameDAO.updateGame(gameData);
        //everyone is told
        String text = auth.username() + " resigned. Game over.";
        connections.broadcast(gameData.gameID(), null,
                gson.toJson(new NotificationMessage(text)));
    }

    //client stops playing or watching
    private void leave(Session session, UserGameCommand command) throws
            DataAccessException, UnauthorizedActionException, BadRequestException, IOException {
        AuthData auth = findAuth(command.getAuthToken());
        GameData gameData = findGame(command.getGameID());
        //null is the observer
        ChessGame.TeamColor color = playerColor(auth.username(), gameData);
        //seat is up for grabs after a player leaves
        if (color == ChessGame.TeamColor.WHITE){
            gameDAO.updateGame(new GameData(gameData.gameID(),
                    null, gameData.blackUsername(),
                    gameData.gameName(), gameData.game()));
        }
        if (color == ChessGame.TeamColor.BLACK){
            gameDAO.updateGame(new GameData(gameData.gameID(),
                    gameData.whiteUsername(), null,
                    gameData.gameName(), gameData.game()));
        }
        //stop sending client messages when they leave
        connections.remove(gameData.gameID(), session);
        //everyone still in the game is told
        String text = auth.username() + " left the game";
        connections.broadcast(gameData.gameID(), session,
                gson.toJson(new NotificationMessage(text)));
    }


    //figures out what the player is joining for
    private String gameRole(String username, GameData game){
        if (username.equals(game.whiteUsername())){
            return "WHITE";
        }
        if (username.equals(game.blackUsername())){
            return "BLACK";
        }
        return "an observer";
    }

    //which color this user is playing
    private ChessGame.TeamColor playerColor(String username, GameData game){
        if(username.equals(game.whiteUsername())){
            return ChessGame.TeamColor.WHITE;
        }
        if (username.equals(game.blackUsername())){
            return ChessGame.TeamColor.BLACK;
        }
        return null;
    }

    //turns a chess position into text
    private String positionText(ChessPosition position){
        char column = (char)('a' + position.getColumn()-1);
        return "" + column + position.getRow();
    }

    //after a move say if the next player is in check, checkmate, stalemate
    private String statusText(ChessGame game, GameData gameData){
        //this is player who is up next
        ChessGame.TeamColor nextColor = game.getTeamTurn();
        String nextPlayer = gameData.blackUsername();
        if (nextColor == ChessGame.TeamColor.WHITE){
            nextPlayer = gameData.whiteUsername();
        }
        //checkmate is also check
        if (game.isInCheckmate(nextColor)) {
            game.setGameOver(true);
            return nextPlayer + " is in checkmate. Game over.";
        }
        if (game.isInStalemate(nextColor)){
            game.setGameOver(true);
            return "Stalemate. Game over.";
        }
        if (game.isInCheck(nextColor)){
            return nextPlayer + " is in check";
        }
        return null;
    }
}
