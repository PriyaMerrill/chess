Databases

- a table is a record with a few decisions
- which column identifies a row: the primary key
- which columns can be empty: NULL
- what type each is
- the 3 records map to 3 tables
- primary key is never NULL

In Action
User
- user has no empty columns
- username is the key
- the database will refuse a second row with the same username
- password column will have BCrypt hash

Auth
- auth table doesnt have a password
- primary key is the authToken

Game
- gameID is the primary key
- whiteUsername and blackUsername can be NULL
- a game starts with no players
- gameName and game are always there no NULL
- TEXT for the game cause the json string can get long
- right now createGame picks the ID from a counter and then inserts
- now will use AUTO_INCREMENT
- with this insert without an ID then mysql picks one and code asks for it


this phase
- i want to use one class to make all 3 sql dao at start
- keeps the sql together and runs once