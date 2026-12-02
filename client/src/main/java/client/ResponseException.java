package client;

//exception I have been place holding in ServerFacade
//thrown by ServerFacade whenever a request fails
//this is just for a human readable error message for when something goes wrong

public class ResponseException extends Exception{
    public ResponseException(String message){
        super(message);
    }
}
