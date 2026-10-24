package dataaccess;

import model.AuthData;

//info for auth token storage
//one authdata per session being logged in
//client send token string every request
public interface AuthDAO {
    //look up session for this token
    AuthData getAuth(String authToken) throws DataAccessException;

    //saves a new session and is called after new token is made
    void createAuth(AuthData auth) throws DataAccessException;

    //remove the session for this token when logging out
    void deleteAuth(String authToken) throws DataAccessException;

    //clears all sessions
    void clear() throws DataAccessException;

}
