package fr.uge.patchwork;



import java.awt.Color;
import java.awt.Font;
import java.awt.FontFormatException;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.geom.Rectangle2D;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Objects;

import javax.imageio.ImageIO;

import fr.umlv.zen5.ApplicationContext;

public record GameView(int xOrigin, int yOrigin, float height, float width) {
	/**
	 * Create a new GameView
	 * 
	 * @param xOrigin Abscissa of the left-hand corner of the area displaying the
	 *                game. Abscissas are counted from left to right.
	 * @param yOrigin Ordinate of the left-hand corner of the area displaying the
	 *                game. Ordinates are counted from top to bottom.
	 * @param data    SimpleGameData storing each piece of information on the
	 *                current state of the game to be displayed.
	 * @return SimpleGameView
	 */

	static int gameBoardCellSize = 80;
	static int playerBoardCellSize = 40;
	static int patchCellSize = 25;
	
	/**
	 * Initialize the game view
	 * @param int xOrigin
	 * @param int yOrigin
	 * @param float height
	 * @param float width
	 * @return GameView
	 */
	public static GameView initGameGraphics(int xOrigin, int yOrigin, float height, float width) {
		return new GameView(xOrigin, yOrigin, height, width);
	}
	
	/**
	 * Set color
	 * @param String color
	 * @return Color color in ex
	 */
	public Color changeColor(String color) {
		 // Dessiner le rectangle de fond noir
		 String hexColor = color; // Couleur rouge en hexadécimal

		 // Convertir la couleur hexadécimale en objet Color
		 Color customColor = Color.decode(hexColor);
		 
		return customColor;
	}
	
	/**
	 * Load the font
	 * @return Font
	 */
	public Font loadFont() {
	    // Changer la taille du texte
		try {
			return Font.createFont(Font.TRUETYPE_FONT, Files.newInputStream(Paths.get("./fonts/CoffeCake.ttf")));
		} catch (IOException e) {
		    e.printStackTrace();
		} catch (FontFormatException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return new Font("Arial", Font.BOLD, 24);
	}
	
	/**
	 * Draw a text
	 * @param graphics
	 * @param x
	 * @param y
	 * @param text
	 * @param fontSize
	 */
	public void drawText(Graphics2D graphics, int x, int y, String text, float fontSize) {
		var font = loadFont();
	    Font sizedFont = font.deriveFont(fontSize);
	    graphics.setFont(sizedFont);
	    graphics.setColor(Color.WHITE);
	    graphics.drawString(text, x, y);
	}
	
	/**
	 * Draw a text in warning color
	 * @param graphics
	 * @param x
	 * @param y
	 * @param text
	 * @param fontSize
	 */
	public void drawTextWarning(Graphics2D graphics, int x, int y, String text, float fontSize) {
		var font = loadFont();
	    Font sizedFont = font.deriveFont(fontSize);
	    graphics.setFont(sizedFont);
	    graphics.setColor(Color.ORANGE);
	    graphics.drawString(text, x, y);
	}
	
	/* Page d'accueil */
	/**
	 * draw home screen
	 * @param context
	 * @param view
	 */
	public static void drawHome(ApplicationContext context, GameView view) {
		context.renderFrame(graphics -> view.drawHome(graphics)); 
	}
	
	private void drawHome (Graphics2D graphics) {
		graphics.setColor(Color.BLACK);
		graphics.fill(new Rectangle2D.Float(0, 0, width, height));
		
		var font = loadFont();
		
	    try {
	        // Affichage de l'image du menu
	        Image image = ImageIO.read(Path.of("./src/img/game.jpg").toUri().toURL());
	        
	        int imageHeight = image.getHeight(null);

	        graphics.drawImage(image, xOrigin, yOrigin, (int)width,imageHeight,  null);
	    } catch (IOException e) {
	        e.printStackTrace();
	    }
		
		String text = "Appuyer sur ESPACE pour demarrer la partie."; // Le texte à afficher
		
		// Définir la taille du texte
	    float fontSize = 60.0f; // Taille du texte en points
	    Font sizedFont = font.deriveFont(fontSize);

	    // Appliquer la police avec la taille spécifiée au texte
	    graphics.setFont(sizedFont);
	    
	    FontMetrics fontMetrics = graphics.getFontMetrics();
	    int x =  (int)(width - fontMetrics.stringWidth(text)) / 2; // Calculer la position horizontale centrée
	    int y = (int)(height - fontMetrics.getHeight()) - 70 + fontMetrics.getAscent(); // Calculer la position verticale centrée
	    
	    // Récupérer les dimensions du texte pour créer le rectangle de fond
	    int textWidth = fontMetrics.stringWidth(text);
	    int textHeight = fontMetrics.getHeight();

	    // Définir les coordonnées du rectangle de fond
	    int rectX = x - 15; // Décaler légèrement à gauche
	    int rectY = y - fontMetrics.getAscent() - 15; // Décaler légèrement vers le haut
	    int rectWidth = textWidth + 25; // Ajouter une marge de 10 pixels de chaque côté
	    int rectHeight = textHeight + 25; // Ajouter une marge de 10 pixels en haut et en bas

		// Utiliser la couleur personnalisée dans le dessin
		graphics.setColor(changeColor("#bf3d19"));
	    graphics.fillRect(rectX, rectY, rectWidth, rectHeight);

	    // Dessiner le texte sur le fond noir
	    graphics.setColor(changeColor("#3a1a11"));
	    graphics.drawString(text, x, y);
	}

	
	/* Page du gamePlay */
	/**
	 * Draw game screen
	 * @param context
	 * @param view
	 * @param data
	 */
	public static void drawGamePlay(ApplicationContext context, GameView view, GameData data) {
		context.renderFrame(graphics -> view.drawGamePlay(graphics, data)); 
	}
	
	private void drawGamePlay (Graphics2D graphics, GameData data) {
		graphics.setColor(changeColor("#55150c"));
		graphics.fill(new Rectangle2D.Float(0, 0, width, height));
		
		try {
	        // Affichage de l'image du menu
	        Image image = ImageIO.read(new File("./src/img/logo.png"));		        
		    int imageWidth = image.getWidth(null);
		    int imageHeight = image.getHeight(null);
		        
		    // Définir la nouvelle taille de l'image
		    int newWidth = imageWidth / 2; // Divise la largeur par 2
		    int newHeight = imageHeight / 2; // Divise la hauteur par 2
		        
		    // Calculer la position horizontale centrée
		    int x = (int)(width - newWidth) / 2;
		    int y = 30;

		    graphics.drawImage(image, x, y, newWidth, newHeight, null);
		} catch (IOException e) {
			e.printStackTrace();
		}
		
		/* Affichage plateau joueur */
		
		int startY = (int)(height - 600) / 2;
		
		// Joueur 1
		int startXLeft = 60;
		drawBoardPlayer(graphics, data.player1(), data.board1(), startXLeft, startY);
		
		// Joueur 2
		int startXRight = (int)width - (40 * BoardPlayer.getSize()) - 100;
		drawBoardPlayer(graphics, data.player2(), data.board2(), startXRight, startY);		
		/* Affichage plateau de jeu */
		drawGameBoard(graphics, data.gameboard());

		/* Affichage des trois pièces disponibles à l'achat */
		if(data.player1().equals(data.gameboard().getCurrentPlayer())) {
			/* Si c'est au joueur 1 */
			drawAvailablePatches(graphics, data, startXLeft);
			if(!Objects.isNull(data.getSelectedPatch())) {
				drawSelectedPatchOnBoard(graphics, data, startXLeft, startY);
			}
		}else {
			/* Si c'est au joueur 2 */
			drawAvailablePatches(graphics, data, startXRight - 60);
			if(!Objects.isNull(data.getSelectedPatch())) {
				drawSelectedPatchOnBoard(graphics, data, startXRight,startY);
			}
		}
		
		
		/* Affichage des boutons de choix "Avancé" ou "Acheter"*/
		drawButtons(graphics, data);
	}
	
	/**
	 * Draw player's board
	 * @param graphics
	 * @param player
	 * @param board
	 * @param xBox
	 * @param yBox
	 */
	private void drawBoardPlayer(Graphics2D graphics, Player player, BoardPlayer board, int xBox, int yBox) {
//		graphics.setColor(Color.BLUE);
//		graphics.drawRect(xBox, yBox, 200, 200);
		
		// Affichage nom du joueur 
	    float fontSize = 40.0f; // Taille du texte en points
	    
		drawText(graphics, xBox + (playerBoardCellSize * BoardPlayer.getSize() / 2) - playerBoardCellSize, yBox, player.name(), fontSize);

		FontMetrics fontMetrics = graphics.getFontMetrics();
		
		int xRow =  xBox; // Calculer la position horizontale centrée
		int yRow = (int)(yBox + fontMetrics.getHeight()); // Calculer la position verticale centrée
		
		int yColumn = yRow;
		
		var grid = board.grid();
		
	    for (int i = 0; i < BoardPlayer.getSize(); i++) {
	    	// Nombre ligne
	    	xRow = xRow + playerBoardCellSize;
	        String number = Integer.toString(i);
	        drawText(graphics, xRow, yRow, number, fontSize);
	        
	        // Nombre colonne
	        yColumn = yColumn + playerBoardCellSize;
	        drawText(graphics, xBox, yColumn, number, fontSize);
	        
	        for (int j = 0; j < BoardPlayer.getSize(); j++) {
		        // Cases
		        int cellX = xBox + ((j + 1) * playerBoardCellSize) - 15;
		        int cellY = yRow + (i * playerBoardCellSize);
//		        graphics.setColor(changeColor("#e6d4cf"));
//		        graphics.fillRect(cellX, cellY, playerBoardCellSize, playerBoardCellSize);
		        graphics.setColor(changeColor("#e6d4cf"));
		        graphics.drawRect(cellX, cellY, playerBoardCellSize, playerBoardCellSize);
		        
		        // On dessine les pièces
		        if(grid[i][j] != null) {
		        	var color = grid[i][j].color();
		        	graphics.setColor(changeColor(color));
			        graphics.fillRect(cellX, cellY, playerBoardCellSize, playerBoardCellSize);
			        graphics.setColor(changeColor("#55150c"));
			        graphics.drawRect(cellX, cellY, playerBoardCellSize, playerBoardCellSize);
		        }
	        }
	    }
	    String numberButtons = "Nombre de boutons : " + player.nbButtons();
	    float nrButtonsSize = 30.0f; // Taille du texte en points
	    drawText(graphics, xBox, yBox + (playerBoardCellSize * (BoardPlayer.getSize() + 2)) + 20, numberButtons, nrButtonsSize);
	}
	
	/**
	 * Draw board of game
	 * @param graphics
	 * @param board
	 */
	private void drawGameBoard(Graphics2D graphics, BoardGame board) {
		int size = 8;
	    int boardWidth =  size * gameBoardCellSize; // Largeur totale du tableau
	    int boardHeight = size * gameBoardCellSize; // Hauteur totale du tableau

		// Calculer la position de départ pour centrer horizontalement
	    int startX = (int)(width - boardWidth) / 2;

		// Calculer la position de départ pour centrer verticalement
		int startY = (int)(height - boardHeight) / 2;
		
		int radius = gameBoardCellSize / 3; // Rayon du cercle
		int diameter = radius * 2; // Calculer le diamètre à partir du rayon

		var currentPlayer = board.getCurrentPlayer();
		for (int i = 1; i <= size; i++) {
			for (int j = 1; j <= size; j++) {
				// Création des cases
				int cellX = startX + (j * gameBoardCellSize) - gameBoardCellSize;
		        int cellY = startY + (i * gameBoardCellSize) - gameBoardCellSize;
		        graphics.setColor(changeColor("#e6d4cf"));
		        graphics.fillRect(cellX, cellY, gameBoardCellSize, gameBoardCellSize);
		        graphics.setColor(changeColor("#55150c"));
		        graphics.drawRect(cellX, cellY, gameBoardCellSize, gameBoardCellSize);
		        
		        // Affichage des éléments 
		        int position = (i - 1) * 8 + j;
		        if (position == currentPlayer.playerPosition()) {
		        	// Calculer les coordonnées du coin supérieur gauche du cercle
		        	int x = cellX + (gameBoardCellSize / 2) - radius;
		        	int y = cellY + (gameBoardCellSize / 2) - radius;

		        	// Dessiner le cercle
		        	graphics.setColor(changeColor(currentPlayer.color())); // Couleur du cercle
		        	graphics.fillOval(x, y, diameter, diameter);
		        }else if (position == board.getNextPlayer().playerPosition()) {
			        	// Calculer les coordonnées du coin supérieur gauche du cercle
			        	int x = cellX + (gameBoardCellSize / 2) - radius;
			        	int y = cellY + (gameBoardCellSize / 2) - radius;

			        	// Dessiner le cercle
			        	graphics.setColor(changeColor(board.getNextPlayer().color())); // Couleur du cercle
			        	graphics.fillOval(x, y, diameter, diameter);
		        }else {
//		        	List<Cell> cells = board.grid().getOrDefault(position, new ArrayList<>());
//	                for (Cell cell : cells) {
//	                	//sb.append(cell);
//	                }
	                SpecialCell specialCell = board.specialCells().get(position);
	                if (specialCell != null) {
	                	if(specialCell == SpecialCell.BUTTONS) {
		                	int x = cellX + (gameBoardCellSize / 2) - radius;
	    		        	int y = cellY + (gameBoardCellSize / 2) - radius;
	    		        	graphics.setColor(changeColor("#b98f21")); // Couleur du cercle
	    		        	graphics.fillOval(x, y, diameter, diameter);
//	    		        	try {
//	    		    	        // Affichage le bouton
//	    		    	        Image image = ImageIO.read(new File("./src/img/bouton.png"));
//	    		    	        graphics.drawImage(image, x, y, diameter, diameter,  null);
//	    		    	    } catch (IOException e) {
//	    		    	        e.printStackTrace();
//	    		    	    }
	                	} else if(specialCell == SpecialCell.LEATHER){
	                		int widthLeather = gameBoardCellSize / 2;
		                	int x = cellX + widthLeather / 2;
	    		        	int y = cellY + widthLeather / 2;
	                		
		                	graphics.setColor(changeColor("#3f3121"));
		                	graphics.fillRect(x, y, widthLeather, widthLeather);
	                	}
	                	
	                }
		        }
		        
			}
		}

	}

	/**
	 * draw available patches
	 * @param graphics
	 * @param data
	 * @param x
	 */
	private void drawAvailablePatches(Graphics2D graphics, GameData data, int x) {
		
		// Calculer la position de départ sur les axes X et Y
	    int startX = x;
		int startY = (int) (height / 2) + 80 * 3;
		String text = "Selectionnez une piece :"; // Le texte à afficher
	    float fontSize = 40.0f; // Taille du texte en point	    
	    drawText(graphics, startX, startY, text, fontSize);
	    var patches = data.allPatch().getThreePatches();
	    var index = data.getSelectedPatchAsIndex();
	    var selectedPatch = patches.get(0);
		
		for (int p = 0; p < patches.size(); p++) {
			var patch = patches.get(p);
			var pattern = patch.pattern();
			
			if(p == index) {
            	graphics.setColor(changeColor("#e6d4cf"));
            	graphics.fillRect(startX, startY + patchCellSize , patch.column()*patchCellSize + (patchCellSize * 2), patch.row()*patchCellSize + (patchCellSize * 2));
            	selectedPatch = patch;
			}
			
			for (int i = 0; i < patch.row(); i++) {
				for (int j = 0; j < patch.column() ; j++) {
					if(pattern[i][j] == Notions.FABRIC) {
		            	graphics.setColor(changeColor(patch.color()));
		            	graphics.fillRect(startX+ j*patchCellSize + patchCellSize , startY+ i* patchCellSize + (patchCellSize*2), patchCellSize, patchCellSize);
		            	graphics.setColor(Color.BLACK);
				        graphics.drawRect(startX+ j*patchCellSize + patchCellSize , startY+ i* patchCellSize + (patchCellSize*2), patchCellSize, patchCellSize);
					}
				}
			}

			startX += patch.column()*patchCellSize + (patchCellSize * 3);
			

		};
		
		var infosY = startY + patchCellSize * patches.get(0).row() + 6 * patchCellSize;
		float fontSizeInfos = 25.0f;
		
		FontMetrics fontMetrics = graphics.getFontMetrics();
		int widthPrice = (fontMetrics.stringWidth("Prix :") / 2) + 25;
		var valuePrice = Integer.toString(selectedPatch.price());
		
		drawText(graphics, x, infosY, "Prix : ", fontSizeInfos);
		drawText(graphics, x + widthPrice, infosY, valuePrice, fontSizeInfos);
		
		int widthTime = (fontMetrics.stringWidth("Nombre de case : ") / 2) + 40;
		var valueTime = Integer.toString(selectedPatch.time()); 
		
		drawText(graphics, x, infosY + 30, "Nombre de case : ", fontSizeInfos);
		drawText(graphics, x + widthTime, infosY + 30, valueTime, fontSizeInfos);
		
		
	}

	/**
	 * draw buttons
	 * @param graphics
	 * @param data
	 */
	public void drawButtons (Graphics2D graphics, GameData data) {
		int boxButtonX = (int)width / 3;
		int boxButtonY =  (int)(height / 2 + height / 3 + 30);
	    float fontSize = 40.0f;
		drawText(graphics, boxButtonX, boxButtonY,"Faite votre choix :", fontSize);
		 
		int buttonX = boxButtonX;
		int buttonY = boxButtonY + 90;

		FontMetrics fontMetrics = graphics.getFontMetrics();
		int x =  (int)(width - fontMetrics.stringWidth("Acheter")) / 2;
		
		if(data.getSelectedChoice() == Choice.BUY) {
			buttonNextOrBuy(graphics, "Acheter", buttonX, buttonY, true);
			buttonNextOrBuy(graphics, "Avancer", x, buttonY, false);
		}else {
			buttonNextOrBuy(graphics, "Avancer", x, buttonY, true);
			buttonNextOrBuy(graphics, "Acheter", buttonX, buttonY, false);
		}
		
	}
	
	/**
	 * draw button
	 * @param graphics
	 * @param text
	 * @param x
	 * @param y
	 * @param isSelected
	 */
	public void buttonNextOrBuy (Graphics2D graphics, String text, int x, int y, boolean isSelected) {
		graphics.setColor(changeColor("#55150c"));
//		graphics.fill(new Rectangle2D.Float(0, 0, width, height));
		FontMetrics fontMetrics = graphics.getFontMetrics();
		int width = fontMetrics.stringWidth(text)+ 50;
		int height = fontMetrics.getHeight() + 20;

		graphics.setColor(Color.WHITE);
		graphics.drawRect(x, y - height, width, height);
		if(isSelected) {
	    	graphics.setColor(changeColor("#e6d4cf"));
	    	graphics.fillRect(x, y - height, width, height);
		}
    	
		
		drawText(graphics, x + 25, y - 15, text, 40.0f);

		

	}
	
	/**
	 * draw selected patch on top of the board
	 * @param graphics
	 * @param data
	 * @param xLeft
	 * @param y
	 */
	private void drawSelectedPatchOnBoard(Graphics2D graphics, GameData data, int xLeft, int y) {
		var patch = data.getSelectedPatch();
		if(Objects.isNull(patch)) {
			return;
		}
		FontMetrics fontMetrics = graphics.getFontMetrics();
		int xRow =  xLeft - 15; // Calculer la position horizontale centrée
		int yRow = (int)(y + fontMetrics.getHeight()) + 16; // Calculer la position verticale centrée
		
		var grid = data.getCurrentPlayer().board().grid();

	    for (int i = data.getCoordinatesPatch().get("y"); i < (data.getCoordinatesPatch().get("y")+patch.row()); i++) {
	        
	        for (int j = data.getCoordinatesPatch().get("x"); j < (data.getCoordinatesPatch().get("x")+patch.column()); j++) {	

		        int cellX = xRow + ((j + 1) * playerBoardCellSize);
		        int cellY = yRow + (i * playerBoardCellSize);
		        // On dessine les pièces
		        if(patch.pattern()[i-data.getCoordinatesPatch().get("y")][j-data.getCoordinatesPatch().get("x")].equals(Notions.FABRIC)) {
			        if(Objects.isNull(grid[i][j])) {
			        	graphics.setColor(changeColor(patch.color()));
				        graphics.fillRect(cellX, cellY, playerBoardCellSize, playerBoardCellSize);
			        }else {
			        	graphics.setColor(changeColor("#aa0505"));
				        graphics.fillRect(cellX, cellY, playerBoardCellSize, playerBoardCellSize);
			        }
		        }

		        graphics.setColor(Color.WHITE);
		        graphics.drawRect(cellX, cellY, playerBoardCellSize, playerBoardCellSize);
	        }
	    }
	}

	/**
	 * Draw the warning
	 * @param context
	 * @param view
	 */
	public static void drawUnable(ApplicationContext context, GameView view) {
		context.renderFrame(graphics -> view.drawUnable(graphics)); 
	}
	
	private void drawUnable(Graphics2D graphics) {
		drawTextWarning(graphics, 150, 100, "Action non possible", (float)40.0);
		drawTextWarning(graphics, 150, 130, "retourner aux choix", (float)30.0);
		drawTextWarning(graphics, 150, 150, "en appuyant sur Z", (float)30.0);
	}

	/**
	 * draw the announce of the winner
	 * @param context
	 * @param view
	 * @param data
	 */
	public static void announceWinner(ApplicationContext context, GameView view, GameData data) {
		context.renderFrame(graphics -> view.announceWinner(graphics,data)); 
	}
	
	private void announceWinner(Graphics2D graphics, GameData data) {
		graphics.setColor(changeColor("#55150c"));
		graphics.fill(new Rectangle2D.Float(0, 0, width, height));

		drawTextWarning(graphics, 500, 500, "Gagnant :", (float)40.0);
		if(data.winner().equals(data.player1())) {
			drawTextWarning(graphics, 550, 530, "Player1", (float)40.0);
		}else {
			drawTextWarning(graphics, 550, 530, "Player2", (float)40.0);
		}
	}

}
