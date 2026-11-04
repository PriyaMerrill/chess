package server;

import com.google.gson.Gson;
import dataaccess.DataAccessException;
import model.AuthData;
import model.UserData;
import service.AlreadyTakenException;
import service.BadRequestException;
import service.UnauthorizedActionException;
import service.UserService;
import io.javalin.http.Context;

import java.util.Map;

public class UserHandler {
    private final UserService service;
    private final Gson gson = new Gson();

    public UserHandler(UserService service){
        this.service = service;
    }

    public void register(Context context) throws BadRequestException, AlreadyTakenException, DataAccessException {
        //Gson reads JSON into UserData, there are JSON keys to base names off of
        UserData user = gson.fromJson(context.body(), UserData.class);
        AuthData auth = service.register(user);
        responseBody(context, auth);
    }

    public void login(Context context) throws UnauthorizedActionException, DataAccessException, BadRequestException{
        UserData user = gson.fromJson(context.body(), UserData.class);
        AuthData auth = service.login(user);
        responseBody(context, auth);
    }

    public void logout(Context context) throws UnauthorizedActionException, DataAccessException{
        String token = context.header("authorization");
        service.logout(token);
        responseBody(context, Map.of());
    }

    //turn the object into json response body
    private void responseBody(Context context, Object body){
        context.contentType("application/json");
        context.result(gson.toJson(body));
    }
}
