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
}
