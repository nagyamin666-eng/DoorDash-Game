package game.engine.dataloader;
import game.engine.Role;
import game.engine.cards.*;
import game.engine.cells.*;
import game.engine.monsters.*;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;

public class DataLoader {
	private static final String CARDS_FILE_NAME = "cards.csv";
    private static final String CELLS_FILE_NAME = "cells.csv";
    private static final String MONSTERS_FILE_NAME = "monsters.csv";
    public static ArrayList<Card> readCards() throws IOException {
        ArrayList<Card> cards = new ArrayList<>();
        BufferedReader br = new BufferedReader(new FileReader(CARDS_FILE_NAME));
        String line;
        while ((line = br.readLine()) != null) {
            if (line.trim().isEmpty()) continue;
            String[] parts = line.split(",");
            String cardType = parts[0].trim();
            String name = parts[1].trim();
            String description = parts[2].trim();
            int rarity = Integer.parseInt(parts[3].trim());

            switch (cardType) {
                case "SWAPPER":
                    cards.add(new SwapperCard(name, description, rarity));
                    break;
                case "SHIELD":
                    cards.add(new ShieldCard(name, description, rarity));
                    break;
                case "ENERGYSTEAL":
                    int energy = Integer.parseInt(parts[4].trim());
                    cards.add(new EnergyStealCard(name, description, rarity, energy));
                    break;
                case "STARTOVER":
                    boolean lucky = Boolean.parseBoolean(parts[4].trim());
                    cards.add(new StartOverCard(name, description, rarity, lucky));
                    break;
                case "CONFUSION":
                    int duration = Integer.parseInt(parts[4].trim());
                    cards.add(new ConfusionCard(name, description, rarity, duration));
                    break;
            }
        }
        br.close();
        return cards;
    }
    public static ArrayList<Cell> readCells() throws IOException {
        ArrayList<Cell> cells = new ArrayList<>();
        BufferedReader br = new BufferedReader(new FileReader(CELLS_FILE_NAME));
        String line;
        while ((line = br.readLine()) != null) {
            if (line.trim().isEmpty()) continue;
            String[] parts = line.split(",");

            if (parts.length == 3) {
                String name = parts[0].trim();
                Role role = Role.valueOf(parts[1].trim());
                int energy = Integer.parseInt(parts[2].trim());
                cells.add(new DoorCell(name, role, energy));

            } else if (parts.length == 2) {                
                String name = parts[0].trim();
                int effect = Integer.parseInt(parts[1].trim());
                if (effect >= 0) {
                    cells.add(new ConveyorBelt(name, effect));
                } else {
                    cells.add(new ContaminationSock(name, effect));
                }
            }
        }
        br.close();
        return cells;
    }
    public static ArrayList<Monster> readMonsters() throws IOException {
        ArrayList<Monster> monsters = new ArrayList<>();
        BufferedReader br = new BufferedReader(new FileReader(MONSTERS_FILE_NAME));
        String line;
        while ((line = br.readLine()) != null) {            
            String[] parts = line.split(",");
            String monsterType = parts[0].trim();
            String name = parts[1].trim();
            String description = parts[2].trim();
            Role role = Role.valueOf(parts[3].trim());
            int energy = Integer.parseInt(parts[4].trim());

            switch (monsterType) {
                case "DASHER":
                    monsters.add(new Dasher(name, description, role, energy));
                    break;
                case "DYNAMO":
                    monsters.add(new Dynamo(name, description, role, energy));
                    break;
                case "MULTITASKER":
                    monsters.add(new MultiTasker(name, description, role, energy));
                    break;
                case "SCHEMER":
                    monsters.add(new Schemer(name, description, role, energy));
                    break;
            }
        }
        br.close();
        return monsters;
    }
}
