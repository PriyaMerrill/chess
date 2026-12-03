package ui;

import client.ChessClient;
import java.util.Scanner;

public class Repl {
    private final ChessClient client;

    public Repl(int port){
        client = new ChessClient(port);
    }

    public void run(){
        //print welcome line
        //make a scanner on system.in
        //loop until result is quit
            //print prompt
            //read line
            //evaluate line
            //print result
        //catch anything bad inside the loop
    }
}