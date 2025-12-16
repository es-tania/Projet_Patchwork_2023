package fr.uge.patchwork;

import java.util.Arrays;

public sealed interface Patches permits Patch, LeatherPatch{
    
    /**
     * Checks if the pattern is a valid pattern
     * @param pattern the pattern to check
     * @return boolean Returns true if the pattern is valid
     */
    public static boolean isValidPattern(Notions[][] pattern) {
        return Arrays.stream(pattern)
                .flatMap(Arrays::stream)
                .allMatch(cell -> cell == Notions.EMPTY || cell == Notions.FABRIC);
    }

	/**
	 * Gets the field pattern
	 * @return int[][] The pattern
	 */
    public Notions[][] pattern();
    
    /**
     * Gets the field shape
     * @return String The shape
     */
    public String shape();
    
	/**
	 * Gets the field width
	 * @return int The width
	 */
    default int column(){
        return 1;
    }
    
	/**
	 * Gets the field height
	 * @return int The height
	 */
    default int row(){
        return 1;
    }

	/**
	 * Gets the field buttons
	 * @return int The buttons
	 */
	default public int buttons() {
        return 0;
    }

	public String color();

	/**
	 * Gets the field time
	 * @return int The time
	 */
	default public int time() {
        return 0;
    }
	
	/**
	 * Rotate the patch in 90 degrees clockwise
     * @return Patch The rotated patch
	 */
	default public Patches rotate90Clockwise(){
		return this;
	}

	/**
	 * Returns true if the patch is a leather patch 1x1
	 * @return boolean
	 */
	default public boolean isLeatherPatch(){
		return false;
	}
}