package game.engine.cells;

import game.engine.monsters.Monster;

public class Cell {
    private final String name; 
    private Monster monster; 

    public Cell(String name) {
    	super();
        this.name = name; 
        this.monster = null; 
    }

    public String getName() { 
    	return name;
    	}
    public Monster getMonster() {
    	return monster;
    	}
    public void setMonster(Monster monster) {
    	this.monster = monster;
    	}
    public boolean isOccupied() {
    	if (monster != null) {
    		return true;
    	}else {
			return false;
		}
    }
    public void onLand(Monster landingMonster, Monster opponentMonster) {
	monster = landingMonster;
		}
	}
