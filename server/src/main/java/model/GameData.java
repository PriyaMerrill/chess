package model;

import chess.ChessGame;

//one chess game
//has a gameID from the server when the new game starts
//has both teams usernames
//names the game
//has the actual game
public record GameData(int gameID, String whiteName, String blackName, String gameName, ChessGame game) {

}
