package model;

import java.util.HashMap;
import java.util.Map;

public class Player {

    private Room currentRoom;
    private Map<String, Item> inventory;

    public Player(Room startingRoom) {
        this.currentRoom = startingRoom;
        this.inventory = new HashMap<>();
    }

    public Room getCurrentRoom() {
        return currentRoom;
    }

    public void setCurrentRoom(Room currentRoom) {
        this.currentRoom = currentRoom;
    }

    public Map<String, Item> getInventory() {
        return inventory;
    }

    public void addToInventory(Item item) {
        this.inventory.put(item.getName().toLowerCase(), item);
    }

    public Item removeFromInventory(String name) {
        return this.inventory.remove(name.toLowerCase());
    }

    public void showInventory() {
        if (inventory.isEmpty()) {
            System.out.println("There are no items in the inventory.");
        } else {
            System.out.println("You are carrying " + String.join(",", inventory.keySet()));
        }
    }
}
