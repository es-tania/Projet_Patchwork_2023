package fr.uge.patchwork;


import java.util.ArrayList;
import java.util.Arrays;
import java.util.Objects;
import java.util.Scanner;
import java.util.stream.IntStream;

public class BoardPlayer {
	/* Taille du plateau */
	private static int size = 9;
	/* Plateau du joueur */
	private CellFabric[][] grid = new CellFabric[size][size];
	/* Liste de toutes les pièces possédé par le joueur */
	private ArrayList<Patches> pieces = new ArrayList<Patches>();

	
	public CellFabric[][] grid(){
		return grid;
	}
	
	/**
	 * Places the patch on the player's grid and add it to their list
	 * @param patch The patch to be placed
	 * @param x The coordinate x
	 * @param y The coordinate y
	 */
	public void placePatch(Patches patch, int x, int y) {
	    var pattern = patch.pattern();
	    
	    IntStream.range(x, x + patch.row())
        .forEach(i -> IntStream.range(y, y + patch.column())
                .filter(j -> pattern[i - x][j - y] == Notions.FABRIC)
                .forEach(j -> grid[i][j] = new CellFabric(patch.shape(),patch.color())));
                
	    
	    /* Ajoute la pièce à la liste de pièces possédé par le joueur */
	    pieces.add(patch);
	}
	
	/**
	 * Checks availability at the coordinates of the patch to be placed
	 * @param piece The patch to place
	 * @param x The coordinate X
	 * @param y The coordinate Y
	 * @return boolean
	 */
	public boolean isPlacementValid(Patches patch, int x, int y) {
		var pattern = patch.pattern();

	    boolean isValid = IntStream.range(x, x + patch.row())
	            .allMatch(i -> 
		            IntStream.range(y, y + patch.column())
	                    .noneMatch(j -> pattern[i - x][j - y].equals(Notions.FABRIC) && !Objects.isNull(grid[i][j]) )
            		);
	    				
	    if (!isValid) {
	        System.out.println("Cannot place piece here, space already occupied.");
	    }

	    return isValid;
	}

	/**
	 * Counts the buttons on the board
	 * @return int The number of buttons
	 */
	public int countButtons() {
	    return pieces.stream().mapToInt(Patches::buttons).sum();
	}

	/**
	 * Wrapper of placePatch()
	 * @param Patch patch to place
	 * @return void
	 */
	/* TODO rename */
	private void doPlacePatch(Patches patch, Scanner scanner){
		Boolean isValidPlacement = false;
		while (true) {
			
			if(!patch.isLeatherPatch()){
				System.out.println("To rotate the patch, please press R. Otherwise press anything.");
				var next = scanner.next();
				if(next.toUpperCase().equals("R")){
					patch = patch.rotate90Clockwise();
					System.out.println("You rotated the patch :");
					continue;
				}
			}

			/* Récupération des coordonnées pour placer la pièce */
			System.out.println("Enter coordinates to place patch (y x):");
			int x = scanner.nextInt();
			int y = scanner.nextInt();
			
			/* On vérifie si l'emplacement de la pièce est valide */
			isValidPlacement = isPlacementValid(patch, x, y);
			
			/* SI ce n'est aps le cas on redemande au joueur un emplacement */
			if(isValidPlacement == false) {
				continue;
			}

			/* Sinon on place la pièce */
			placePatch(patch, x, y);			
			break;
		}
	}

	
	public void doPlacePatch(Patches patch){
		Scanner scanner = new Scanner(System.in);
		doPlacePatch(patch, scanner);
	}
	
	/**
	 * Prints the player's board
	 */
	@Override
	public String toString() {
	    StringBuilder stringBuilder = new StringBuilder();
	    stringBuilder.append("   ");
	    IntStream.range(0, grid.length)
	            .forEach(i -> stringBuilder.append("[").append(i).append("]"));
	    stringBuilder.append("\n");

	    IntStream.range(0, grid.length)
	            .forEach(i -> {
	                stringBuilder.append("[").append(i).append("]");
	                Arrays.stream(grid[i])
	                        .map(piece -> piece == null ? "[ ]" : "[" + piece.shape() + "]")
	                        .forEach(stringBuilder::append);
	                stringBuilder.append("\n");
	    });

	    return stringBuilder.toString();
	}
	
	/**
	 * Gets the number of empty patch cell on the board
	 * @return int number of empty patch cell on the board
	 */
	public int countEmptyCells() {
		int countEmpty = 0;
		for (var row : grid) {
			for (var cell : row) {
				countEmpty += Objects.isNull(cell) ? 1 : 0;
			}
		}
		return countEmpty;
	}
	
	/**
	 * Check if the board filled a 7*7 square
	 * @return boolean, true if filled a 7*7 square
	 */
	public boolean filledSevenSquare() {
		var square = createSevenSquare();
		
//		get coordinates of top left from where to verify the 7x7 square 
		for (int i = 0; i < size-7; i++) {
			for (int j = 0; j < square.length; j++) {
//				verify the 7x7 square 
				var lineIsFilled = true;
				for (int i_square = i; i_square < i_square+7 && lineIsFilled; i_square++) {
					for (int j_square = j; j_square < j_square+7 && lineIsFilled; i_square++) {
						if(Objects.isNull(grid[i_square][j_square])) {
//							if it's empty in the center of grid, there is no 7*7
							if(i_square >= size-7 && i_square < 7 && j_square >= size-7 && j_square < 7 ) {
								return false;
							}
							lineIsFilled = false;
							break;
						}
					}
					if(!lineIsFilled) { // a line is not filled so stop here
						break;
					}
				}
				if(lineIsFilled) { // all the lines are filled
					return true;
				}
			}
		}
		return true;
	}

	private CellFabric[][] createSevenSquare(){
		var sevenSquare = new CellFabric[7][7];
		IntStream.range(0, 7-1)
		        .forEach(i -> {
		        	IntStream.range(0, 7-1)
            				.forEach(j -> sevenSquare[i][j] = new CellFabric("#"));
					});
		return sevenSquare;
	}
	
	/**
	 * Get the number of space in edge
	 * @return int, the number of space in edge
	 */
	public static int getSize(){
		return size;
	}
}
