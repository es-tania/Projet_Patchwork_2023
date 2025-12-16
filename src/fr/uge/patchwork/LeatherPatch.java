package fr.uge.patchwork;


public record LeatherPatch(String shape, Notions[][] pattern, String color) implements Cell, Patches{
    public LeatherPatch(){
        this("#", new Notions[][] {{Notions.FABRIC}}, "#226181");
    }
    
    
    @Override
	public String toString() {
    	/* Affiche sur le plateau en fonction de la forme donnée */
		return shape;
	}

	@Override
	public boolean isLeatherPatch(){
		return true;
	}
}