- package line must match folder path under a source root
- 3 kinds of roots: java, test, resources

model records:
- plain data holders
- things the DAOs will store
- server stores 3 things: UserData, AuthData, GameData
- UserData: username, password, email
- AuthData: authToken, UUID.randomUUID().toString(), username
- GameData: gameID, whiteUsername, blackUsername, gameName, game

- a record is an immutable data holder
- lists the fields in the header
- gives the constructor and accessors

DAOs:
- DAO interfaces and memory implementations go hand in hand
- Data Access Object
- dumb storage
- saves but doesnt care how its stored
- store in Java Collections in memory