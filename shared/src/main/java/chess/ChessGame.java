package chess;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Objects;

/**
 * A class that can manage a chess game, making moves on a board
 * <p>
 * Note: You can add to this class, but you may not alter
 * signature of the existing methods.
 */
public class ChessGame {
    //this is what the game remembers
    private ChessBoard board;
    private ChessGame.TeamColor team;
    private ChessMove lastMove = null;

    //castling variables
    private boolean whiteKingMove = false;
    private boolean blackKingMove = false;
    private boolean whiteLeftRookMove =false;
    private boolean blackLeftRookMove =false;
    private boolean whiteRightRookMove =false;
    private boolean blackRightRookMove =false;

    private boolean gameOver = false;

    public ChessGame() {
        this.board = new ChessBoard();
        this.board.resetBoard();
        this.team = TeamColor.WHITE;
    }

    /**
     * @return Which team's turn it is
     */
    public TeamColor getTeamTurn() {
        return team;
    }

    /**
     * Sets which teams turn it is
     *
     * @param team the team whose turn it is
     */
    public void setTeamTurn(TeamColor team) {
        this.team = team;
    }

    /**
     * Enum identifying the 2 possible teams in a chess game
     */
    public enum TeamColor {
        WHITE,
        BLACK
    }

    /**
     * Gets all valid moves for a piece at the given location
     *
     * @param startPosition the piece to get valid moves for
     * @return Set of valid moves for requested piece, or null if no piece at
     * startPosition
     */
    public Collection<ChessMove> validMoves(ChessPosition startPosition) {
        //no piece on this square is nothing to move
        ChessPiece piece = board.getPiece(startPosition);
        if (piece == null){
            return null;
        }
        //first every move the piece could make
        Collection<ChessMove> potentialMoves = new ArrayList<>(piece.pieceMoves(board, startPosition));
        //special moves
        addEnPassantMove(piece, startPosition, potentialMoves);
        addCastlingMoves(piece, startPosition, potentialMoves);
        //keep moves that dont leave king in check
        Collection<ChessMove> validMoves = new ArrayList<>();
        for(ChessMove move : potentialMoves){
            //test out the move on a board copy
            ChessBoard boardCopy = board.copyOfBoard();
            actuallyMove(boardCopy, move);
            if(!isInCheck(piece.getTeamColor(), boardCopy)) {
                validMoves.add(move);
            }
        }
        return validMoves;
    }

    //adds en passant capture to the list when pawn is allowed to do it
    private void addEnPassantMove(ChessPiece piece, ChessPosition startPosition, Collection<ChessMove> moves){
        //only pawns can do this
        if (piece.getPieceType() != ChessPiece.PieceType.PAWN || lastMove == null){
            return;
        }
        ChessPosition lastStart = lastMove.getStartPosition();
        ChessPosition lastEnd = lastMove.getEndPosition();
        ChessPiece lastPiece = board.getPiece(lastEnd);

        //last move has to be the other team's pawn that jumped two rows and ended right next to this one
        boolean enemyPawnNextdoor = lastPiece != null
                && lastPiece.getPieceType() == ChessPiece.PieceType.PAWN
                && lastPiece.getTeamColor() != piece.getTeamColor()
                && lastStart.getColumn() == lastEnd.getColumn()
                && Math.abs(lastStart.getRow() - lastEnd.getRow()) == 2
                && lastEnd.getRow() == startPosition.getRow()
                && Math.abs(lastEnd.getColumn() - startPosition.getColumn()) == 1;
        if (!enemyPawnNextdoor) {
            return;
        }
        //white pawns move up the board and black pawns go down
        int direction = piece.getTeamColor() == TeamColor.WHITE ? 1 : -1;
        //pawn lands on skipped square
        ChessPosition enPassant = new ChessPosition(startPosition.getRow() + direction, lastEnd.getColumn());
        if (board.getPiece(enPassant) == null){
            moves.add(new ChessMove(startPosition, enPassant, null));
        }
    }

    //adds castling moves to the list when this king is allowed to do it
    private void addCastlingMoves(ChessPiece piece, ChessPosition startPosition, Collection<ChessMove> moves){
        if (piece.getPieceType() != ChessPiece.PieceType.KING){
            return;
        }
        boolean isWhite = piece.getTeamColor() == TeamColor.WHITE;
        int row = isWhite ? 1 : 8;
        boolean kingMoved = isWhite ? whiteKingMove : blackKingMove;
        boolean leftRookMoved = isWhite ? whiteLeftRookMove : blackLeftRookMove;
        boolean rightRookMoved = isWhite ? whiteRightRookMove : blackRightRookMove;

        //king has to be in starting spot and not be in check
        boolean kingCanCastle = !kingMoved
                && startPosition.getRow() == row
                && startPosition.getColumn() == 5
                && !isInCheck(piece.getTeamColor());
        if (!kingCanCastle) {
            return;
        }
        //left side
        if(!leftRookMoved) {
            addCastle(piece, startPosition, moves, 1, new int[]{2,3,4},4,3);
        }
        //right side
        if (!rightRookMoved) {
            addCastle(piece, startPosition, moves, 8, new int[]{6,7},6,7);
        }
    }

    //checks one side of the board and adds the castle as possible move if it can
    private void addCastle(ChessPiece king, ChessPosition kingPos, Collection<ChessMove> moves,
                           int rookCol, int[] emptyCols, int passCol, int endCol){
        //rook has to be in rookCol
        //emptyCol has to have no pieces
        //passCol is what the king moves over
        //endCol is where the king ends up
        int row = kingPos.getRow();
        //rook has to have not moved
        ChessPiece rook = board.getPiece(new ChessPosition(row, rookCol));
        if (rook == null
                || rook.getPieceType() != ChessPiece.PieceType.ROOK
                || rook.getTeamColor() != king.getTeamColor()) {
            return;
        }

        //every spot between king and rook has to be empty
        for (int col : emptyCols){
            if (board.getPiece(new ChessPosition(row, col)) != null){
                return;
            }
        }

        //king can't move across a square where it would be in check, test on copy
        ChessBoard boardCopy = board.copyOfBoard();
        actuallyMove(boardCopy, new ChessMove(kingPos, new ChessPosition(row, passCol), null));
        if (!isInCheck(king.getTeamColor(), boardCopy)){
            moves.add(new ChessMove(kingPos, new ChessPosition(row, endCol), null));
        }
    }

    /**
     * Makes a move in the chess game
     *
     * @param move chess move to perform
     * @throws InvalidMoveException if move is invalid
     */
    public void makeMove(ChessMove move) throws InvalidMoveException {
        //get the piece at the move start spot
        //if there is no piece there throw exception
        //if the piece doesn't belong to the team whose turn it is throw exception
        //get all valid moves for the piece
        //if the move is a promotion create promoted piece and put it at the end spot
        //if it isnt put the original piece at the end spot
        //switch team turns

        //no moves if game is ended
        if (gameOver){
            throw new InvalidMoveException();
        }

        ChessPiece piece = board.getPiece(move.getStartPosition());
        if (piece == null || piece.getTeamColor() != team) {
            throw new InvalidMoveException();
        }
        Collection<ChessMove> moves = validMoves(move.getStartPosition());

        if (moves == null || !moves.contains(move)){
            throw new InvalidMoveException();
        }

        if(piece.getPieceType() == ChessPiece.PieceType.KING){
            if (piece.getTeamColor() == TeamColor.WHITE){
                whiteKingMove = true;
            } else {
                blackKingMove = true;
            }
        }

        if (piece.getPieceType() == ChessPiece.PieceType.ROOK) {
            int startRow = move.getStartPosition().getRow();
            int startCol = move.getStartPosition().getColumn();

            if (piece.getTeamColor() == TeamColor.WHITE && startRow == 1) {
                if (startCol == 1) {
                    whiteLeftRookMove = true;
                } else if (startCol == 8) {
                    whiteRightRookMove = true;
                }
            } else if (piece.getTeamColor() == TeamColor.BLACK && startRow == 8) {
                if (startCol == 1) {
                    blackLeftRookMove = true;
                } else if (startCol == 8) {
                    blackRightRookMove = true;
                }
            }
        }

        actuallyMove(board, move);

        if(team == TeamColor.WHITE){
            team = TeamColor.BLACK;
        } else {
            team = TeamColor.WHITE;
        }
        lastMove = move;
    }

    /**
     * Determines if the given team is in check
     *
     * @param teamColor which team to check for check
     * @return True if the specified team is in check
     */

    //still have a public version for other things to use
    public boolean isInCheck (TeamColor teamColor){
        return isInCheck(teamColor, board);
    }

    //change to private and also take a board so it checks the copy board and not the real one
    private boolean isInCheck(TeamColor teamColor, ChessBoard checkBoard) {
        //has to be a king on the board
        ChessPosition kingPos = findKing(teamColor, checkBoard);
        if (kingPos == null){
            return false;
        }
        //look at every square for a piece that can take the king
        for(int row = 1; row <= 8; row++){
            for (int col = 1; col<=8; col++){
                ChessPosition pos = new ChessPosition(row, col);
                ChessPiece pieceThere = checkBoard.getPiece(pos);
                boolean isOtherTeam = pieceThere != null && pieceThere.getTeamColor() != teamColor;
                if (isOtherTeam && canMoveThere(checkBoard, pos, kingPos)){
                    return true;
                }
            }
        }
        return false;
    }

    //true when the piece in their og spot has a move that ends on a target spot
    private boolean canMoveThere(ChessBoard checkBoard, ChessPosition fromSpot, ChessPosition goal){
        ChessPiece attackPiece = checkBoard.getPiece(fromSpot);
        for (ChessMove move : attackPiece.pieceMoves(checkBoard, fromSpot)){
            if (move.getEndPosition().equals(goal)){
                return true;
            }
        }
        return false;
    }

    /**
     * Determines if the given team is in checkmate
     *
     * @param teamColor which team to check for checkmate
     * @return True if the specified team is in checkmate
     */
    public boolean isInCheckmate(TeamColor teamColor) {
        //king cant get out of being attacked
        return isInCheck(teamColor) && !hasAnyValidMove(teamColor);
    }

    /**
     * Determines if the given team is in stalemate, which here is defined as having
     * no valid moves while not in check.
     *
     * @param teamColor which team to check for stalemate
     * @return True if the specified team is in stalemate, otherwise false
     */
    public boolean isInStalemate(TeamColor teamColor) {
        //king is safe but the team has no valid moves
        return !isInCheck(teamColor) && !hasAnyValidMove(teamColor);
    }

    //true when any piece on the team has at least one move they can make
    private boolean hasAnyValidMove(TeamColor teamColor){
        for (int row = 1; row <= 8; row++){
            for (int col = 1; col <= 8; col++){
                ChessPosition pos = new ChessPosition(row, col);
                ChessPiece piece = board.getPiece(pos);
                boolean isMyPiece = piece != null && piece.getTeamColor() == teamColor;
                if (isMyPiece && !validMoves(pos).isEmpty()){
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Sets this game's chessboard to a given board
     *
     * @param board the new board to use
     */
    public void setBoard(ChessBoard board) {
        this.board = board;
        lastMove = null;
        gameOver = false;

        whiteKingMove = false;
        blackKingMove = false;

        whiteLeftRookMove = false;
        whiteRightRookMove = false;

        blackLeftRookMove = false;
        blackRightRookMove = false;
    }

    /**
     * Gets the current chessboard
     *
     * @return the chessboard
     */
    public ChessBoard getBoard() {
        return board;
    }

    private ChessPosition findKing(ChessGame.TeamColor teamColor, ChessBoard checkBoard){
        //finds the square this team's king is standing on
        for(int row=1; row<=8; row++){
            for(int col=1; col<=8; col++){
                ChessPosition position = new ChessPosition(row, col);
                ChessPiece pieceThere = checkBoard.getPiece(position);

                if(pieceThere != null && pieceThere.getPieceType() == ChessPiece.PieceType.KING && pieceThere.getTeamColor() == teamColor){
                    return position;
                }
            }
        }

        //no king was found
        return null;
    }

    //applies a move to a board so the same logic is reused
    //gets the piece, makes it start position clear, moves it to end position
    //deals with promotion by making the promoted piece
    private void actuallyMove(ChessBoard mainBoard, ChessMove move){
        ChessPiece piece = mainBoard.getPiece(move.getStartPosition());
        ChessPiece endPiece = mainBoard.getPiece(move.getEndPosition());
        //if pawn moves diagonal to empty spot remove pawn for en passant
        if (piece.getPieceType() == ChessPiece.PieceType.PAWN
                && move.getStartPosition().getColumn() != move.getEndPosition().getColumn()
                && endPiece == null) {

            ChessPosition capturePawn = new ChessPosition(
                    move.getStartPosition().getRow(),
                    move.getEndPosition().getColumn()
            );

            mainBoard.addPiece(capturePawn, null);
        }
        //if king moves two columns it is castling so move the rook too
        if (piece.getPieceType() == ChessPiece.PieceType.KING
                && Math.abs(move.getStartPosition().getColumn()
                - move.getEndPosition().getColumn()) == 2) {

            int row = move.getStartPosition().getRow();
            //castle left
            if (move.getEndPosition().getColumn() == 3) {
                ChessPosition rookStart = new ChessPosition(row, 1);
                ChessPosition rookEnd = new ChessPosition(row, 4);
                ChessPiece rook = mainBoard.getPiece(rookStart);

                mainBoard.addPiece(rookStart, null);
                mainBoard.addPiece(rookEnd, rook);
            }
            //castle right
            else if (move.getEndPosition().getColumn() == 7) {
                ChessPosition rookStart = new ChessPosition(row, 8);
                ChessPosition rookEnd = new ChessPosition(row, 6);
                ChessPiece rook = mainBoard.getPiece(rookStart);

                mainBoard.addPiece(rookStart, null);
                mainBoard.addPiece(rookEnd, rook);
            }
        }
        mainBoard.addPiece(move.getStartPosition(), null);
        if (move.getPromotionPiece() != null){
            ChessPiece promoPiece = new ChessPiece(
                    piece.getTeamColor(),
                    move.getPromotionPiece()
            );
            mainBoard.addPiece(move.getEndPosition(), promoPiece);
        } else {
            mainBoard.addPiece(move.getEndPosition(), piece);
        }
    }

    //server can ask if the game already ended
    public boolean isGameOver(){
        return gameOver;
    }

    //server calls this when a player quits or a move ends in checkmate or stalemate
    public void setGameOver(boolean gameOver){
        this.gameOver = gameOver;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        ChessGame chessGame = (ChessGame) o;
        return Objects.equals(board, chessGame.board) && team == chessGame.team;
    }

    @Override
    public int hashCode() {
        return Objects.hash(board, team);
    }

}
