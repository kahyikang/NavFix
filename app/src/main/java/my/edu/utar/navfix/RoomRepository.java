package my.edu.utar.navfix;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * In-memory directory of FICT Block N. Room positions are pixel coordinates on the floor plan
 * images (plan_ground.png 1624x390, plan_first.png 1636x408), so if you replace a plan image,
 * update the matching rectangles.
 * TODO: add lecturer names to the offices (Room.occupant) once the group has them.
 */
public class RoomRepository {

    public static final int[] PLAN_W = {1624, 1636};
    public static final int[] PLAN_H = {390, 408};

    private static final List<Room> ALL = new ArrayList<>();
    private static final Map<String, Integer> ISSUES = new HashMap<>();

    static {
        addGround();
        addFirst();

        // TODO: replace with real counts from the Report an Issue module
    }

    private static void addGround() {
        add(0, "N012", "N012", "Laboratory", Room.Type.LABORATORY, 150f, 42f, 161f, 95f);
        add(0, "N011", "N011", "IPSR Lab", Room.Type.LABORATORY, 314f, 42f, 158f, 95f);
        add(0, "N010", "N010", "Cisco Networking Academy Laboratory", Room.Type.LABORATORY, 516f, 42f, 164f, 95f);
        add(0, "N009", "N009", "Silverlake Lab", Room.Type.LABORATORY, 682f, 42f, 164f, 95f);
        add(0, "N008", "N008", "Microsoft Software Engineering Laboratory", Room.Type.LABORATORY, 909f, 42f, 161f, 95f);
        add(0, "N001", "N001", "Lecture Room 1", Room.Type.LECTURE_ROOM, 29f, 257f, 124f, 97f);
        add(0, "N002", "N002", "Lecture Room 2", Room.Type.LECTURE_ROOM, 157f, 257f, 125f, 97f);
        add(0, "N003", "N003", "Lecture Room 3", Room.Type.LECTURE_ROOM, 285f, 257f, 124f, 97f);
        add(0, "N004", "N004", "Lecture Room 4", Room.Type.LECTURE_ROOM, 516f, 259f, 125f, 95f);
        add(0, "N005", "N005", "Lecture Room 5", Room.Type.LECTURE_ROOM, 644f, 259f, 125f, 95f);
        add(0, "N006", "N006", "Lecture Room 6", Room.Type.LECTURE_ROOM, 772f, 259f, 124f, 95f);
        add(0, "N007", "N007", "Open-Office Style Classroom", Room.Type.LECTURE_ROOM, 899f, 259f, 124f, 95f);
        add(0, "OLIVE-0", "Cafe", "The Olive Place (Cafe)", Room.Type.FACILITY, 345f, 161f, 64f, 72f);
        add(0, "NGT1", "NGT1", "Female WC (NGT 1)", Room.Type.FACILITY, 74f, 42f, 35f, 95f);
        add(0, "NGT2", "NGT2", "Male WC (NGT 2)", Room.Type.FACILITY, 112f, 42f, 35f, 73f);
        add(0, "NGT4", "NGT4", "Male WC (NGT 4)", Room.Type.FACILITY, 849f, 42f, 29f, 73f);
        add(0, "NGT5", "NGT5", "Female WC (NGT 5)", Room.Type.FACILITY, 878f, 42f, 29f, 95f);
        add(0, "NGT7", "NGT7", "Male WC (NGT 7)", Room.Type.FACILITY, 1455f, 214f, 43f, 42f);
        add(0, "NGT6", "NGT6", "Female WC (NGT 6)", Room.Type.FACILITY, 1422f, 258f, 68f, 32f);
        add(0, "NGH2", "NGH2", "AHU Room 2 (NGH 2)", Room.Type.FACILITY, 1108f, 106f, 67f, 31f);
        add(0, "NGH1", "NGH1", "AHU Room 1 (NGH 1)", Room.Type.FACILITY, 1086f, 259f, 67f, 31f);
        add(0, "NGP1", "NGP1", "Pantry 1 (NGP 1)", Room.Type.FACILITY, 1513f, 198f, 32f, 32f);
        add(0, "STAIRS-0A", "Stairs", "Stairs 1", Room.Type.FACILITY, 22f, 40f, 23f, 98f);
        add(0, "STAIRS-0B", "Stairs", "Stairs 2", Room.Type.FACILITY, 463f, 257f, 52f, 97f);
        add(0, "STAIRS-0C", "Stairs", "Stairs 3", Room.Type.FACILITY, 1116f, 170f, 96f, 53f);
        add(0, "STAIRS-0D", "Stairs", "Stairs 4", Room.Type.FACILITY, 1384f, 160f, 98f, 52f);
        add(0, "NG-043", "NG-043", "Office NG-043", Room.Type.OFFICE, 1142.0f, 42f, 33.3f, 31f);
        add(0, "NG-042", "NG-042", "Office NG-042", Room.Type.OFFICE, 1175.3f, 42f, 33.3f, 31f);
        add(0, "NG-041", "NG-041", "Office NG-041", Room.Type.OFFICE, 1208.7f, 42f, 33.3f, 31f);
        add(0, "NG-040", "NG-040", "Office NG-040", Room.Type.OFFICE, 1242.0f, 42f, 33.3f, 31f);
        add(0, "NG-039", "NG-039", "Office NG-039", Room.Type.OFFICE, 1275.3f, 42f, 33.3f, 31f);
        add(0, "NG-038", "NG-038", "Office NG-038", Room.Type.OFFICE, 1308.7f, 42f, 33.3f, 31f);
        add(0, "NG-037", "NG-037", "Office NG-037", Room.Type.OFFICE, 1377.0f, 42f, 33.4f, 31f);
        add(0, "NG-036", "NG-036", "Office NG-036", Room.Type.OFFICE, 1410.4f, 42f, 33.4f, 31f);
        add(0, "NG-035", "NG-035", "Office NG-035", Room.Type.OFFICE, 1443.9f, 42f, 33.4f, 31f);
        add(0, "NG-034", "NG-034", "Office NG-034", Room.Type.OFFICE, 1477.3f, 42f, 33.4f, 31f);
        add(0, "NG-033", "NG-033", "Office NG-033", Room.Type.OFFICE, 1510.7f, 42f, 33.4f, 31f);
        add(0, "NG-032", "NG-032", "Office NG-032", Room.Type.OFFICE, 1544.1f, 42f, 33.4f, 31f);
        add(0, "NG-031", "NG-031", "Office NG-031", Room.Type.OFFICE, 1577.6f, 42f, 33.4f, 31f);
        add(0, "NG-044", "NG-044", "Office NG-044", Room.Type.OFFICE, 1175.0f, 106f, 33.4f, 31f);
        add(0, "NG-045", "NG-045", "Office NG-045", Room.Type.OFFICE, 1208.4f, 106f, 33.4f, 31f);
        add(0, "NG-046", "NG-046", "Office NG-046", Room.Type.OFFICE, 1241.9f, 106f, 33.4f, 31f);
        add(0, "NG-047", "NG-047", "Office NG-047", Room.Type.OFFICE, 1275.3f, 106f, 33.4f, 31f);
        add(0, "NG-048", "NG-048", "Office NG-048", Room.Type.OFFICE, 1308.8f, 106f, 33.4f, 31f);
        add(0, "NG-049", "NG-049", "Office NG-049", Room.Type.OFFICE, 1342.2f, 106f, 33.4f, 31f);
        add(0, "NG-050", "NG-050", "Office NG-050", Room.Type.OFFICE, 1375.7f, 106f, 33.4f, 31f);
        add(0, "NG-051", "NG-051", "Office NG-051", Room.Type.OFFICE, 1409.1f, 106f, 33.4f, 31f);
        add(0, "NG-052", "NG-052", "Office NG-052", Room.Type.OFFICE, 1442.6f, 106f, 33.4f, 31f);
        add(0, "NG-015", "NG-015", "Office NG-015", Room.Type.OFFICE, 1153.0f, 259f, 33.4f, 31f);
        add(0, "NG-016", "NG-016", "Office NG-016", Room.Type.OFFICE, 1186.4f, 259f, 33.4f, 31f);
        add(0, "NG-017", "NG-017", "Office NG-017", Room.Type.OFFICE, 1219.8f, 259f, 33.4f, 31f);
        add(0, "NG-018", "NG-018", "Office NG-018", Room.Type.OFFICE, 1253.1f, 259f, 33.4f, 31f);
        add(0, "NG-019", "NG-019", "Office NG-019", Room.Type.OFFICE, 1286.5f, 259f, 33.4f, 31f);
        add(0, "NG-020", "NG-020", "Office NG-020", Room.Type.OFFICE, 1319.9f, 259f, 33.4f, 31f);
        add(0, "NG-021", "NG-021", "Office NG-021", Room.Type.OFFICE, 1353.2f, 259f, 33.4f, 31f);
        add(0, "NG-022", "NG-022", "Office NG-022", Room.Type.OFFICE, 1386.6f, 259f, 33.4f, 31f);
        add(0, "NG-001", "NG-001", "Office NG-001", Room.Type.OFFICE, 1086.0f, 324f, 33.3f, 31f);
        add(0, "NG-002", "NG-002", "Office NG-002", Room.Type.OFFICE, 1119.3f, 324f, 33.3f, 31f);
        add(0, "NG-003", "NG-003", "Office NG-003", Room.Type.OFFICE, 1152.6f, 324f, 33.3f, 31f);
        add(0, "NG-004", "NG-004", "Office NG-004", Room.Type.OFFICE, 1185.9f, 324f, 33.3f, 31f);
        add(0, "NG-005", "NG-005", "Office NG-005", Room.Type.OFFICE, 1219.1f, 324f, 33.3f, 31f);
        add(0, "NG-006", "NG-006", "Office NG-006", Room.Type.OFFICE, 1252.4f, 324f, 33.3f, 31f);
        add(0, "NG-007", "NG-007", "Office NG-007", Room.Type.OFFICE, 1285.7f, 324f, 33.3f, 31f);
        add(0, "NG-008", "NG-008", "Office NG-008", Room.Type.OFFICE, 1355.0f, 324f, 33.3f, 31f);
        add(0, "NG-009", "NG-009", "Office NG-009", Room.Type.OFFICE, 1388.3f, 324f, 33.3f, 31f);
        add(0, "NG-010", "NG-010", "Office NG-010", Room.Type.OFFICE, 1421.6f, 324f, 33.3f, 31f);
        add(0, "NG-011", "NG-011", "Office NG-011", Room.Type.OFFICE, 1454.9f, 324f, 33.3f, 31f);
        add(0, "NG-012", "NG-012", "Office NG-012", Room.Type.OFFICE, 1488.1f, 324f, 33.3f, 31f);
        add(0, "NG-013", "NG-013", "Office NG-013", Room.Type.OFFICE, 1521.4f, 324f, 33.3f, 31f);
        add(0, "NG-014", "NG-014", "Office NG-014", Room.Type.OFFICE, 1554.7f, 324f, 33.3f, 31f);
        add(0, "NG-028", "NG-028", "Office NG-028", Room.Type.OFFICE, 1579f, 117.0f, 32f, 32.6f);
        add(0, "NG-027", "NG-027", "Office NG-027", Room.Type.OFFICE, 1579f, 149.6f, 32f, 32.6f);
        add(0, "NG-026", "NG-026", "Office NG-026", Room.Type.OFFICE, 1579f, 182.2f, 32f, 32.6f);
        add(0, "NG-025", "NG-025", "Office NG-025", Room.Type.OFFICE, 1579f, 214.8f, 32f, 32.6f);
        add(0, "NG-024", "NG-024", "Office NG-024", Room.Type.OFFICE, 1579f, 247.4f, 32f, 32.6f);
        add(0, "NG-030", "NG-030", "Office NG-030", Room.Type.OFFICE, 1513f, 106.0f, 32f, 32.0f);
        add(0, "NG-029", "NG-029", "Office NG-029", Room.Type.OFFICE, 1513f, 138.0f, 32f, 32.0f);
        add(0, "NG-023", "NG-023", "Office NG-023", Room.Type.OFFICE, 1513f, 231f, 32f, 31f);
    }

    private static void addFirst() {
        add(1, "N112", "N112", "GDEX Technovate Lab", Room.Type.LABORATORY, 154f, 45f, 160f, 95f);
        add(1, "N111", "N111", "IPSR Lab", Room.Type.LABORATORY, 316f, 45f, 159f, 95f);
        add(1, "N110", "N110", "Intel AI Lab", Room.Type.LABORATORY, 519f, 45f, 163f, 95f);
        add(1, "N109", "N109", "Final Year Project Laboratory", Room.Type.LABORATORY, 685f, 45f, 165f, 95f);
        add(1, "N108", "N108", "Huawei Networking Laboratory", Room.Type.LABORATORY, 913f, 45f, 161f, 95f);
        add(1, "N101", "N101", "Lecture Room 1", Room.Type.LECTURE_ROOM, 32f, 260f, 125f, 97f);
        add(1, "N102", "N102", "Lecture Room 2", Room.Type.LECTURE_ROOM, 161f, 260f, 124f, 97f);
        add(1, "N103", "N103", "Lecture Room 3", Room.Type.LECTURE_ROOM, 288f, 260f, 125f, 97f);
        add(1, "N104", "N104", "Lecture Room 4 (IoT and Big Data Laboratory)", Room.Type.LECTURE_ROOM, 519f, 262f, 126f, 95f);
        add(1, "N105", "N105", "Lecture Room 5", Room.Type.LECTURE_ROOM, 648f, 262f, 126f, 95f);
        add(1, "N106", "N106", "Lecture Room 6", Room.Type.LECTURE_ROOM, 774f, 262f, 126f, 95f);
        add(1, "N107", "N107", "Lecture Room 7", Room.Type.LECTURE_ROOM, 903f, 262f, 124f, 95f);
        add(1, "NFT1", "NFT1", "Female WC (NFT 1)", Room.Type.FACILITY, 78f, 45f, 35f, 95f);
        add(1, "NFT2", "NFT2", "Male WC (NFT 2)", Room.Type.FACILITY, 116f, 45f, 35f, 95f);
        add(1, "NFT4", "NFT4", "Male WC (NFT 4)", Room.Type.FACILITY, 852f, 45f, 29f, 72f);
        add(1, "NFT5", "NFT5", "Female WC (NFT 5)", Room.Type.FACILITY, 881f, 45f, 29f, 95f);
        add(1, "NFT7", "NFT7", "Male WC (NFT 7)", Room.Type.FACILITY, 1458f, 216f, 42f, 40f);
        add(1, "NFT6", "NFT6", "Female WC (NFT 6)", Room.Type.FACILITY, 1424f, 262f, 66f, 30f);
        add(1, "NFH2", "NFH2", "AHU Room 2 (NFH 2)", Room.Type.FACILITY, 1125f, 109f, 54f, 31f);
        add(1, "NFH1", "NFH1", "AHU Room 1 (NFH 1)", Room.Type.FACILITY, 1105f, 261f, 52f, 31f);
        add(1, "NF-023", "NF-023", "Meeting Room", Room.Type.FACILITY, 1526f, 43f, 90f, 85f);
        add(1, "NF-022D", "NF-022D", "Office NF-022D", Room.Type.OFFICE, 1527f, 130f, 46f, 30f);
        add(1, "NF-022C", "NF-022C", "Office NF-022C", Room.Type.OFFICE, 1574f, 130f, 42f, 30f);
        add(1, "NF-022", "NF-022", "Faculty General Office", Room.Type.OFFICE, 1527f, 162f, 89f, 163f);
        add(1, "STAIRS-1A", "Stairs", "Stairs 1", Room.Type.FACILITY, 25f, 45f, 52f, 95f);
        add(1, "STAIRS-1B", "Stairs", "Stairs 2", Room.Type.FACILITY, 494f, 262f, 24f, 95f);
        add(1, "STAIRS-1C", "Stairs", "Stairs 3", Room.Type.FACILITY, 1118f, 172f, 98f, 54f);
        add(1, "STAIRS-1D", "Stairs", "Stairs 4", Room.Type.FACILITY, 1386f, 162f, 98f, 52f);
        add(1, "NF-001", "NF-001", "Office NF-001", Room.Type.OFFICE, 1030f, 327f, 32f, 31f);
        add(1, "NF-034", "NF-034", "Office NF-034", Room.Type.OFFICE, 1112.0f, 45f, 33.3f, 31f);
        add(1, "NF-033", "NF-033", "Office NF-033", Room.Type.OFFICE, 1145.3f, 45f, 33.3f, 31f);
        add(1, "NF-032", "NF-032", "Office NF-032", Room.Type.OFFICE, 1178.6f, 45f, 33.3f, 31f);
        add(1, "NF-031", "NF-031", "Office NF-031", Room.Type.OFFICE, 1211.9f, 45f, 33.3f, 31f);
        add(1, "NF-030", "NF-030", "Office NF-030", Room.Type.OFFICE, 1245.1f, 45f, 33.3f, 31f);
        add(1, "NF-029", "NF-029", "Office NF-029", Room.Type.OFFICE, 1278.4f, 45f, 33.3f, 31f);
        add(1, "NF-028", "NF-028", "Office NF-028", Room.Type.OFFICE, 1311.7f, 45f, 33.3f, 31f);
        add(1, "NF-027", "NF-027", "Office NF-027", Room.Type.OFFICE, 1380.0f, 45f, 34.2f, 31f);
        add(1, "NF-026", "NF-026", "Office NF-026", Room.Type.OFFICE, 1414.2f, 45f, 34.2f, 31f);
        add(1, "NF-025", "NF-025", "Office NF-025", Room.Type.OFFICE, 1448.5f, 45f, 34.2f, 31f);
        add(1, "NF-024", "NF-024", "Office NF-024", Room.Type.OFFICE, 1482.8f, 45f, 34.2f, 31f);
        add(1, "NF-035", "NF-035", "Office NF-035", Room.Type.OFFICE, 1179.0f, 109f, 33.4f, 31f);
        add(1, "NF-036", "NF-036", "Office NF-036", Room.Type.OFFICE, 1212.4f, 109f, 33.4f, 31f);
        add(1, "NF-037", "NF-037", "Office NF-037", Room.Type.OFFICE, 1245.9f, 109f, 33.4f, 31f);
        add(1, "NF-038", "NF-038", "Office NF-038", Room.Type.OFFICE, 1279.3f, 109f, 33.4f, 31f);
        add(1, "NF-039", "NF-039", "Office NF-039", Room.Type.OFFICE, 1312.8f, 109f, 33.4f, 31f);
        add(1, "NF-040", "NF-040", "Office NF-040", Room.Type.OFFICE, 1346.2f, 109f, 33.4f, 31f);
        add(1, "NF-041", "NF-041", "Office NF-041", Room.Type.OFFICE, 1379.7f, 109f, 33.4f, 31f);
        add(1, "NF-042", "NF-042", "Office NF-042", Room.Type.OFFICE, 1413.1f, 109f, 33.4f, 31f);
        add(1, "NFP2", "NFP2", "Pantry 2", Room.Type.FACILITY, 1446.6f, 109f, 33.4f, 31f);
        add(1, "NF-014", "NF-014", "Office NF-014", Room.Type.OFFICE, 1157.0f, 261f, 33.4f, 31f);
        add(1, "NF-015", "NF-015", "Office NF-015", Room.Type.OFFICE, 1190.4f, 261f, 33.4f, 31f);
        add(1, "NF-016", "NF-016", "Office NF-016", Room.Type.OFFICE, 1223.8f, 261f, 33.4f, 31f);
        add(1, "NF-017", "NF-017", "Office NF-017", Room.Type.OFFICE, 1257.1f, 261f, 33.4f, 31f);
        add(1, "NF-018", "NF-018", "Office NF-018", Room.Type.OFFICE, 1290.5f, 261f, 33.4f, 31f);
        add(1, "NF-019", "NF-019", "Office NF-019", Room.Type.OFFICE, 1323.9f, 261f, 33.4f, 31f);
        add(1, "NF-020", "NF-020", "Office NF-020", Room.Type.OFFICE, 1357.2f, 261f, 33.4f, 31f);
        add(1, "NF-021", "NF-021", "Office NF-021", Room.Type.OFFICE, 1390.6f, 261f, 33.4f, 31f);
        add(1, "NF-002", "NF-002", "Office NF-002", Room.Type.OFFICE, 1089.0f, 327f, 33.4f, 31f);
        add(1, "NF-003", "NF-003", "Office NF-003", Room.Type.OFFICE, 1122.4f, 327f, 33.4f, 31f);
        add(1, "NF-004", "NF-004", "Office NF-004", Room.Type.OFFICE, 1155.9f, 327f, 33.4f, 31f);
        add(1, "NF-005", "NF-005", "Office NF-005", Room.Type.OFFICE, 1189.3f, 327f, 33.4f, 31f);
        add(1, "NF-006", "NF-006", "Office NF-006", Room.Type.OFFICE, 1222.7f, 327f, 33.4f, 31f);
        add(1, "NF-007", "NF-007", "Office NF-007", Room.Type.OFFICE, 1256.1f, 327f, 33.4f, 31f);
        add(1, "NF-008", "NF-008", "Office NF-008", Room.Type.OFFICE, 1289.6f, 327f, 33.4f, 31f);
        add(1, "NF-009", "NF-009", "Office NF-009", Room.Type.OFFICE, 1357.0f, 327f, 33.4f, 31f);
        add(1, "NF-010", "NF-010", "Office NF-010", Room.Type.OFFICE, 1390.4f, 327f, 33.4f, 31f);
        add(1, "NF-011", "NF-011", "Office NF-011", Room.Type.OFFICE, 1423.9f, 327f, 33.4f, 31f);
        add(1, "NF-012", "NF-012", "Office NF-012", Room.Type.OFFICE, 1457.3f, 327f, 33.4f, 31f);
        add(1, "NF-013", "NF-013", "Office NF-013", Room.Type.OFFICE, 1490.7f, 327f, 33.4f, 31f);
        add(1, "NF-022A", "NF-022A", "Office NF-022A", Room.Type.OFFICE, 1524.1f, 327f, 33.4f, 31f);
        add(1, "NF-022B", "NF-022B", "Office NF-022B", Room.Type.OFFICE, 1557.6f, 327f, 33.4f, 31f);
    }

    private static void add(int floor, String id, String label, String name, Room.Type type,
                            float x, float y, float w, float h) {
        ALL.add(new Room(id, label, name, type, floor, null, x, y, w, h));
    }

    public static List<Room> byFloor(int floor) {
        List<Room> out = new ArrayList<>();
        for (Room r : ALL) if (r.floor == floor) out.add(r);
        return out;
    }

    public static int getIssueCount(String id) {
        Integer n = ISSUES.get(id);
        return n == null ? 0 : n;
    }

    public static void setIssueCounts(java.util.Map<String, Integer> counts) {
        ISSUES.clear();
        ISSUES.putAll(counts);
    }

    /** Matches room code, name or lecturer name (case-insensitive); sorted by floor then code. */
    public static List<Room> search(String query) {
        String q = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
        List<Room> out = new ArrayList<>();
        if (q.isEmpty()) return out;
        for (Room r : ALL) {
            if (r.id.toLowerCase(Locale.ROOT).contains(q)
                    || r.name.toLowerCase(Locale.ROOT).contains(q)
                    || (r.occupant != null && r.occupant.toLowerCase(Locale.ROOT).contains(q))) {
                out.add(r);
            }
        }
        sort(out);
        return out;
    }

    /** Category whose title matches the query (e.g. "lab" -> Laboratory), or null. */
    public static Room.Type matchCategory(String query) {
        String q = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
        if (q.length() < 3) return null;
        for (Room.Type t : Room.Type.values()) {
            if (t.title.toLowerCase(Locale.ROOT).contains(q)) return t;
        }
        return null;
    }

    public static List<Room> byType(Room.Type type) {
        List<Room> out = new ArrayList<>();
        for (Room r : ALL) if (r.type == type) out.add(r);
        sort(out);
        return out;
    }

    private static void sort(List<Room> list) {
        Collections.sort(list, (a, b) -> a.floor != b.floor ? a.floor - b.floor : a.id.compareTo(b.id));
    }
}
