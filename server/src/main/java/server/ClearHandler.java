package server;

import com.google.gson.Gson;
import dataaccess.DataAccessException;
import service.ClearService;
import io.javalin.http.Context;

import java.util.Map;

public class ClearHandler {
    private final ClearService service;
    private final Gson gson = new Gson();

    public ClearHandler(ClearService service){
        this.service = service;
    }

    public void clear(Context context) throws DataAccessException{
        service.clear();
        context.contentType("application/json");
        context.result(gson.toJson(Map.of()));
    }
}
