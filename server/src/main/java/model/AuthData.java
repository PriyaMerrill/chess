package model;

//Will show who is logged in right now
//authToken is the random string the client sends back on requests
//username tells the server whose token it is
public record AuthData(String authToken, String username) {
}
