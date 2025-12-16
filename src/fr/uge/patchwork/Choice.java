package fr.uge.patchwork;


public enum Choice {
	PASS,
	BUY;


	private static final Choice[] val = values();
	public Choice getNext() {
		return val[ (this.ordinal()+1) % val.length];
	}
}
