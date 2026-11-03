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

HashMaps:
- A HashMap stores key to value pairs
- Lookup, insert, and remove by key
- find something with this ID
- put(key, value) inserts or replaces
- get(key) returns null when a key isnt there
- null can mean not found
- remove(key) deletes one entry, clear() empties the map
- values() hands back a Collection view of everything stored wwithout copying
- The key type is whatever things are being looked up by
- Pick the ky first, the map follows

Storage layer: 3 interfaces, 3 memory classes

The service layer: the brain
- clear and register
- service class has calls to the DAOs it needs
- one method per endpoint
- checks the rules, calls DAOs, returns a result
- never sees HTTP
- throws an exception that names the problem

Handlers and routes:
- handler is the glue between HTTP and services
- handler reads request, calls a service method, write the response
- no rules of its own
- error handling lives in one place
- Javalin allows registering a handler per exception type
- there's an API to match
Steps
- wire Server.java
- ClearHandler
