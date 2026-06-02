package game.engine.monsters;

import game.engine.Role;

public class Dynamo extends Monster {
	
public Dynamo(String name, String description, Role originalRole, int energy) {
		super(name, description, originalRole, energy);
		
	
	
	
	
}
public void executePowerupEffect(Monster opponentMonster) {
	opponentMonster.setFrozen(true);
}
public void setEnergy(int e) {
    int change = e - getEnergy();        
    super.setEnergy(getEnergy() + change * 2);  
}
		
	}

	