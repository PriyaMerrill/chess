package service;

public class UnauthorizedActionException extends Exception{
    public UnauthorizedActionException(String errorMessage){
        super(errorMessage);
    }
}
