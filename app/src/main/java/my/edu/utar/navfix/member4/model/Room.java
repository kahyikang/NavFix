package my.edu.utar.navfix.member4.model;

public class Room {
    public String roomId;
    public String roomName;
    public String floor;
    public String roomType;

    public Room(String roomId, String roomName, String floor, String roomType) {
        this.roomId = roomId;
        this.roomName = roomName;
        this.floor = floor;
        this.roomType = roomType;
    }
}
