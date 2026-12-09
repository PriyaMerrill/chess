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

        System.out.println("Welcome to Chess! Enter help to start.");
        System.out.println(client.eval("help"));
        Scanner scanner = new Scanner(System.in);
        String result = "";

        while(!result.equals("quit")){
            printPrompt();
            if (!scanner.hasNextLine()){
                break;
            }
            String line = scanner.nextLine();
            //give line to the client and get back text to print
            try{
                result = client.eval(line);
                System.out.println(result);
            } catch (Exception exception){
                System.out.println("Something went wrong. Type help.");
            }
        }
        System.out.println("Goodbye!");
    }
    //show current user state
    private void printPrompt(){
        String state = client.isLoggedIn() ? "[LOGGED_IN]" : "[LOGGED_OUT]";
        System.out.print("\n" + state + " >>> ");
    }
}