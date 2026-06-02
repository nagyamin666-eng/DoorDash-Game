package game.engine;
import game.engine.cards.Card;
import game.engine.cells.CardCell;
import game.engine.cells.Cell;
import game.engine.cells.MonsterCell;
import game.engine.exceptions.InvalidMoveException;
import game.engine.monsters.Dasher;
import game.engine.monsters.Monster;
import java.util.ArrayList;
import java.util.Collections;


public class Board {
	private Cell[][] boardCells;
    private static ArrayList<Monster> stationedMonsters;
    private static ArrayList<Card> originalCards;
    public static ArrayList<Card> cards;

    public Board(ArrayList<Card> readCards) {
        boardCells = new Cell[Constants.BOARD_ROWS][Constants.BOARD_COLS];
        stationedMonsters = new ArrayList<Monster>();
        cards = new ArrayList<Card>();
        originalCards = readCards;
        setCardsByRarity();
        reloadCards();
    }

    public Cell[][] getBoardCells() {
        return boardCells;
    }

    public static ArrayList<Monster> getStationedMonsters() {
        return stationedMonsters;
    }

    public static void setStationedMonsters(ArrayList<Monster> stationedMonsters) {
        Board.stationedMonsters = stationedMonsters;
    }

    public static ArrayList<Card> getOriginalCards() {
        return originalCards;
    }

    public static ArrayList<Card> getCards() {
        return cards;
    }

    public static void setCards(ArrayList<Card> cards) {
        Board.cards = cards;
    }

private int[]indexToRowCol(int index){
	int row = index /10;
	int col;
	if(row%2==0){
		col = index %10;
		}else{ col = 9 - (index %10);
}
	return new int[]{row,col};
}
private Cell getCell(int index) {
	int[] rowCol = indexToRowCol(index);
	return boardCells[rowCol[0]][rowCol[1]];
}
private void setCell(int index, Cell cell) {
	int[] rowCol = indexToRowCol(index);
	boardCells[rowCol[0]][rowCol[1]] = cell;
}
public void initializeBoard(ArrayList<Cell> specialCells) {
	
	    
	    for (int i = 0; i < Constants.BOARD_SIZE; i++) {
	        setCell(i, new Cell(""));
	    }

	    int place = 0;

	   
	    for (int j = 1; j < Constants.BOARD_SIZE; j += 2) {
	        setCell(j, specialCells.get(place));
	        place++;
	    }

	    
	    for (int f = 0; f < 5; f++) {
	        setCell(Constants.CONVEYOR_CELL_INDICES[f], specialCells.get(place));
	        
	    }

	    
	    for (int s = 0; s < 5; s++) {
	        setCell(Constants.SOCK_CELL_INDICES[s], specialCells.get(place+1));
	        
	    }

	    
	    for (int c = 0; c < 10; c++) {
	        setCell(Constants.CARD_CELL_INDICES[c], new CardCell(" Card Cell"));
	    }

	    
	    for (int m = 0; m < stationedMonsters.size(); m++) {
	        Monster monster = stationedMonsters.get(m);
	        monster.setPosition(Constants.MONSTER_CELL_INDICES[m]);
	        MonsterCell monsterCell = new MonsterCell(monster.getName(), monster);
	        setCell(Constants.MONSTER_CELL_INDICES[m], monsterCell);
	    }
	}
	

private void setCardsByRarity() {
	ArrayList<Card> rareCards = new ArrayList<>();
	for (int i = 0; i < originalCards.size(); i++) {
		Card card = originalCards.get(i);
		for (int rarity = 0; rarity <card.getRarity(); rarity++) {
			rareCards.add(card);
		}
	}
	originalCards = rareCards;
}
public static void reloadCards() {
	cards = new ArrayList<>(originalCards);
	Collections.shuffle(cards);
}
public static Card drawCard() {
	if (cards.isEmpty()) {
		reloadCards();
	}
	return cards.remove(0);
}
public void moveMonster(Monster currentMonster,int roll, Monster opponentMonster) throws InvalidMoveException {
	
	if(currentMonster.getPosition() + roll ==opponentMonster.getPosition()) {
		currentMonster.move(0);
		throw new InvalidMoveException();
	}
	currentMonster.setPosition(currentMonster.getPosition() + roll);
	Cell currentCell = getCell(currentMonster.getPosition());
	currentCell.onLand(currentMonster, opponentMonster);
	if(currentMonster.isConfused()) {
		currentMonster.decrementConfusion();
		opponentMonster.decrementConfusion();
	}
	updateMonsterPositions(currentMonster,opponentMonster);
}

private void updateMonsterPositions(Monster player, Monster opponent) {
	for (int i=0; i<boardCells.length; i++) {
		for (int j=0; j<boardCells[i].length; j++) {
			boardCells[i][j].setMonster(null);
			
			 
				}
			}
		Cell b=getCell(player.getPosition());
       b.setMonster(player);
       Cell c=getCell(opponent.getPosition());
       c.setMonster(opponent);

	}
	
}
