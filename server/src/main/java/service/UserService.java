package service;

import dataaccess.*;
import model.AuthData;
import model.UserData;
import java.util.UUID;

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

        //third save the account
        userDAO.createUser(user);

        //fourth make a new random token for this session
        String token = UUID.randomUUID().toString();

        //fifth track the session and share it back
        AuthData auth = new AuthData(token, user.username());
        authDAO.createAuth(auth);
        return auth;
    }
}
