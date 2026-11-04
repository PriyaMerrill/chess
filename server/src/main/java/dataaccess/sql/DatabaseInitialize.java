package dataaccess.sql;

public class DatabaseInitialize {
    //1 string per table
    private static final String[] CREATE_STATEMENTS = {
      //user
            """
        CREATE TABLE IF NOT EXISTS user (
            username VARCHAR(255) NOT NULL,
            password VARCHAR(255) NOT NULL,
            email VARCHAR(255) NOT NULL,
            PRIMARY KEY (username)
        )
        """,
        //auth
            """
        CREATE TABLE IF NOT EXISTS auth (
        authToken VARCHAR(255) NOT NULL,
        username VARCHAR(255) NOT NULL,
        PRIMARY KEY (authToken)
"""

    };
}
