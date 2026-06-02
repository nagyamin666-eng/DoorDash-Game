package game.engine.monsters;

import game.engine.Role;

public class Dasher extends Monster {
	private int momentumTurns;
	public Dasher(String name, String description, Role originalRole, int energy) {
		super(name, description, originalRole, energy);
			this.momentumTurns=0;
	}
	
	public int getMomentumTurns()
	{ return momentumTurns; }
	
    public void setMomentumTurns(int momentumTurns){
     this.momentumTurns = momentumTurns; }
    public void executePowerupEffect(Monster opponentMonster) {
    	momentumTurns = 3;
    }
    public void move(int distance) {
    	if(momentumTurns==0) {
    		setPosition(getPosition() + (distance*2));
    	}else {
    		momentumTurns--;
    		setPosition(getPosition() + (distance*3));
			
		}
    }
}

