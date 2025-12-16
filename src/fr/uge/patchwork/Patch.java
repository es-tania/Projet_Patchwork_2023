package fr.uge.patchwork;


import java.util.Arrays;
import java.util.Objects;
import java.util.stream.Collectors;

public record Patch(
		int column, 
		int row, 
		int buttons, 
		int price, 
		int time, 
		String shape,
		Notions[][] pattern,
		String color
) implements Cell, Patches {
	
    public Patch {
    	Objects.requireNonNull(shape);
    	Objects.requireNonNull(color);
		if(column < 1 || row < 1 || buttons < 0 || price < 0 || time < 0) {
			throw new IllegalArgumentException();
		}
		if (pattern.length != row || pattern[0].length != column || !Patches.isValidPattern(pattern)) {
		    throw new IllegalArgumentException("Invalid pattern dimensions");
		}

    }
    

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();

        // Affichage du motif
        sb.append(Arrays.stream(pattern)
                .map(Arrays::toString)
                .collect(Collectors.joining("\n")));
        sb.append("\n");

        // Affichage des informations supplémentaires
        sb.append("Price: ").append(price).append(" buttons\n");
        sb.append("Time: ").append(time).append(" cells\n");
        sb.append("Number buttons: ").append(buttons).append(" buttons\n");

        return sb.toString();
    }

    
	/**
	 * Rotate the patch in 90 degrees clockwise
     * @return Patch The rotated patch
	 */
	public Patches rotate90Clockwise(){
        var tmp = new Notions[column][row];
		for (int i = 0; i < row; i++) {
			for (int j = 0; j < column; j++) {
				tmp[j][row - 1 - i] = pattern[i][j];
			}
		}

        return new Patch(row, column, buttons, price, time, shape, tmp, color);

	}
}
