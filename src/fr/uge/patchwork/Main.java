package fr.uge.patchwork;


import java.io.IOException;
import java.util.Scanner;

public class Main {

	public static void main(String[] args) throws IOException {

		Scanner scanner = new Scanner(System.in);
		System.out.println("Play in terminal or graphic version ? (1/2)");
		var noVersion= true;
		while(noVersion) {
			var version = scanner.next();
			switch(version) {
				case "1" -> {
					noVersion = false;
					break;
				}
				case "2" -> {
					GameController.startGraphic();
					noVersion = false;
					scanner.close();
					return;
				}
				default -> {
					System.out.println("Chose 1 or 2");
					break;
				}
			}
		}
    	/* Création des plateaux des joueurs */
        var board1 = new BoardPlayer();
        var board2 = new BoardPlayer();
        
        /* Création de toutes les pièces de tissus */
        var allPatch = AllPatch.loadPiecesFromFile();
            
        /* Création des joueurs */
        var player1 = new Player("Joueur 1", new Pawn("1"), board1, "#6c4d3b");
        var player2 = new Player("Joueur 2", new Pawn("2"), board2, "#009fd0");

		/* Création d'un plateau de jeu */
		var gameboard = new BoardGame();
		gameboard.addPlayer(player1);
		gameboard.addPlayer(player2);
		gameboard.selectFirstPlayer();

		
		boolean bonusTileIsAvailable = true;

		while (!player1.pawn().isOnLastCell() || !player2.pawn().isOnLastCell()) {
//        while(true) {

			/* Récupération du joueur actuel */
			var currentPlayer = gameboard.getCurrentPlayer();

			if(currentPlayer.pawn().isOnLastCell()) {
				System.out.println("GET NEXT PLAYER");
				continue;
			}
			
			var boardPlayer = currentPlayer.board();

			/* Affichage du plateau de jeu actuel */
			System.out.println("Current game board :");
			/* gameboard.print2DSpiral(); */
			System.out.println(gameboard);

			/* Affichage des 3 pièces après le pion neutre */
			System.out.println("Patch to buy :");
			allPatch.displayPatches();

			/* Affichage des infos du joueur actuel */
			System.out.println(currentPlayer);

			System.out.println("Do you want buy a patch ? (yes or no) :");

			String buy = null;
			/* Vérification si le joueur peut acheter une pièce */
			if (currentPlayer.nbButtons() < allPatch.cheapestThreePatches()) {
				System.out.println("You can't buy a patch, you don't have enough buttons.");
				buy = "no";
			} else {
				buy = scanner.next();
			}

			/* Si le joueur veut acheter une pièce */
			if (buy.equals("yes")) {
				Patch patch = null;
				while (true) {

					/* Récupération du choix de pièce du joueur */
					System.out.println("Choose a valid patch (1/2/3) :");
					int choice = scanner.nextInt();
					patch = allPatch.getPatch(choice);

					/*
					 * Si patch est null c'est que le joueur n'a pas choisi une des pièces proposé
					 */
					if (patch == null) {
						continue;
					}

					/*
					 * On vérifie si le nombre de pièce possédé par le joueur est suffisant pour
					 * l'achat de la pièce
					 */
					if (currentPlayer.nbButtons() < patch.price()) {
						System.out.println("You don't have enough buttons to buy this patch.");
						continue;
					}
					break;
				}

				/* ON déplace le joueur en fonction du nombre de cases sur la pièce acheté */
				gameboard.movePlayer(patch);

				/* On change le nombre de boutons possédé par le joueur */
				currentPlayer.changeNumberButtons(patch);
				/* On place le patch */
				boardPlayer.doPlacePatch(patch);
				/* On regarde si le joueur a gagné la pièce 7*7 */
				if(bonusTileIsAvailable && currentPlayer.checkFilledSevenSquare()) {
					bonusTileIsAvailable = false;
				}

			} else if (buy.equals("no")) {
				/*
				 * On fera ici toutes les étapes pour quand le joueur ne peut pas acheter de
				 * pièce
				 */

				/*
				 * On bouge le joueur juste après son adversaire et on récupère le nombre de
				 * case parcouru
				 */
				var distance = gameboard.movePlayerToNextPlayer();
				/* On lui ajoute en bouton, le nombre de case parcouru */
				currentPlayer.addButtonsToPlayer(distance);
			}

			/* Affichage du plateau de jeu du joueur */
			System.out.println("Current player board :");
			System.out.println(currentPlayer.board());

			/*
			 * On change de joueur (il faudra changer la méthode pour que le tour soit au
			 * joueur le plus en retard)
			 */
			gameboard.setCurrentPlayer(gameboard.getNextPlayer());
		}
		
//		Announce winner
		System.out.println("=== END OF GAME ===");
		System.out.println("...COUNTING POINTS...");
		System.out.println("Player1 has "+player1.getPoints()+" points");
		System.out.println("Player2 has "+player2.getPoints()+" points");
		System.out.println("...COUNTING POINTS...");
		if(player1.getPoints() > player2.getPoints()) {
			System.out.println("The winner is Player1");
		}else if(player1.getPoints() < player2.getPoints()) {
			System.out.println("The winner is Player2");
		}else {
			if(player1.equals(gameboard.getWhoArrivedFirst())) {
				System.out.println("The winner is Player1");
			}else {
				System.out.println("The winner is Player2");
			}
		}
		scanner.close();
	}
}
