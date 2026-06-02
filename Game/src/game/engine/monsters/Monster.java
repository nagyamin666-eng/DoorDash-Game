package game.engine.monsters;
import game.engine.*;
public abstract class Monster implements Comparable <Monster>{
	private final String name;
	private final String description;
	private Role role;
	private Role originalRole;
	private int energy;
	private int position;
	private boolean frozen;
	private boolean shielded; 
	private int confusionTurns;

	public Monster(String name, String description, Role originalRole, int energy) {
		this.name= name;
		this.description= description;
		this.role= originalRole;
		this.originalRole= originalRole;
		this.energy= energy;
		this.position=0;
		this.frozen=false;
		this.shielded= false;
		this.confusionTurns=0;
	}
	
	public int compareTo(Monster o) {
		return this.position - o.position;
	}
	public String getName(){
		return name;
	}
	public String getDescription() {
		return description;
	}
	public Role getRole() {
		return role;
	}
	public void setRole(Role r) {
		this.role= r;
	}
	public Role getOriginalRole() {
		return originalRole;
	}
	public int getEnergy() {
		return energy;
	}
	public void setEnergy(int e) {
		if(e < 0){
            e = 0;
        }
        this.energy = e;
	}
	public int getPosition() {
		return position;
	}
	public void setPosition(int p) {
		  this.position = p%100;
	}
	
	public boolean isFrozen() {
		return frozen;
	}
	public void setFrozen(boolean frozen) {
		this.frozen = frozen;
	}
	public void setShielded(boolean shielded) {
		this.shielded = shielded;
	}
	public boolean isShielded() {
		return shielded;
	}
	

	public int getConfusionTurns() {
		return confusionTurns;
	}
	public void setConfusionTurns(int c) {
		this.confusionTurns= c;
	}
	public abstract void executePowerupEffect(Monster opponentMonster);
	
	public boolean isConfused() {
		if(confusionTurns != 0) {
			return true;
		}else {
			return false;
		}
	}
	public void move(int distance) {
		setPosition(position + distance);
		}
public final void alterEnergy(int e) {
	if(shielded && e < 0) {
		shielded=false;
}else {
	setEnergy(energy + e);
}
	}
public void decrementConfusion() {
	if(confusionTurns > 0) {
		confusionTurns--;
	if(confusionTurns == 0) {
		role= originalRole;
	}
	}
}
}
