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