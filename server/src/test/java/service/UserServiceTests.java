package service;

import dataaccess.*;
import model.AuthData;
import model.UserData;
import org.junit.jupiter.api.*;

public class UserServiceTests {
    private UserService service;
    //Runs before every test method to empty everything out
    @BeforeEach
    public void setup(){
        service = new UserService(new MemoryUserDAO(), new MemoryAuthDAO());
    }

    @Test
    public void registerWorks() throws Exception{
        UserData user = new UserData("priya", "password", "priya@email.com");

        AuthData auth = service.register(user);
    }
}
