- port 0 = OS assigns a free port
- dependency scope: test scope deps are invisible to the main code


Plan
- Move model records to shared
- Build ServerFacade one endpoint at a time
- positive and negative test for each endpoint
- build repl, prelogin commands then postlogin
- draw the board for both team perspectives
- test with all kinds of good and bad inputs

Facade does register:
1. Turn the Java data into JSON text for the request body. Same for login, except login does not include an email.
2. Send an HTTP POST request to the server with the JSON body. Different endpoint (/user for register, /session for login).
3. Receive the HTTP response and check the status code to determine whether the request succeeded. Same for login.
4. Deserialize the JSON response into an AuthData object. Same for login.
   Logout: 
   - Send a DELETE request to /session with no request body
   - Include the auth token in the Authorization header so the server knows which session to end
   - Check the response status, but there is no AuthData object to deserialize

key new ideas:
- <T> lets caller choose return type
- test shape is set up the situation, do the one thing being tested, check the result
- lambda can be used to delay a run and throw that goes to fast that assertThrows doesn't get the chance to catch it

code quality changes:
- guard clauses: if (not this case) {return;} replaces wrapping everything in an if
- parameterize the difference; left and right castling was same code just different numbers