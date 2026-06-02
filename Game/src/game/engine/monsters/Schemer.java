package game.engine.monsters;
import game.engine.Constants;
import game.engine.Role;
import game.engine.Board;
import java.util.ArrayList;

public class Schemer extends Monster{
	public Schemer(String name, String description, Role originalRole, int energy){
		super(name, description, originalRole, energy);
	}
	private int stealEnergyFrom(Monster target) {
		int value;
		if (target.getEnergy() < Constants.SCHEMER_STEAL) {
			value = target.getEnergy();
		} else {
			value = Constants.SCHEMER_STEAL;
		}
		target.setEnergy(target.getEnergy() - value);
		return value;
	}
	
	public void executePowerupEffect(Monster opponentMonster) {
		int total = stealEnergyFrom(opponentMonster);
		
		ArrayList<Monster> t = Board.getStationedMonsters();
		for (int i = 0; i < t.size(); i++) {
			total += stealEnergyFrom(t.get(i));
		}
		
		setEnergy(getEnergy() + total);
	}
	public void setEnergy(int e) {
		super.setEnergy(e + 10);
	}
}