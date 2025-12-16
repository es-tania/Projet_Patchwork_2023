package fr.uge.patchwork;


import java.util.ArrayList;
import java.util.Random;
import java.util.HashMap;
import java.util.List;
import java.util.Objects;


public class BoardGame {
	public final static int size = 8;
    private final HashMap<Integer, List<Cell>> grid = new HashMap<>();
    private Player currentPlayer;
    private ArrayList<Player> players = new ArrayList<Player>();
    private HashMap<Integer, SpecialCell> specialCells = new HashMap<>();
    private Player arrivedFirst = null;
    
    public BoardGame() {
    	for (int i = 1; i <= size * size; i++) {
            grid.put(i, new ArrayList<>());
        }
    	
        /* Placer les boutons sur le plateau */
    	specialCells.put(positionInNumber(2, 6), SpecialCell.BUTTONS);
    	specialCells.put(positionInNumber(1, 2), SpecialCell.BUTTONS);
    	specialCells.put(positionInNumber(6, 2), SpecialCell.BUTTONS);
    	specialCells.put(positionInNumber(6, 6), SpecialCell.BUTTONS);

        /* Placer les pièces de tissus 1x1 sur le plateau */
    	specialCells.put(positionInNumber(0, 4), SpecialCell.LEATHER);
    	specialCells.put(positionInNumber(2, 2), SpecialCell.LEATHER);
    	specialCells.put(positionInNumber(3, 5), SpecialCell.LEATHER);
    	specialCells.put(positionInNumber(5, 4), SpecialCell.LEATHER);
    	specialCells.put(positionInNumber(7, 6), SpecialCell.LEATHER);
    }   
    
    /* Calcul le numéro de la position x et y */
    private static int positionInNumber(int x, int y) {
    	if(x < 0 || x > 8 || y < 0 || y > 8) {
    		throw new IllegalArgumentException("Valeur non compris entre 0 et 8");
    	}
    	return x * size + y;
    }
    
    /**
     * Sets a random player as first player
     */
    public void selectFirstPlayer() {
        var random = new Random();
        int randomIndex = random.nextInt(2); 
        currentPlayer = players.get(randomIndex);
    }
    
    /**
     * Gets the current player
     * @return Player The current player
     */
    public Player getCurrentPlayer() {
        return currentPlayer;
    }


    /**
     * Sets a player as current player
     * @param player The player to set as current player
     */
    public void setCurrentPlayer(Player player) {
    	Objects.requireNonNull(player);
        currentPlayer = player;
    }
    
    public HashMap<Integer, List<Cell>> grid(){
    	return grid;
    }
    
    public HashMap<Integer, SpecialCell> specialCells(){
    	return specialCells;
    }

    /**
     * Gets the next player
     * @return Player The next player
     */
    public Player getNextPlayer() {

        int currentPlayerIndex = players.indexOf(currentPlayer);
        int nextPlayerIndex = (currentPlayerIndex + 1) % players.size();
        
        /* Si l'autre joueur est arrivé à la dernière case */
        if(players.get(nextPlayerIndex).pawn().isOnLastCell()){
            return currentPlayer;
        }else{
            return players.get(nextPlayerIndex);
        }
    }

    /**
     * Add a player to the player's list
     * @param player The player
     */
    public void addPlayer(Player player) {
        var playerList = grid.getOrDefault(1, new ArrayList<>());
        playerList.add(player.pawn());
        grid.put(player.pawn().position(), playerList);
        players.add(player);
    }

    public boolean movePlayerToNewPosition(int newPosition) {
    	return movePlayerToNewPosition(newPosition, false);
    }
    
    public boolean movePlayerToNewPosition(int newPosition, boolean isGraphic) {
    	/* Position du joueur */
    	var playerPawn = currentPlayer.pawn();
    	var actualPosition = currentPlayer.playerPosition();
    	var wonLeatherPatch = false;

        /* On remet la case null */
        var cell = grid.get(actualPosition);
        cell.remove(currentPlayer.pawn());

        /* On remplace l'ancien pion du joueur par le nouveau */
        currentPlayer.setPosition(new Pawn(newPosition, playerPawn.symbol()));

        /* On vérifie si le joueur est sur une case spéciale */
        if(isGraphic) {
        	wonLeatherPatch = playerOnCellGraphic(actualPosition, newPosition);

        	if(newPosition > (size * size)){
        		newPosition = (size * size);
        		arrivedFirst = currentPlayer;
        	}
        	
        }else {
            playerOnCell(actualPosition, newPosition);
        }
        
        /* On vérifie si le joueur est sur à la dernière case */
        if(playerPawn.isOnLastCell()){
            return false;
        }

        /* On met à jour la nouvelle case avec le joueur */
        List<Cell> cellList = grid.computeIfAbsent(newPosition, key -> new ArrayList<>());
        cellList.add(currentPlayer.pawn());
        return wonLeatherPatch;
    }

    /* Déplacement du joueur en fonction du nombre de case de la pièce */
    /**
     * Moves the pawn according the patch's moves
     * @param patch The patch
     */
    public void movePlayer(Patch patch) {
    	/* Nombre de case */
    	var time = patch.time();
    	/* Position du joueur */
    	var actualPosition = currentPlayer.playerPosition();
    	/* Nouvelle position */
    	int newPosition = actualPosition + time;
    	if(newPosition > (size * size)){
    		newPosition = (size * size);
    		arrivedFirst = currentPlayer;
    	}
    	movePlayerToNewPosition(newPosition);
    }
    
    /**
     * Moves the player's pawn to pass the opponent's
     * @return int The number of moves
     */
    public int movePlayerToNextPlayer() {
        /* On récupère l'adversaire dans le tableau des joueurs */
        var nextPlayerIndex = (players.indexOf(currentPlayer) + 1) % players.size();
        
        /* Récupération position de l'adversaire */
        var nextPlayerPosition =  players.get(nextPlayerIndex).playerPosition();
  
        /* Calcul de la nouvelle position du joueur */
        int newPosition = nextPlayerPosition + 1;

    	if(newPosition > (size * size)){
    		newPosition = (size * size);
    		arrivedFirst = currentPlayer;
    	}
    	
        movePlayerToNewPosition(newPosition);
        
        return newPosition - nextPlayerPosition;
    }

    /**
     * Moves the player's pawn to pass the opponent's
     * @return int The number of moves
     */
    public int movePlayerToNextPlayerGraphic() {
        /* On récupère l'adversaire dans le tableau des joueurs */
        var nextPlayerIndex = (players.indexOf(currentPlayer) + 1) % players.size();
        
        /* Récupération position de l'adversaire */
        var nextPlayerPosition =  players.get(nextPlayerIndex).playerPosition();
  
        /* Calcul de la nouvelle position du joueur */
        int newPosition = nextPlayerPosition + 1;
        
        if(newPosition > size*size) {
        	newPosition = size*size;
        }

        return newPosition;
    }
    
    /**
     * Return a type of the cell the player is on
     * @return SpecialCell an enum value of SpecialCell
     */
    public void playerOnCell(int previousPosition, int newPosition){
        var keys = specialCells.keySet().stream()
        .filter(position ->  previousPosition < position && position <= newPosition)
        .toList();
        
        keys.forEach(key->{
            switch(specialCells.get(key)){
                case LEATHER :
                    System.out.println("You won a leather patch of dimension 1x1 !\nPlease place it on your board.");
                    currentPlayer.board().doPlacePatch(new LeatherPatch());
                    specialCells.remove(key);
                    break;
                case BUTTONS :
                    System.out.println("You earned your income !");
                    currentPlayer.getIncome();
                    break;
            };
        });
    }
    

    /**
     * Return a type of the cell the player is on
     * @return SpecialCell an enum value of SpecialCell
     */
    public boolean playerOnCellGraphic(int previousPosition, int newPosition){
        var keys = specialCells.keySet().stream()
        .filter(position ->  previousPosition < position && position <= newPosition)
        .toList();
        
        var wonLeatherPatch = false;
        
        for (int i = 0; i < keys.size(); i++) {
            switch(specialCells.get(keys.get(i))){
            case LEATHER :
            	wonLeatherPatch = true;
                specialCells.remove(keys.get(i));
                break;
            case BUTTONS :
                currentPlayer.getIncome();
                break;
            };
		}
        return wonLeatherPatch;
    }
    
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();

        for (int i = 1; i <= 8; i++) {
            for (int j = 1; j <= 8; j++) {
                int position = (i - 1) * 8 + j;

                sb.append("[");
                if (position == currentPlayer.playerPosition()) {
                    sb.append(currentPlayer.pawn().symbol());
                } else {
                	List<Cell> cells = grid.getOrDefault(position, new ArrayList<>());
                    for (Cell cell : cells) {
                        sb.append(cell);
                    }
                    SpecialCell specialCell = specialCells.get(position);
                    if (specialCell != null) {
                        sb.append(specialCell);
                    }
                }
                
                sb.append("]");
                

            }

            sb.append("\n");
        }

        return sb.toString();
    }

    /**
     * Get which player arrived to the final space first
     * @return Player
     */
    public Player getWhoArrivedFirst() {
    	return arrivedFirst;
    }
}
