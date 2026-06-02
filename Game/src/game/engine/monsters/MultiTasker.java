package game.engine.monsters;
import game.engine.Role;
public class MultiTasker extends Monster{
private int normalSpeedTurns;
public MultiTasker(String name, String description, Role originalRole, int energy) {
	super(name, description, originalRole, energy);
	this.normalSpeedTurns = 0;
}
public int getNormalSpeedTurns() { 
	return normalSpeedTurns; 
	}
public void setNormalSpeedTurns(int normalSpeedTurns) {
	this.normalSpeedTurns = normalSpeedTurns;
	}
public void executePowerupEffect(Monster opponentMonster) {
	normalSpeedTurns = 2;
}
public void move(int distance) {
	if(normalSpeedTurns==0) {
		setPosition(getPosition() + (distance/2));
	}else {
		normalSpeedTurns--;
		setPosition(getPosition() + distance);
		
	}
}
public void setEnergy(int e) {
	super.setEnergy(e +200);
}
}