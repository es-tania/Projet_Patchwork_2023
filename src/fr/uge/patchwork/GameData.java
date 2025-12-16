package fr.uge.patchwork;



import java.io.IOException;
import java.util.HashMap;
import java.util.Objects;

public class GameData {
	private BoardPlayer board1;
	private BoardPlayer board2;
	private AllPatch allPatch;
	private int selectedPatchAsIndex;
	private Patches selectedPatch;
	private Choice selectedChoice;
	private Player winner;
	private HashMap<String, Integer> coordinatesPatch;
	
	private Player player1;
	private Player player2;
	
	private BoardGame gameboard; 
	
	public GameData() throws IOException {
    	/* Création des plateaux des joueurs */
        board1 = new BoardPlayer();
        board2 = new BoardPlayer();
        
        /* Création de toutes les pièces de tissus */
        allPatch = AllPatch.loadPiecesFromFile();
        
        /* Permet de voir le rendu d'une pièce sur le plateau d'un joueur */
//        var patch = allPatch.getPatch(1);
//        board1.placePatch(patch, 0, 0);	
        
        
        /* Création des joueurs */
        player1 = new Player("Joueur 1", new Pawn("1"), board1, "#6c4d3b");
        player2 = new Player("Joueur 2", new Pawn("2"), board2, "#009fd0");
        
        /* Création d'un plateau de jeu */
        gameboard = new BoardGame();
        gameboard.addPlayer(player1);
        gameboard.addPlayer(player2);
        gameboard.selectFirstPlayer();
        
        selectedPatchAsIndex = -1;
        selectedPatch = null;
        selectedChoice = null;
        winner = null;
        coordinatesPatch = new HashMap<>();
        coordinatesPatch.put("x", 0);
        coordinatesPatch.put("y", 0);
	}
	
	/**
	 * Get player1
	 * @return Player
	 */
	public Player player1() {
		return player1;
	}

	/**
	 * Get player2
	 * @return Player
	 */
	public Player player2() {
		return player2;
	}

	/**
	 * Get gameboard
	 * @return BoardGame
	 */
	public BoardGame gameboard() {
		return gameboard;
	}

	/**
	 * Get allPatch
	 * @return AllPatch
	 */
	public AllPatch allPatch() {
		return allPatch;
	}

	/**
	 * Get board1
	 * @return BoardPlayer
	 */
	public BoardPlayer board1() {
		return board1;
	}

	/**
	 * Get board2
	 * @return BoardPlayer
	 */
	public BoardPlayer board2() {
		return board2;
	}

	/**
	 * Get winner
	 * @return Player
	 */
	public Player winner() {
		return winner;
	}

//	PATCHES
	/**
	 * set selectedPatch as the next patch
	 */
	public void setNextPatch() {
		selectedPatchAsIndex = (selectedPatchAsIndex+1) % 3;
		selectedPatch = allPatch.getThreePatches().get(selectedPatchAsIndex);
	}

	/**
	 * set selectedPatch as the next patch given in argument
	 */
	public void setNextPatch(int index) {
		selectedPatchAsIndex = index % 3;
		selectedPatch = allPatch.getThreePatches().get(selectedPatchAsIndex);
	}

	/**
	 * set selectedPatch as a leather patch
	 */
	public void setNextPatch(LeatherPatch patch) {
		selectedPatchAsIndex = -1;
		selectedPatch = patch;
	}

	/**
	 * set selectedPatch as the previous patch
	 */
	public void setPreviousPatch() {
		selectedPatchAsIndex = (selectedPatchAsIndex+2) % 3;
		selectedPatch = allPatch.getThreePatches().get(selectedPatchAsIndex);
	}

	/**
	 * get index of selectedPatch in the 3 choices
	 */
	public int getSelectedPatchAsIndex() {
		return selectedPatchAsIndex;
	}

	/**
	 * set selectedPatch as the next patch
	 */
	public Patches getSelectedPatch() {
		return selectedPatch;
	}

	/**
	 * Reinitialize the selected patch and its index
	 */
	public void reinitPatch() {
		selectedPatchAsIndex = -1;
		selectedPatch = null;
	}

	/**
	 * set the current as the next player
	 */
	public void setNextPlayer() {
		if(gameboard.getCurrentPlayer().playerPosition() > gameboard.getNextPlayer().playerPosition()) {
			gameboard.setCurrentPlayer(gameboard.getNextPlayer());
		}
	}

	/**
	 * place a patch on the current player's board
	 */
	public boolean placePatch() {
		if(selectedPatchAsIndex != -1) {
			allPatch.getPatch(selectedPatchAsIndex+1); // pattern of result is raw
			gameboard.getCurrentPlayer().board().placePatch(selectedPatch, coordinatesPatch.get("y"), coordinatesPatch.get("x"));
		}else {
			gameboard.getCurrentPlayer().board().placePatch(selectedPatch, coordinatesPatch.get("y"), coordinatesPatch.get("x"));
		}
        coordinatesPatch.put("x", 0);
        coordinatesPatch.put("y", 0);
        won7Square(); //checking
        var nCells = gameboard.getCurrentPlayer().getPosition().position() + selectedPatch.time();

        if(nCells > BoardGame.size*BoardGame.size) {
        	nCells = BoardGame.size*BoardGame.size;
        }
        
		return gameboard.movePlayerToNewPosition(nCells, true);
	}
	
	private void won7Square() {
		gameboard.getCurrentPlayer().checkFilledSevenSquare();
	}

	/**
	 * Move the selected right
	 */
	public void moveRight() {
		var newX = coordinatesPatch.get("x")+1;
		if(newX > BoardPlayer.getSize()-selectedPatch.column()) {
			return;
		}
        coordinatesPatch.put("x", newX);
		
	}

	/**
	 * Move the selected patch left
	 */
	public void moveLeft() {
		var newX = coordinatesPatch.get("x")-1;
		if(newX < 0) {
			return;
		}
        coordinatesPatch.put("x", newX);		
	}

	/**
	 * Move the selected patch down
	 */
	public void moveDown() {
		var newY = coordinatesPatch.get("y")+1;
		if(newY > BoardPlayer.getSize()-selectedPatch.row()) {
			return;
		}
        coordinatesPatch.put("y", newY);
	}

	/**
	 * Move the selected patch up
	 */
	public void moveUp() {
		var newY = coordinatesPatch.get("y")-1;
		if(newY < 0) {
			return;
		}
        coordinatesPatch.put("y", newY);	
	}

	/**
	 * Rotate the selected patch
	 */
	public void rotate() {
		if(Objects.isNull(selectedPatch)) {
			return;
		}
		selectedPatch = selectedPatch.rotate90Clockwise();
		if(coordinatesPatch.get("y")+selectedPatch.row() >= BoardPlayer.getSize()) {
			coordinatesPatch.put("y", BoardPlayer.getSize()-selectedPatch.row() );
		}
		if(coordinatesPatch.get("x")+selectedPatch.column() >= BoardPlayer.getSize()) {
			coordinatesPatch.put("x", BoardPlayer.getSize()-selectedPatch.column() );
		}
	}
	

	/**
	 * get the coordinates of the position of the selected patch on the player's board
	 * @return HashMap<String, Integer>, keys : x,y
	 */
	public HashMap<String, Integer> getCoordinatesPatch() {
		return coordinatesPatch;
	}
	
	/**
	 * Get the winner
	 * @return
	 */
	public Player getWinner() {
		if(player1.getPoints() > player2.getPoints()) {
			return player1;
		}else if(player1.getPoints() < player2.getPoints()) {
			return player2;
		}else {
			if(player1.equals(gameboard.getWhoArrivedFirst())) {
				return player1;
			}else {
				return player2;
			}
		}
	}
	
	/**
	 * Move the current player past the other player
	 * @return
	 */
	public boolean movePlayerToNextPlayer() {
		var nCells = gameboard.movePlayerToNextPlayerGraphic();
		gameboard.getCurrentPlayer().addButtonsToPlayer(nCells - gameboard.getNextPlayer().playerPosition());
		var leather = gameboard.movePlayerToNewPosition(nCells, true);
		setNextPlayer();
		return leather;
	}
	


//	CHOICE
	/**
	 * set the choice as the other one
	 */
	public void setNextChoice() {
		if(Objects.isNull(selectedChoice)) {
			selectedChoice = Choice.BUY;
		}else {
			selectedChoice = selectedChoice.getNext();
		}
	}

	/**
	 * set the choice as the given argument
	 */
	public void setNextChoice(Choice choice) {
		selectedChoice = choice;
	}

	/**
	 * set the choice as the previous one
	 */
	public void setPreviousChoice() {
		if(Objects.isNull(selectedChoice)) {
			selectedChoice = Choice.BUY;
		}else {
			selectedChoice = selectedChoice.getNext();
		}
	}

	/**
	 * get the choice
	 * @return Choice
	 */
	public Choice getSelectedChoice() {
		return selectedChoice;
	}

	/**
	 * Reinitialize selectedChoice
	 */
	public void reinitChoice() {
		selectedChoice = null;
	}
	/**
	 * Get current player
	 * @return Player
	 */
	public Player getCurrentPlayer() {
		return gameboard.getCurrentPlayer();
	}
	
	/**
	 * The current player buys a patch and lose money
	 */
	public void buy() {
		if(!selectedPatch.isLeatherPatch()) {
			gameboard.getCurrentPlayer().changeNumberButtons((Patch) selectedPatch);
		}
	}
	
	/**
	 * Check if the player can buy the selected patch
	 * @return boolean, trus if they can buy
	 */
	public boolean playerCanBuy() {
		if(!selectedPatch.isLeatherPatch()) {
			return gameboard.getCurrentPlayer().nbButtons() >= ((Patch) selectedPatch).price();
		}else {
			return true;
		}
	}
	
	/**
	 * Check if patch can be placed
	 * @return boolean
	 */
	public boolean canPlacePatch() {
		if(Objects.isNull(selectedPatch)) {
			return true;
		}
		return gameboard.getCurrentPlayer().board().isPlacementValid(selectedPatch, coordinatesPatch.get("y"), coordinatesPatch.get("x"));
	}

	/**
	 * Check if patch can be placed
	 * @return
	 */
	public boolean isEnd() {
		return player1.getPosition().isOnLastCell() && player2.getPosition().isOnLastCell();
	}
	
	/**
	 * Set who is winner
	 */
	public void whoIsWinner() {
		if(player1.getPoints() > player2.getPoints()) {
			winner = player1;
		}else if(player1.getPoints() < player2.getPoints()) {
			winner = player2;
		}else {
			if(player1.equals(gameboard.getWhoArrivedFirst())) {
				winner = player1;
			}else {
				winner = player2;
			}
		}
	}
}	
