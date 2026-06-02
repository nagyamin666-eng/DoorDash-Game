package game.engine.cells;
import game.engine.Role;
import game.engine.interfaces.CanisterModifier;
import game.engine.monsters.Monster;
import game.engine.Board;
public class DoorCell extends Cell implements CanisterModifier {
	private final Role role;
	private final int energy;
	private boolean activated;

	public DoorCell(String name, Role role, int energy) {
		super(name);
		this.role = role;
		this.energy = energy;
		this.activated = false;
	}

	public Role getRole() { 
		return role;
		}
	public int getEnergy() {
		return energy;
		}
	public boolean isActivated() {
		return activated;
		}
	public void setActivated(boolean activated) {
		this.activated = activated; 
		}
	public void modifyCanisterEnergy(Monster monster, int canisterValue) {
		if(role == monster.getRole()) {
			monster.setEnergy(monster.getEnergy() + canisterValue);
		}else {
			if(monster.isShielded()) {
				monster.setShielded(false);
				
		}else {
			monster.setEnergy(monster.getEnergy() - canisterValue);
		}
	}
	
	}
	public void onLand(Monster landingMonster, Monster opponentMonster) {
		super.onLand(landingMonster, opponentMonster);
		if(!activated) {
			if(landingMonster.isShielded() && landingMonster.getRole() != role) {
				landingMonster.setShielded(false);
				return;
		}else  { modifyCanisterEnergy(landingMonster, energy) ;
			activated = true;
			for(int i=0;i<Board.getStationedMonsters().size();i++) {
				Monster m = Board.getStationedMonsters().get(i);
				if(m.getRole() == landingMonster.getRole()) {
					modifyCanisterEnergy(m, energy);
				}
				}
			} 
	}
	}
}
