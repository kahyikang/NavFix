package my.edu.utar.navfix.data;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "reports")
public class Report {
    @PrimaryKey(autoGenerate = true)
    public int id;

    public String roomCode;
    public String roomName;
    public String facilityId;
    public String facilityLabel;
    public String issueType;
    public String description;
    public String photoPath;   // file path inside the app's storage, may be null
    public String status;      // "DRAFT" or "SUBMITTED"
    public long createdAt;
}