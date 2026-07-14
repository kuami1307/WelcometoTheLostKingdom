package model;

import java.util.HashMap;
import java.util.Map;

public class Room {

    private String name;
    private String description;
    private Map<String, Room> exits;
    private Map<String, Item> items;

    public Room(String name, String description) {
        this.name = name;
        this.description = description;
        this.exits = new HashMap<>();
        this.items = new HashMap<>();
    }

    public void setExit(String direction, Room neighbor) {
        this.exits.put(direction.toLowerCase(), neighbor);
    }

    public Room getExit(String direction) {
        return this.exits.get(direction.toLowerCase());
    }

    public void addItem(Item item) {
        this.items.put(item.getName().toLowerCase(), item);
    }

    public Item removeItem(String itemName) {
        return this.items.remove(itemName.toLowerCase());
    }

    public String getName() {
        return this.name;
    }

    private String getExitString() {
        return "Exits: " + String.join(", ", this.exits.keySet());
    }

    public String getLongDescription() {
        StringBuilder returnString = new StringBuilder("You are in the " + name + " .\n" + description + "\n");
        returnString.append(getExitString()).append("\n");
        returnString.append(getItemString());
        return returnString.toString();
    }

    private String getItemString() {

        if (items.isEmpty()) {
            return "There are no items in this room";
        }
        return "Items in the room: " + String.join(", ", this.items.keySet());
    }

}
