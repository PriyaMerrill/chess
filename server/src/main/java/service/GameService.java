package service;

import chess.ChessGame;
import dataaccess.AuthDAO;
import dataaccess.DataAccessException;
import dataaccess.GameDAO;
import model.AuthData;
import model.GameData;

import java.util.Collection;

public class GameService {

    private final AuthDAO authDAO;
    private final GameDAO gameDAO;

    public GameService(AuthDAO authDAO, GameDAO gameDAO){
        this.authDAO = authDAO;
        this.gameDAO = gameDAO;
    }

    //get the session that goes with this token
    private AuthData authExists(String authToken) throws UnauthorizedActionException, DataAccessException{
        AuthData auth = authDAO.getAuth(authToken);
        if (auth == null){
            throw new UnauthorizedActionException("Error: unauthorized");
        }
        return auth;
    }

    public int createGame(String authToken, String gameName) throws UnauthorizedActionException, BadRequestException, DataAccessException{
        authExists(authToken);
        if (gameName == null){
            throw new BadRequestException("Error: bad request");
        }
        GameData game = new GameData(0, null, null, gameName, new ChessGame());
        return gameDAO.createGame(game);
    }

    public Collection<GameData> listGames(String authToken) throws UnauthorizedActionException, DataAccessException{
        authExists(authToken);
        return gameDAO.listGames();
    }

    public void joinGame(String authToken, String playerTeam, int gameID)
            throws UnauthorizedActionException,
            BadRequestException,
            AlreadyTakenException,
            DataAccessException{
        //first authData has to exist
        AuthData auth = authExists(authToken);
        //second get the game from a specific id
        GameData game = gameDAO.getGame(gameID);
        if(game == null){
            throw new BadRequestException("Error: bad request");
        }
        //third make sure the player is on a real team
        if (!"WHITE".equals(playerTeam) && !"BLACK".equals(playerTeam)) {
            throw new BadRequestException("Error: bad request");
        }
        //fourth make sure the chosen spot is empty and put this username is
        GameData update;
        if(playerTeam.equals("WHITE")){
            if(game.whiteUsername() != null){
                throw new AlreadyTakenException("Error: already taken");
            }
            update = new GameData(game.gameID(), auth.username(), game.blackUsername(), game.gameName(), game.game());
        } else {
            if (game.blackUsername() != null){
                throw new AlreadyTakenException("Error: already taken");
            }
            update = new GameData(game.gameID(), game.whiteUsername(), auth.username(), game.gameName(), game.game());
        }
        //fifth make the game info current
        gameDAO.updateGame(update);
    }
}
