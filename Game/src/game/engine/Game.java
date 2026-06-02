package game.engine;
import game.engine.cards.Card;
import game.engine.cells.Cell;
import game.engine.dataloader.DataLoader;
import game.engine.exceptions.InvalidMoveException;
import game.engine.exceptions.OutOfEnergyException;
import game.engine.monsters.Monster;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Random;

public class Game {

    private Board board;
    private ArrayList<Monster> allMonsters;
    private Monster player;
    private Monster opponent;
    private Monster current;

    public Game(Role playerRole) throws IOException {
        ArrayList<Card> loadedCards = DataLoader.readCards();
        board = new Board(loadedCards);
        allMonsters = DataLoader.readMonsters();
        player = selectRandomMonsterByRole(playerRole);
        Role opponentRole = (playerRole == Role.SCARER) ? Role.LAUGHER : Role.SCARER;
        opponent = selectRandomMonsterByRole(opponentRole);
        current = player;
        allMonsters.remove(player);
        allMonsters.remove(opponent);
        Board.setStationedMonsters(allMonsters);
        ArrayList<Cell> cells = DataLoader.readCells();
        board.initializeBoard(cells);
    }

  
    	private Monster selectRandomMonsterByRole(Role role) {
    		Collections.shuffle(allMonsters);
    	    return allMonsters.stream()
    	    		.filter(m -> m.getRole() == role)
    	    		.findFirst()
    	    		.orElse(null);
		}
        
    
        
     
    
    

    public Board getBoard() {
        return board;
    }

    public ArrayList<Monster> getAllMonsters() {
        return allMonsters;
    }

    public Monster getPlayer() {
        return player;
    }

    public Monster getOpponent() {
        return opponent;
    }

    public Monster getCurrent() {
        return current;
    }

    public void setCurrent(Monster current) {
        this.current = current;
    }
    private Monster getCurrentOpponent() {
    	if (current == player) {
			return opponent;
		} else {
			return player;
		}
    }
    private int rollDice() {
    	return (int) (Math.random() * 6) + 1;
    }
    public void usePowerup() throws OutOfEnergyException {
    	if(current.getEnergy() < Constants.POWERUP_COST) {
			throw new OutOfEnergyException();
    	}
			current.executePowerupEffect(getCurrentOpponent());
			current.alterEnergy(-Constants.POWERUP_COST);
		}
    	
    
    public void playTurn()throws InvalidMoveException{
    	if(current.isFrozen()) {
    					current.setFrozen(false);
    					switchTurn();
    	}
    	else {
			int roll = rollDice();
			board.moveMonster(current, roll, getCurrentOpponent());
			switchTurn();
		}
	}
	private void switchTurn() {
		if(current == player) {
			current = opponent;
			}else {
				current = player;
		}
    }
	private boolean checkWinCondition(Monster monster) {
		if(monster.getPosition() >= Constants.WINNING_POSITION && monster.getEnergy() >= Constants.WINNING_ENERGY) {
			return true;
		}
		return false;
	}
	public Monster getWinner() {
		if(checkWinCondition(player)) {
			return player;
		}
		if(checkWinCondition(opponent)) {
			return opponent;
		}
		return null;
	}
}
