-right now client asks and server answers, http
-gameplay needs server to speak first
-white move has to change black screen without black screen asking
-Websocket is a connection that stays open so either end can send something whenever

- Client sends CONNECT, Server responds LOAD_GAME to you
- Client sends MAKE_MOVE, Server responds LOAD_GAME to everyone
- Client sends LEAVE, Server sends notification to everyone else
- Client sends RESIGN, Server sends notification to everyone
- Client sends anything invalid, Server sends ERROR to you

Implementation plan:
1. setup
2. message classes; MakeMove, LoadGame, Error, Notification
3. make a flag for game being over
4. server /ws endpoint handling CONNECT
5. MAKE_MOVE
6. RESIGN
7. LEAVE
8. Pass all tests
9. Client WebSocket connection
10. Gameplay commands (come back to this to know which ones for sure to do)
11. Play a full game with three client windows

UserGameCommand and ServerMessage already exist
-my classes just have to add one field
-subclasses that extend the big one

- A session is one open connection to one client
- to send something to a client, you send it through their session
- the server has to remember which sessions are in which game
- map: game ID to a set of sessions, ConnectionManager class
- the tests call the client who sent the command so the root client
- most rules are send this to the root and send that to everyone else

- records are immutable. to change one field create a new record, copying the other fields across
- leave empties the seat and the game continues so another user can join that color
- resign ends the game and the player keeps their seat
- if a client closes the terminal without sending LEAVE their session stays. broadcast already skips closed sessions so nothing breaks