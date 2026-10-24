package dataaccess;

import model.UserData;

//info for user storage

public interface UserDAO {
    //get the user with this name
    //if there isnt one then the name is free
    UserData getUser(String username) throws DataAccessException;

    //saves a new user that doesnt exist yet
    void createUser(UserData user) throws DataAccessException;

    //clears all users
    void clear() throws DataAccessException;
}
