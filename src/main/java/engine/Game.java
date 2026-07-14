package engine;

import model.Item;
import model.Player;
import model.Room;

import java.io.*;
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;

public class Game {

    private Player player;
    private Map<String, Room> allRooms;
    private static final String SAVE_FILE = "savegame.txt";

    public Game() {
        allRooms = new HashMap<>();
        createRooms();
        // Start the player in the Hall
        player = new Player(allRooms.get("hall"));
    }


    public void createRooms() {
        Room hall = new Room("Hall", "A grand entrance with dusty chandeliers.");
        Room kitchen = new Room("Kitchen", "An old kitchen smelling faintly of copper and old spices.");
        Room library = new Room("Library", "Towering shelves filled with ancient, leather-bound books.");
        Room dungeon = new Room("Dungeon", "A cold, damp room. You hear water dripping nearby.");

        hall.addItem(new Item("Key", "A rusty iron key. Looks like it belongs to an old lock."));
        kitchen.addItem(new Item("Knife", "A sharp, silver kitchen knife."));
        library.addItem(new Item("Book", "A dusty book titled 'The History of Java'."));

        hall.setExit("north", library);
        hall.setExit("east", kitchen);

        library.setExit("south", hall);
        library.setExit("east", dungeon);

        kitchen.setExit("west", hall);

        dungeon.setExit("west", library);

        allRooms.put("hall", hall);
        allRooms.put("library", library);
        allRooms.put("kitchen", kitchen);
        allRooms.put("dungeon", dungeon);
    }

    public void play() {
        Scanner scanner = new Scanner(System.in);
        System.out.println("Welcome to the Text Adventure Game!");
        System.out.println("Type 'help' to see available commands.");
        System.out.println();
        System.out.println(player.getCurrentRoom().getLongDescription());

        boolean finished = false;

        while (!finished) {
            System.out.print("\n> ");
            String input = scanner.nextLine().trim().toLowerCase();
            String[] words = input.split(" ", 2);
            String command = words[0];
            String argument = words.length > 1 ? words[1] : "";

            switch (command) {
                case "help":
                    printHelp();
                    break;
                case "go":
                    goRoom(argument);
                    break;
                case "look":
                    System.out.println(player.getCurrentRoom().getLongDescription());
                    break;
                case "take":
                    takeItem(argument);
                    break;
                case "drop":
                    dropItem(argument);
                    break;
                case "inventory":
                    player.showInventory();
                    break;
                case "save":
                    saveGame();
                    break;
                case "load":
                    loadGame();
                    break;
                case "quit":
                    finished = true;
                    System.out.println("Thank you for playing!");
                    break;
                default:
                    System.out.println("I don't understand that command.");
            }

        }
        scanner.close();
    }

    private void printHelp() {
        System.out.println("Your valid commands are: go [direction], look, take [item], drop [item], inventory, save, load, quit");
    }

    private void goRoom(String direction) {
        if (direction.isEmpty()) {
            System.out.println("Go where? (e.g., 'go north')");
            return;
        }

        Room nextRoom = player.getCurrentRoom().getExit(direction);
        if (nextRoom == null) {
            System.out.println("You can't go that way!");
        } else {
            player.setCurrentRoom(nextRoom);
            System.out.println(player.getCurrentRoom().getLongDescription());
        }
    }

    private void takeItem(String itemName) {
        if (itemName.isEmpty()) {
            System.out.println("Take what?");
            return;
        }

        Item item = player.getCurrentRoom().removeItem(itemName);
        if (item != null) {
            player.addToInventory(item);
            System.out.println("You picked up the " + item.getName() + ".");
        } else {
            System.out.println("That item isn't in this room.");
        }
    }

    private void dropItem(String itemName) {
        if (itemName.isEmpty()) {
            System.out.println("Drop what?");
            return;
        }

        Item item = player.removeFromInventory(itemName);
        if (item != null) {
            player.getCurrentRoom().addItem(item);
            System.out.println("You dropped the " + item.getName() + ".");
        } else {
            System.out.println("You aren't carrying that item.");
        }
    }

    private void saveGame() {
        try (PrintWriter writer = new PrintWriter(new FileWriter(SAVE_FILE))) {
            // 1. Save current room name
            writer.println(player.getCurrentRoom().getName().toLowerCase());

            // 2. Save items in inventory
            for (Item item : player.getInventory().values()) {
                writer.println("inventory:" + item.getName() + ":" + item.getDescription());
            }
            System.out.println("Game progress saved successfully.");
        } catch (IOException e) {
            System.out.println("Error saving the game: " + e.getMessage());
        }
    }

    private void loadGame() {
        File file = new File(SAVE_FILE);
        if (!file.exists()) {
            System.out.println("No saved game found.");
            return;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String roomName = reader.readLine();
            Room savedRoom = allRooms.get(roomName);

            if (savedRoom != null) {
                player.setCurrentRoom(savedRoom);
                player.getInventory().clear(); // Clear current inventory to override with saved data

                String line;
                while ((line = reader.readLine()) != null) {
                    if (line.startsWith("inventory:")) {
                        String[] parts = line.split(":", 3);
                        if (parts.length == 3) {
                            Item item = new Item(parts[1], parts[2]);
                            player.addToInventory(item);
                        }
                    }
                }
                System.out.println("Game loaded successfully!");
                System.out.println(player.getCurrentRoom().getLongDescription());
            } else {
                System.out.println("Save file corruption detected. Could not determine room state.");
            }
        } catch (IOException e) {
            System.out.println("Error loading the game: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        Game game = new Game();
        game.play();
    }
}
