package game.engine.cells;

import game.engine.monsters.Monster;

public class MonsterCell extends Cell {
	
	private final Monster cellMonster;

	public MonsterCell(String name, Monster cellMonster) {
        super(name); 
        this.cellMonster = cellMonster; 
    }

    public Monster getCellMonster() { 
    	return cellMonster;
    }
    
    public void onLand(Monster landingMonster, Monster opponentMonster) {
    	super.onLand(landingMonster, opponentMonster);
    	if(cellMonster.getRole() == landingMonster.getRole()) {
			landingMonster.executePowerupEffect(opponentMonster);
    	} else if (landingMonster.getEnergy() > cellMonster.getEnergy()) {
    		if(landingMonster.isShielded()) {
    			cellMonster.setEnergy(landingMonster.getEnergy());
    			landingMonster.setShielded(false);
    		} else {
    			int temp = landingMonster.getEnergy();
    			landingMonster.setEnergy(cellMonster.getEnergy());
    			cellMonster.setEnergy(temp);
    		}
    	}
    }
}