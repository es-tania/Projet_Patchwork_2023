package fr.uge.patchwork;


public record Pawn(int position, String symbol) implements Cell {
	
//	Constructor
	public Pawn(int position, String symbol) {
		this.position = position;
		this.symbol = symbol;
	}
	
//	Surcharge
	public Pawn() {
		this(1, "P");
	}
	
	public Pawn(String symbol) {
		this(1, symbol);
	}

	//@Override
	public String toString() {
		return symbol;
	}
	
	/**
	 * The pawn is on the last cell
	 */
	public boolean isOnLastCell() {
		return position == (BoardGame.size * BoardGame.size);
	}
	
	@Override
	public boolean equals(Object obj) {
		return obj instanceof Pawn pawn 
				&& position == pawn.position 
				&& symbol.equals(pawn.symbol);
	}

}
