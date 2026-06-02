package game.engine.cards;

import game.engine.interfaces.CanisterModifier;
import game.engine.monsters.Monster;

public class EnergyStealCard extends Card implements CanisterModifier {
	
	private final int energy;
	
	public EnergyStealCard(String name, String description, int rarity, int energy) {
		super(name, description, rarity, true);
		this.energy = energy;
	}
	
	public int getEnergy() {
		return energy;
	}
	
	public void modifyCanisterEnergy(Monster monster, int canisterValue) {
		if (canisterValue >= 0 || !monster.isShielded()) {
			monster.setEnergy(monster.getEnergy() + canisterValue);
		} else {
			monster.setShielded(false);
		}
	}
	public  void performAction(Monster player, Monster opponent) {
		 
		    if(opponent.isShielded()) {
		        opponent.setShielded(false);
		    } else {
		        int amount;
		        if(opponent.getEnergy() > energy) {
		            amount = energy;
		        } else {
		            amount = opponent.getEnergy();
		        }
		        modifyCanisterEnergy(player, amount);
		        modifyCanisterEnergy(opponent, -amount);
		    }
		}


		
		
		
	}
