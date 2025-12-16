package fr.uge.patchwork;



import java.awt.Color;
import java.io.IOException;
import java.util.Objects;

import fr.umlv.zen5.Application;
import fr.umlv.zen5.ApplicationContext;
import fr.umlv.zen5.Event.Action;
import fr.umlv.zen5.KeyboardKey;

/**
 * The SimpleGameController class deals with the main game loop, including
 * retrieving raw user actions, sending them for analysis to the GameView and
 * GameData, and dealing with time events.
 * 
 * @author vincent
 */
public class GameController {
	/**
	 * Default constructor, which does basically nothing.
	 */
	public static boolean onGame = true;
	public GameController() {
		
	}
	
	/**
	 * Goes once in the game loop, which consists in retrieving user actions,
	 * transmissing it to the GameView and GameData, and dealing with time events.
	 * 
	 * @param context {@code ApplicationContext} of the game.
	 * @param data    GameData of the game.
	 * @param view    GameView of the game.
	 * @return        True if the game must continue, False if it must stop.
	 */
//	private static boolean gameLoop(ApplicationContext context, GameData data, GameView view) {
//		var event = context.pollOrWaitEvent(10);
//		if (event == null) {
//			return true;
//		}
//		
//		var action = event.getAction();
//		if (action == Action.KEY_PRESSED) {
//			System.out.println(event.getKey());
//		} 
//		
//		if (action == Action.KEY_RELEASED && event.getKey() == KeyboardKey.Q) {
//			return false;
//		}
//		return true;
//	}
	
	/**
	 * Sets up the game, then launches the game loop.
	 * 
	 * @param context {@code ApplicationContext} of the game.
	 * @throws IOException 
	 */
	private static void home (ApplicationContext context) throws IOException {
		var gameState = GameState.HOME;
		var gameStep = GameStep.CHOICE;
		/* Récupération des infos de l'écran */
		var screenInfo = context.getScreenInfo();
		int width = (int) screenInfo.getWidth();
		int height = (int) screenInfo.getHeight();
		var viewHome = GameView.initGameGraphics(0, 0, height, width);
		/* Permet de déssiner des choses à l'écran */
		GameView.drawHome(context, viewHome);
		
		var viewGamePlay = GameView.initGameGraphics(0, 0, height, width);
		var data = new GameData();
		var leather = false;
		
		while (onGame) {
			var event = context.pollOrWaitEvent(10);
			if (event == null) {
				continue;
			}
			
			var action = event.getAction();
			if (action == Action.KEY_RELEASED && event.getKey() == KeyboardKey.Q) {
				onGame = false;
				break;
			}
			
			if (gameState == GameState.HOME) {
				if (action == Action.KEY_PRESSED) {
					if (event.getKey() == KeyboardKey.SPACE) {
						gameState = GameState.GAMEPLAY;
						data.setNextChoice(Choice.BUY);
					}
				} 
		        // Logique de la page d'accueil
		    } else {
		    	switch(gameStep) {
			    	case CHOICE -> {
			    		if (action == Action.KEY_PRESSED) {
							switch(event.getKey()){
								case RIGHT, DOWN -> {
									data.setNextChoice();
								}
								case LEFT, UP -> {
									data.setPreviousChoice();
								}
								case SPACE -> {
									if(data.getSelectedChoice() == Choice.BUY) {
										gameStep = gameStep.getNext().getNext(); // PATCH
										data.setNextPatch(0);
									}else {
										gameStep = gameStep.getNext(); // PASS
										data.reinitChoice();
									}
								}
								default -> {
									continue;
								}
							}

							continue;
						} 
			    	}
			    	case PASS -> {
			    		leather = data.movePlayerToNextPlayer();
						if(leather) {
							data.setNextPatch(new LeatherPatch());
							gameStep = gameStep.getNext().getNext(); // POSITION
						}else {
							data.setNextPlayer();
							gameStep = gameStep.getNext().getNext().getNext().getNext(); // CHOICE
						}
						leather = false;
			    	}
			    	case PATCH -> {
			    		if (action == Action.KEY_PRESSED) {
							switch(event.getKey()){
								case RIGHT, DOWN -> {
									data.setNextPatch();
								}
								case LEFT, UP -> {
									data.setPreviousPatch();
								}
								case SPACE -> {
									if(data.playerCanBuy()) {
										gameStep = gameStep.getNext(); // POSITION
									}
								}
								case Z -> {
									gameStep = gameStep.getNext().getNext().getNext(); // CHOICE
									data.setNextChoice(Choice.BUY);
									data.reinitPatch();
								}
								default -> {
									continue;
								}
							}

							continue;
						} 
			    	}
			    	case POSITION -> {

//						view afficher selected patch sur player board
			    		if (action == Action.KEY_PRESSED) {
							switch(event.getKey()){
								case RIGHT -> {
									data.moveRight();
								}
								case LEFT -> {
									data.moveLeft();
								}
								case DOWN -> {
									data.moveDown();
								}
								case UP -> {
									data.moveUp();
								}
								case R -> {
									data.rotate();
								}
								case SPACE -> {
									if(data.canPlacePatch()) {
										leather = data.placePatch();
										data.buy();
										if(leather) {
											data.setNextPatch(new LeatherPatch());
											leather = false;
											continue;
										}else{
											gameStep = gameStep.getNext().getNext(); // CHOICE
											data.reinitPatch();
											data.setNextPlayer();
											leather = false;
										}
										
									}
								}
								case Z -> {
									gameStep = gameStep.getNext().getNext(); // CHOICE
									data.setNextChoice(Choice.BUY);
									data.reinitPatch();
								}
								default -> {
									continue;
								}
							}
						} 
			    	}

			    	case END -> {
			    		data.whoIsWinner();
			    	}
		    	}

				if(data.isEnd()) {
					gameStep = GameStep.END;
					if(!Objects.isNull(data.winner())) {
						GameView.announceWinner(context, viewGamePlay, data);
					}
				}else {
					/* Permet de dessiner des choses à l'écran */
					GameView.drawGamePlay(context, viewGamePlay, data);
					if((gameStep == GameStep.PATCH && !data.playerCanBuy()) || (gameStep == GameStep.POSITION && !data.canPlacePatch())) {
						GameView.drawUnable(context, viewGamePlay);
					}
				}
				continue;
		    }
		}

		context.exit(0);
		return;
		
		/* Création des données du jeu */
		/*var data = new GameData();*/
		/* Initialisation de la page */
		/*var view = GameView.initGameGraphics(0, 0, height, width);
		GameView.draw(context, data, view);*/

		/* Boucle qui tourne tant qu'on quitte pas le programme */
		/*while(true) {
			if(!gameLoop(context, data, view)) {
				context.exit(0);
				return;
			}else {
				
			}
		}*/
	}
	
	public static void startGraphic() {
		Application.run(Color.BLACK, t -> {
			try {
				home(t);
			} catch (IOException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		});
	}
}