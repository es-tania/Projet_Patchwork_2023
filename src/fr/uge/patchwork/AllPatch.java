package fr.uge.patchwork;


import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

public class AllPatch {
	/* Liste de toutes les pièces disponibles sur le plateau */
	private Queue<Patch> availablePatch = new LinkedList<>();

	/**
	 * Initializes all the patches
	 */
	public static AllPatch loadPiecesFromFile() throws IOException {		
		AllPatch queue = new AllPatch();
		String filePath = "./src/data/patches.txt";
		try (var reader = new BufferedReader(new FileReader(filePath))) {
			List<Patch> patch = new ArrayList<>();
			
			String line;
			while((line = reader.readLine()) != null) {
	            if (line.equals("-")) {
	                continue;
	            }
	            
				String[] parts = line.split(" ");
				
				int column = Integer.parseInt(parts[0]);
	            int row = Integer.parseInt(parts[1]);
	            int buttons = Integer.parseInt(parts[2]);
	            int price = Integer.parseInt(parts[3]);
	            int time = Integer.parseInt(parts[4]);
	            String symbol = parts[5];
	            String color = parts[6];
	            
	            // Créez le tableau de notation pour la pièce
	            Notions[][] pattern = new Notions[row][column];
	            for (int i = 0; i < row; i++) {
	                line = reader.readLine();
	                String[] element = line.split(" ");
	                for (int j = 0; j < column; j++) {
	                    String value = element[j];
	                    if (value.equals("F")) {
	                        pattern[i][j] = Notions.FABRIC;
	                    } else if (value.equals("E")) {
	                        pattern[i][j] = Notions.EMPTY;
	                    } else {
	                        // Gérer les cas d'erreur ou de valeur inconnue
	                    	System.out.println(value);
	                    	throw new IllegalArgumentException("Impossible de créer la pièce");
	                    }
	                }
	            }
	            
	            // Créez la pièce et ajoutez-la à la liste des pièces
	            patch.add(new Patch(column, row, buttons, price, time, symbol, pattern, color));
			}
			
			 // Mélangez les pièces
		    Collections.shuffle(patch);

		    // Ajoutez la pièce spéciale à la liste des pièces
		    patch.add(new Patch(2, 1, 1, 3, 4, "I", new Notions[][] {{Notions.FABRIC, Notions.FABRIC}}, "#e5e3d5"));

		    // Ajoutez toutes les pièces à la file d'attente
		    queue.availablePatch.addAll(patch);

		    return queue;
		}
	}
	
	/*public static AllPatch loadPiecesFromFile(String filePath) {
		AllPatch queue = new AllPatch();
		
		// Le pattern permet de gérer la forme de la pièce
		
		
		ArrayList<Patch> patch = new ArrayList<>();
		
		for (int i = 0; i < 20; i++) {
			patch.add(new Patch(2, 2, 1, 3, 4, "*", new Notions[][] {
		        {Notions.FABRIC,Notions.FABRIC},
		        {Notions.FABRIC,Notions.FABRIC}
		    }));
		}

		for (int i = 0; i < 20; i++) {
			patch.add(new Patch(2, 2, 0, 2, 2, "#", new Notions[][] {
		        {Notions.FABRIC,Notions.FABRIC},
		        {Notions.EMPTY,Notions.FABRIC}
			}));
		}
		
		// On mélange les pièces car elles sont aléatoires
		Collections.shuffle(patch);
		
		patch.add(new Patch(2, 1, 1, 3, 4, "-", new Notions[][] {
			{Notions.FABRIC,Notions.FABRIC}
	    }));
		
		queue.availablePatch.addAll(patch);
		
		return queue;
	}*/
	
	/**
	 * Gets the available pathes
	 * @return ArrayList The available patches
	 */
	public Queue<Patch> getAllPatch(){
		return this.availablePatch;
	}


	/**
	 * Gets the selected patch by the player
	 * @param index The index of th epatch in the array availablePatch
	 * @return Patch The chosen patch
	 */
	public Patch getPatch(int position) {
		
		/* Mettre en boucle jusqu'à avoir la position en index 0 */
		for (int i = 0; i < position-1; i++) {
			var patch = availablePatch.poll();
			availablePatch.add(patch);
		}
		
	    /* Récupération de la pièce choisie par l'index */
	    var chosenPatch = availablePatch.poll();

	    return (Patch) chosenPatch;
	}


	/**
	 * Prints the 3 next available patches
	 */
	public void displayPatches() {
		availablePatch.stream().limit(3).forEachOrdered(p->System.out.println(p.toString()));
	}

	
	/**
	 * Gets the cheapest
	 */
	public int cheapestThreePatches() {
		return availablePatch.stream().limit(3).mapToInt(p->p.price()).min().getAsInt();
	}
	

	/**
	 * Gets the 3 next available patches
	 */
	public List<Patch> getThreePatches() {
		return availablePatch.stream().limit(3).toList();
	}
}
