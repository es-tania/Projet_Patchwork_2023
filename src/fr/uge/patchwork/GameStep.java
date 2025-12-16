package fr.uge.patchwork;


public enum GameStep {
	CHOICE,
	PASS,
	PATCH,
	POSITION,
	END;
	
	private static final GameStep[] val = values();
	public GameStep getNext() {
		return val[ (this.ordinal()+1) % val.length];
	}
	
}