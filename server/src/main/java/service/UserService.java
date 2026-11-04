package service;

import dataaccess.*;
import model.AuthData;
import model.UserData;
import java.util.UUID;

//never store real password store hash
import org.mindrot.jbcrypt.BCrypt;

public class UserService {
    private final UserDAO userDAO;
    private final AuthDAO authDAO;

    public UserService(UserDAO userDAO, AuthDAO authDAO){
        this.userDAO = userDAO;
        this.authDAO = authDAO;
    }

    public AuthData register(UserData user) throws BadRequestException, AlreadyTakenException, DataAccessException{
        //first validate the input
        if (user.username() == null || user.password() == null || user.email() == null) {
            throw new BadRequestException("Error: bad request");
        }

        //second see if the name is free to use
        if (userDAO.getUser(user.username()) != null){
            throw new AlreadyTakenException("Error: already taken");
        }

        //third hash the password so its safe in storage
        String hash = BCrypt.hashpw(user.password(), BCrypt.gensalt());
        userDAO.createUser(new UserData(user.username(), hash, user.email()));

        //fourth make a new random token for this session
        String token = UUID.randomUUID().toString();

        //fifth track the session and share it back
        AuthData auth = new AuthData(token, user.username());
        authDAO.createAuth(auth);
        return auth;
    }

    public AuthData login(UserData user) throws UnauthorizedActionException, DataAccessException, BadRequestException{
        //get the account name
        UserData dataStored = userDAO.getUser(user.username());
        //check if null and make sure password and user are right
        if (user.username() == null || user.password() == null){
            throw new BadRequestException("Error: bad request");
        }

        if (dataStored == null || !BCrypt.checkpw(user.password(), dataStored.password())) {
            throw new UnauthorizedActionException("Error: unauthorized");
        }
        //new session for the user
        String token = UUID.randomUUID().toString();
        AuthData auth = new AuthData(token, user.username());
        authDAO.createAuth(auth);
        return auth;
    }

    public void logout(String authToken) throws UnauthorizedActionException, DataAccessException{
        //cant logout if not logged in
        if (authDAO.getAuth(authToken) == null){
            throw new UnauthorizedActionException("Error: unauthorized");
        }
        //get rid of the session and token
        authDAO.deleteAuth(authToken);
    }
}
