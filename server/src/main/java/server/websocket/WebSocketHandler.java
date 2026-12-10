package server.websocket;

import com.google.gson.Gson;
import org.eclipse.jetty.websocket.api.Session;
import dataaccess.AuthDAO;
import dataaccess.DataAccessException;
import dataaccess.GameDAO;
import io.javalin.websocket.WsMessageContext;
import websocket.commands.UserGameCommand;
import websocket.messages.ErrorMessage;

import java.io.IOException;

//receives every websocket message and decides what to do with it
public class WebSocketHandler {
    private final AuthDAO authDAO;
    private final GameDAO gameDAO;
    private final ConnectionManager connections = new ConnectionManager();
    private final Gson gson = new Gson();

    public WebSocketHandler(AuthDAO authDAO, GameDAO gameDAO){
        this.authDAO = authDAO;
        this.gameDAO = gameDAO;
    }

    //Javalin calls this each time any client sends stuff over the websocket
    public void onMessage(WsMessageContext context) throws IOException{
        //the connection from the root client
        Session session = context.session;
        try {
            //turn json text back to object
            UserGameCommand command = gson.fromJson(context.message(), UserGameCommand.class);
            switch (command.getCommandType()){
                default -> sendError(session, "Error: command not supported yet");
            }
        } catch (DataAccessException exception) {
            sendError(session, "Error: " + exception.getMessage());
        }
    }

    //sends an error message to one client only
    private void sendError(Session session, String text) throws IOException{
        session.getRemote().sendString(gson.toJson(new ErrorMessage(text)));
    }
}
