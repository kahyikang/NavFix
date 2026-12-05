package my.edu.utar.navfix.data;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface ReportDao {
    @Insert
    long insert(Report report);

    @Update
    void update(Report report);

    @Query("SELECT * FROM reports WHERE facilityId = :facilityId AND status = 'DRAFT' LIMIT 1")
    Report findDraft(String facilityId);

    @Query("SELECT DISTINCT facilityId FROM reports WHERE status = 'SUBMITTED'")
    List<String> submittedFacilityIds();
}