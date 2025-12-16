package fr.uge.patchwork;



import java.util.Objects;

public class Player {
    private final String name;
    private int nbButtons;
    private Pawn pawn;
    private final BoardPlayer board;
    private boolean aGagneTuileBonus;
    private String color;
    
    // Constructeur
    public Player(String name, Pawn pawn, BoardPlayer board, String color ) {
    	Objects.requireNonNull(name);
    	Objects.requireNonNull(pawn);
    	Objects.requireNonNull(board);
    	Objects.requireNonNull(color);
        this.name = name;
        this.nbButtons = 5;
        this.pawn = pawn;
        this.board = board;
        this.aGagneTuileBonus = false;
        this.color = color;
    }
    
    // Getters et setters
    /**
     * Gets the field name
     * @return String The field name
     */
    public String name() {
        return name;
    }

    /**
     * Gets the field nbButtons
     * @return int The field nbButtons
     */
    public int nbButtons() {
        return nbButtons;
    }

    /**
     * Gets the field position
     * @return Pawn The field position
     */
    public Pawn pawn() {
        return pawn;
    }


    /**
     * Gets the field position
     * @return Pawn The field position
     */
    public Pawn getPosition() {
        return pawn;
    }
    
    /**
     * Sets the field position
     * @param pawn The pawn to set as position
     */
    public void setPosition(Pawn newPawn) {
    	pawn = newPawn;
    }

    /**
     * Gets the field board
     * @return BoardPlayer The field board
     */
    public BoardPlayer board() {
        return board;
    }
    
    public String color() {
        return color;
    }
    
    /**
     * Checks if the player won a bonus patch
     * @return boolean Return true if the player won it
     */
    public boolean aGagneTuileBonus() {
        return aGagneTuileBonus;
    }

    /**
     * Deducts the patch's price to the player's buttons
     * @param patch The patch
     */
    public void changeNumberButtons(Patch patch) {
    	nbButtons = nbButtons - patch.price();
    }
    
    /**
     * Adds buttons to the player's
     * @param number The number of buttons to add
     */
    public void addButtonsToPlayer(int number) {
    	nbButtons = nbButtons + number;
    }
    
    
    @Override 
    public String toString() {
    	return "Player name : " + name + "\nNumber buttons : " + nbButtons;
    }

    /**
     * Get income
     */
    public void getIncome(){
    	System.out.println(board.countButtons());
        nbButtons += board.countButtons();
    }
    
    /**
     * Get position in number
     */
    public int playerPosition(){
        return pawn.position();
    }
    
    /**
     * Return total points
     * @return int total points
     */
    public int getPoints() {
    	return aGagneTuileBonus ? 7 + nbButtons - 2*board.countEmptyCells() : nbButtons - 2*board.countEmptyCells();
    }
    
    /**
     * Check if the player has a 7*7 filled square on its board
     * @return boolean true if the player has a 7*7 filled square on its board
     */
    public boolean checkFilledSevenSquare() {
    	if(board.filledSevenSquare()) {
    		aGagneTuileBonus = true;
    		return true;
    	}
    	return false;
    }
    
}
