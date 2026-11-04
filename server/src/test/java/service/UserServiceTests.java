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

        Assertions.assertEquals("priya", auth.username());
        Assertions.assertNotNull(auth.authToken());
    }

    @Test
    public void registerDuplicateFails() throws Exception {
        UserData user = new UserData("priya", "password", "priya@email.com");
        service.register(user);

        Assertions.assertThrows(AlreadyTakenException.class, ()-> service.register(user));
    }

    @Test
    public void registerMissingFieldFails(){
        UserData user = new UserData("priya", null, "priya@email.com");
        Assertions.assertThrows(BadRequestException.class, () -> service.register(user));
    }

    @Test
    public void loginWorks() throws Exception {
        UserData user = new UserData("priya", "password", "priya@email.com");
        service.register(user);

        AuthData auth = service.login(user);

        Assertions.assertEquals("priya", auth.username());
        Assertions.assertNotNull(auth.authToken());
    }

    @Test
    public void loginWrongPasswordFails() throws Exception {
        service.register(new UserData("priya", "password", "priya@email.com"));
        UserData wrong = new UserData("priya", "nope", null);

        Assertions.assertThrows(UnauthorizedActionException.class, () -> service.login(wrong));
    }

    @Test
    public void logoutWorks() throws Exception {
        AuthData auth = service.register(new UserData("priya", "password", "priya@email.com"));
        service.logout(auth.authToken());

        Assertions.assertThrows(UnauthorizedActionException.class, () -> service.logout(auth.authToken()));
    }

    @Test
    public void logoutBadTokenFails(){
        Assertions.assertThrows(UnauthorizedActionException.class, () -> service.logout("not a real token"));
    }

    @Test
    public void loginMissingFieldFails(){
        UserData user = new UserData("priya", null, null);
        Assertions.assertThrows(BadRequestException.class, () -> service.login(user));
    }
}
