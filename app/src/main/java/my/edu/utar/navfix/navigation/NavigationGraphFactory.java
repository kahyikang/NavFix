package my.edu.utar.navfix.navigation;

import java.util.Locale;

public class NavigationGraphFactory {

    public static NavigationGraph createGraph() {

        NavigationGraph graph = new NavigationGraph();

        // GROUND FLOOR LOCATIONS
        addRange(graph, "N", 1, 12, 0);
        addRange(graph, "NG", 1, 52, 0);

        addLocation(graph, "CAFE", "Cafe", 0);

        addLocation(graph, "NGT1", "Female WC", 0);
        addLocation(graph, "NGT2", "Male WC", 0);
        addLocation(graph, "NGT3", "WC", 0);
        addLocation(graph, "NGT4", "Male WC", 0);
        addLocation(graph, "NGT5", "Female WC", 0);
        addLocation(graph, "NGT6", "Female WC", 0);
        addLocation(graph, "NGT7", "Male WC", 0);

        // FIRST FLOOR CLASSROOMS
        addRange(graph, "N", 101, 112, 1);

        // FIRST FLOOR OFFICES
        addRange(graph, "NF", 1, 21, 1);

        addLocation(graph, "NF022", "Faculty General Office", 1);
        addLocation(graph, "NF022A", "Office NF022A", 1);
        addLocation(graph, "NF022B", "Office NF022B", 1);
        addLocation(graph, "NF022C", "Office NF022C", 1);
        addLocation(graph, "NF022D", "Office NF022D", 1);
        addLocation(graph, "NF023", "Meeting Room", 1);

        addRange(graph, "NF", 24, 42, 1);

        addLocation(graph, "NFP1", "Pantry 1", 1);

        // FIRST FLOOR TOILETS
        addLocation(graph, "NFT1", "Female WC", 1);
        addLocation(graph, "NFT2", "Male WC", 1);
        addLocation(graph, "NFT3", "WC", 1);
        addLocation(graph, "NFT4", "Male WC", 1);
        addLocation(graph, "NFT5", "Female WC", 1);
        addLocation(graph, "NFT6", "Female WC", 1);
        addLocation(graph, "NFT7", "Male WC", 1);

        // GROUND FLOOR CORRIDORS
        addGroundFloorClassroomCorridor(graph);
        addGroundFloorLaboratoryCorridor(graph);
        addGroundFloorOfficeCorridors(graph);
        addLocation(graph, "G_WEST_LANDING", "West stair landing", 0);
        addLocation(graph, "G_TOILET_JUNCTION", "Toilet corridor", 0);
        connectRoom(graph, "G_LAB_COR_004", "G_TOILET_JUNCTION");
        connectRoom(graph, "G_TOILET_JUNCTION", "G_LAB_COR_005");
        connectRoom(graph, "NGT1", "G_WEST_LANDING");
        connectRoom(graph, "NGT2", "G_WEST_LANDING");
        connectRoom(graph, "NGT3", "G_TOILET_JUNCTION");
        connectRoom(graph, "NGT4", "G_TOILET_JUNCTION");
        connectRoom(graph, "NGT5", "G_TOILET_JUNCTION");
        connectRoom(graph, "NGT6", "G_OFFICE_EAST");
        connectRoom(graph, "NGT7", "G_OFFICE_EAST");

        // FIRST FLOOR CORRIDORS
        addFirstFloorClassroomCorridor(graph);
        addFirstFloorLaboratoryCorridor(graph);
        addFirstFloorOfficeCorridors(graph);

        addLocation(graph, "F_WEST_BRIDGE", "West bridge", 1);
        addLocation(graph, "F_WEST_LANDING", "West bridge landing", 1);
        addLocation(graph, "F_EAST_LANDING", "East lab landing", 1);
        addLocation(graph, "F_EAST_BRIDGE", "East bridge", 1);
        addLocation(graph, "F_EAST_CLASS", "East classroom junction", 1);
        addLocation(graph, "F_OFFICE_LOWER_EAST", "Lower office junction", 1);
        addLocation(graph, "F_OFFICE_TOP_EAST", "Upper office junction", 1);
        connectRoom(graph, "F_CLASS_COR_003", "F_WEST_BRIDGE");
        connectRoom(graph, "F_WEST_BRIDGE", "F_WEST_LANDING");
        connectRoom(graph, "F_WEST_LANDING", "F_LAB_COR_002");
        connectRoom(graph, "F_WEST_LANDING", "F_LAB_COR_003");
        connectRoom(graph, "F_WEST_BRIDGE", "F_CLASS_COR_004");
        connectRoom(graph, "F_LAB_COR_005", "F_EAST_LANDING");
        connectRoom(graph, "F_EAST_LANDING", "F_EAST_BRIDGE");
        connectRoom(graph, "F_EAST_BRIDGE", "F_EAST_CLASS");
        connectRoom(graph, "F_EAST_CLASS", "F_CLASS_COR_007");
        connectRoom(graph, "F_EAST_CLASS", "F_OFFICE_COR_2");
        connectRoom(graph, "F_OFFICE_COR_2", "F_OFFICE_COR_1");
        connectRoom(graph, "F_OFFICE_COR_1", "F_OFFICE_LOWER_EAST");
        connectRoom(graph, "F_OFFICE_COR_2", "F_OFFICE_LOWER_EAST");
        connectRoom(graph, "F_OFFICE_LOWER_EAST", "F_OFFICE_COR_3");
        connectRoom(graph, "F_OFFICE_COR_3", "F_OFFICE_TOP_EAST");
        connectRoom(graph, "F_OFFICE_TOP_EAST", "F_OFFICE_COR_5");
        connectRoom(graph, "F_OFFICE_COR_5", "F_OFFICE_COR_4");

        // FLOOR CONNECTIONS
        addFloorConnections(graph);

        return graph;
    }

    // =================================
    // ADD LOCATION RANGE
    // =================================

    private static void addRange(
            NavigationGraph graph,
            String prefix,
            int start,
            int end,
            int floor) {

        for (int i = start; i <= end; i++) {
            String id = prefix + String.format(Locale.ROOT, "%03d", i);
            addLocation(graph, id, id, floor);
        }
    }

    // =================================
    // ADD ONE LOCATION
    // =================================

    private static void addLocation(
            NavigationGraph graph,
            String id,
            String name,
            int floor) {

        float[] position = getCoordinates(id, floor);

        NavigationNode node = new NavigationNode(
                id,
                name,
                floor,
                position[0],
                position[1]
        );

        graph.addNode(node);
    }

    // =================================
    // MAP COORDINATES
    // Original map size: 1542 x 385
    // =================================

    private static float[] getCoordinates(String id, int floor) {

        if (floor == 0) {

            switch (id) {

                // CLASSROOMS
                case "N001": return new float[]{76, 215};
                case "N002": return new float[]{198, 215};
                case "N003": return new float[]{321, 215};
                case "N004": return new float[]{545, 215};
                case "N005": return new float[]{666, 215};
                case "N006": return new float[]{788, 215};
                case "N007": return new float[]{910, 215};

                // LABORATORIES
                case "N008": return new float[]{941, 103};
                case "N009": return new float[]{701, 103};
                case "N010": return new float[]{576, 103};
                case "N011": return new float[]{364, 103};
                case "N012": return new float[]{196, 103};

                // CLASSROOM CORRIDORS
                case "G_COR_001": return new float[]{76, 205};
                case "G_COR_002": return new float[]{198, 205};
                case "G_COR_003": return new float[]{321, 205};
                case "G_COR_004": return new float[]{545, 205};
                case "G_COR_005": return new float[]{666, 205};
                case "G_COR_006": return new float[]{788, 205};
                case "G_COR_007": return new float[]{910, 205};

                // LABORATORY CORRIDORS
                case "G_LAB_COR_001": return new float[]{196, 113};
                case "G_LAB_COR_002": return new float[]{364, 113};
                case "G_LAB_COR_003": return new float[]{576, 113};
                case "G_LAB_COR_004": return new float[]{701, 113};
                case "G_LAB_COR_005": return new float[]{941, 113};

                // MAIN CORRIDORS
                case "G_CAFE_COR": return new float[]{365, 205};
                case "CAFE": return new float[]{365, 195};
                case "G_MAIN_WEST": return new float[]{455, 205};
                case "G_WEST_LANDING": return new float[]{24, 113};
                case "G_WEST_CLASS": return new float[]{24, 205};
                case "G_TOILET_JUNCTION": return new float[]{830, 113};
                case "G_MAIN_CENTRE": return new float[]{1020, 205};
                case "G_EAST_LANDING": return new float[]{1020, 113};

                // SLOPE
                case "G_SLOPE_ENTRY": return new float[]{455, 173};
                case "G_SLOPE": return new float[]{595, 172};

                // STAIRCASES
                case "G_STAIR_1": return new float[]{20, 55};
                case "G_STAIR_2": return new float[]{455, 216};
                case "G_STAIR_3": return new float[]{1100, 155};
                case "G_STAIR_4": return new float[]{1340, 155};

                // OFFICE CORRIDORS
                case "G_OFFICE_COR_1": return new float[]{1150, 270};
                case "G_OFFICE_COR_2": return new float[]{1200, 232};
                case "G_OFFICE_COR_3": return new float[]{1470, 190};
                case "G_OFFICE_COR_4": return new float[]{1250, 85};
                case "G_OFFICE_WEST": return new float[]{1120, 250};
                case "G_OFFICE_EAST": return new float[]{1390, 220};

                // TOILETS
                case "NGT1": return new float[]{70, 110};
                case "NGT2": return new float[]{112, 110};
                case "NGT3": return new float[]{811, 103};
                case "NGT4": return new float[]{825, 101};
                case "NGT5": return new float[]{862, 110};
                case "NGT6": return new float[]{1380, 232};
                case "NGT7": return new float[]{1380, 185};
            }

            if (id.startsWith("NG")) {
                return getGroundOfficeCoordinates(id);
            }
        }

        if (floor == 1) {

            switch (id) {

                // CLASSROOMS
                case "N101": return new float[]{76, 215};
                case "N102": return new float[]{198, 215};
                case "N103": return new float[]{321, 215};
                case "N104": return new float[]{545, 215};
                case "N105": return new float[]{666, 215};
                case "N106": return new float[]{788, 215};
                case "N107": return new float[]{910, 215};

                // LABORATORIES
                case "N108": return new float[]{941, 103};
                case "N109": return new float[]{701, 103};
                case "N110": return new float[]{576, 103};
                case "N111": return new float[]{364, 103};
                case "N112": return new float[]{196, 103};

                // CLASSROOM CORRIDORS
                case "F_CLASS_COR_001": return new float[]{76, 205};
                case "F_CLASS_COR_002": return new float[]{198, 205};
                case "F_CLASS_COR_003": return new float[]{321, 205};
                case "F_CLASS_COR_004": return new float[]{545, 205};
                case "F_CLASS_COR_005": return new float[]{666, 205};
                case "F_CLASS_COR_006": return new float[]{788, 205};
                case "F_CLASS_COR_007": return new float[]{910, 205};

                // LABORATORY CORRIDORS
                case "F_LAB_COR_001": return new float[]{196, 113};
                case "F_LAB_COR_002": return new float[]{364, 113};
                case "F_LAB_COR_003": return new float[]{576, 113};
                case "F_LAB_COR_004": return new float[]{701, 113};
                case "F_LAB_COR_005": return new float[]{941, 113};

                // SLOPE ROUTE
                case "F_WEST_BRIDGE": return new float[]{451, 205};
                case "F_WEST_LANDING": return new float[]{451, 113};
                case "F_EAST_LANDING": return new float[]{1020, 113};
                case "F_EAST_BRIDGE": return new float[]{1020, 201};
                case "F_EAST_CLASS": return new float[]{1020, 207};
                case "F_OFFICE_LOWER_EAST": return new float[]{1440, 264};
                case "F_OFFICE_TOP_EAST": return new float[]{1428, 57};
                case "F_SLOPE_BRIDGE": return new float[]{451, 173};
                case "F_WEST_STAIR_LANDING": return new float[]{35, 113};
                case "F_TOILET_JUNCTION": return new float[]{830, 113};

                case "F_SLOPE": return new float[]{595, 172};
                case "F_SLOPE_PATH_1": return new float[]{680, 172};
                case "F_SLOPE_PATH_2": return new float[]{720, 172};
                case "F_SLOPE_EXIT": return new float[]{790, 195};

                // STAIRCASES
                case "F_STAIR_1": return new float[]{20, 55};
                case "F_STAIR_2": return new float[]{469, 217};
                case "F_STAIR_3": return new float[]{1100, 155};
                case "F_STAIR_4": return new float[]{1340, 155};

                // OFFICE CORRIDORS
                case "F_OFFICE_COR_1": return new float[]{1150, 270};
                case "F_OFFICE_COR_2": return new float[]{1200, 232};
                case "F_OFFICE_COR_3": return new float[]{1470, 190};
                case "F_OFFICE_COR_4": return new float[]{1150, 65};
                case "F_OFFICE_COR_5": return new float[]{1250, 85};

                // SPECIAL OFFICES
                case "NF001": return new float[]{987, 296};
                case "NF022": return new float[]{1490, 220};
                case "NF022A": return new float[]{1470, 105};
                case "NF022B": return new float[]{1510, 105};
                case "NF022C": return new float[]{1510, 125};
                case "NF022D": return new float[]{1470, 125};
                case "NF023": return new float[]{1490, 55};
                case "NFP1": return new float[]{1380, 85};

                // TOILETS
                case "NFT1": return new float[]{70, 110};
                case "NFT2": return new float[]{112, 110};
                case "NFT3": return new float[]{811, 103};
                case "NFT4": return new float[]{825, 101};
                case "NFT5": return new float[]{862, 110};
                case "NFT6": return new float[]{1380, 232};
                case "NFT7": return new float[]{1380, 185};
            }

            if (id.startsWith("NF")) {
                return getFirstFloorOfficeCoordinates(id);
            }
        }

        return new float[]{0, 0};
    }

    // =================================
    // GROUND FLOOR OFFICE COORDINATES
    // =================================

    private static float[] getGroundOfficeCoordinates(String id) {

        int number = Integer.parseInt(id.substring(2));

        if (number >= 1 && number <= 7) {
            return new float[]{1055 + (number - 1) * 32, 279};
        }

        if (number >= 8 && number <= 14) {
            return new float[]{1317 + (number - 8) * 32, 279};
        }

        if (number >= 15 && number <= 22) {
            return new float[]{1095 + (number - 15) * 32, 232};
        }

        if (number == 23) {
            return new float[]{1417, 205};
        }

        if (number >= 24 && number <= 27) {
            return new float[]{1498, 225 - (number - 24) * 35};
        }

        if (number >= 28 && number <= 30) {
            return new float[]{1453, 100 + (number - 28) * 35};
        }

        if (number >= 31 && number <= 37) {
            return new float[]{1510 - (number - 31) * 32, 20};
        }

        if (number >= 38 && number <= 43) {
            return new float[]{1270 - (number - 38) * 32, 20};
        }

        if (number >= 44 && number <= 52) {
            return new float[]{1115 + (number - 44) * 32, 85};
        }

        return new float[]{0, 0};
    }

    // =================================
    // FIRST FLOOR OFFICE COORDINATES
    // =================================

    private static float[] getFirstFloorOfficeCoordinates(String id) {

        int number = Integer.parseInt(id.substring(2));

        if (number >= 2 && number <= 8) {
            return new float[]{1040 + (number - 2) * 32, 280};
        }

        if (number >= 9 && number <= 13) {
            return new float[]{1300 + (number - 9) * 32, 280};
        }

        if (number >= 14 && number <= 21) {
            return new float[]{1095 + (number - 14) * 32, 232};
        }

        if (number >= 24 && number <= 34) {
            return new float[]{1050 + (number - 24) * 32, 20};
        }

        if (number >= 35 && number <= 42) {
            return new float[]{1115 + (number - 35) * 32, 85};
        }

        return new float[]{0, 0};
    }

    // =================================
    // GROUND FLOOR CLASSROOM CORRIDOR
    // =================================

    private static void addGroundFloorClassroomCorridor(
            NavigationGraph graph) {

        for (int i = 1; i <= 7; i++) {

            String corridorId = String.format(Locale.ROOT, "G_COR_%03d", i);
            String roomId = String.format(Locale.ROOT, "N%03d", i);

            addLocation(graph, corridorId,
                    "Corridor near " + roomId, 0);

            if (i > 1) {
                String previousId =
                        String.format(Locale.ROOT, "G_COR_%03d", i - 1);

                connectRoom(graph, previousId, corridorId);
            }

            connectRoom(graph, roomId, corridorId);
        }

        addLocation(graph, "G_CAFE_COR", "Cafe Corridor", 0);
        connectRoom(graph, "G_COR_003", "G_CAFE_COR");
        connectRoom(graph, "CAFE", "G_CAFE_COR");

        addLocation(graph, "G_MAIN_WEST",
                "Main Corridor West", 0);

        addLocation(graph, "G_MAIN_CENTRE",
                "Main Corridor Centre", 0);

        connectRoom(graph, "G_COR_004", "G_MAIN_WEST");
        connectRoom(graph, "G_MAIN_WEST", "G_MAIN_CENTRE");
    }

    // =================================
    // GROUND FLOOR LABORATORY CORRIDOR
    // =================================

    private static void addGroundFloorLaboratoryCorridor(
            NavigationGraph graph) {

        for (int i = 1; i <= 5; i++) {

            String roomId = String.format(Locale.ROOT, "N%03d", 13 - i);
            String corridorId =
                    String.format(Locale.ROOT, "G_LAB_COR_%03d", i);

            addLocation(graph, corridorId,
                    "Corridor near " + roomId, 0);

            if (i > 1) {
                String previousId =
                        String.format(Locale.ROOT, "G_LAB_COR_%03d", i - 1);

                connectRoom(graph, previousId, corridorId);
            }

            connectRoom(graph, roomId, corridorId);
        }

        addLocation(graph, "G_EAST_LANDING", "East lab landing", 0);
        connectRoom(graph, "G_LAB_COR_005", "G_EAST_LANDING");
        connectRoom(graph, "G_EAST_LANDING", "G_MAIN_CENTRE");
    }

    // =================================
    // GROUND FLOOR OFFICE CORRIDORS
    // =================================

    private static void addGroundFloorOfficeCorridors(
            NavigationGraph graph) {

        addLocation(graph, "G_OFFICE_COR_1",
                "Bottom Office Corridor", 0);

        connectOfficeRange(
                graph, "NG", 1, 14, "G_OFFICE_COR_1"
        );

        addLocation(graph, "G_OFFICE_COR_2",
                "Middle Office Corridor", 0);

        connectOfficeRange(
                graph, "NG", 15, 23, "G_OFFICE_COR_2"
        );

        addLocation(graph, "G_OFFICE_COR_3",
                "Right Office Corridor", 0);

        connectOfficeRange(
                graph, "NG", 24, 30, "G_OFFICE_COR_3"
        );

        addLocation(graph, "G_OFFICE_COR_4",
                "Top Office Corridor", 0);

        connectOfficeRange(
                graph, "NG", 31, 52, "G_OFFICE_COR_4"
        );

        addLocation(graph, "G_OFFICE_WEST",
                "Office West Passage", 0);

        addLocation(graph, "G_OFFICE_EAST",
                "Office East Passage", 0);

        connectRoom(graph, "G_OFFICE_COR_1", "G_OFFICE_WEST");
        connectRoom(graph, "G_OFFICE_WEST", "G_OFFICE_COR_2");

        connectRoom(graph, "G_OFFICE_COR_2", "G_OFFICE_EAST");
        connectRoom(graph, "G_OFFICE_EAST", "G_OFFICE_COR_3");

        connectRoom(graph, "G_OFFICE_COR_3", "G_OFFICE_COR_4");

        connectRoom(graph, "G_OFFICE_WEST", "G_MAIN_CENTRE");
    }

    // =================================
    // FIRST FLOOR CLASSROOM CORRIDOR
    // =================================

    private static void addFirstFloorClassroomCorridor(
            NavigationGraph graph) {

        for (int i = 1; i <= 7; i++) {

            String roomId = String.format(Locale.ROOT, "N%03d", 100 + i);
            String corridorId =
                    String.format(Locale.ROOT, "F_CLASS_COR_%03d", i);

            addLocation(graph, corridorId,
                    "Corridor near " + roomId, 1);

            if (i == 2 || i == 3 || i >= 5) {
                String previousId =
                        String.format(Locale.ROOT, "F_CLASS_COR_%03d", i - 1);

                connectRoom(graph, previousId, corridorId);
            }

            connectRoom(graph, roomId, corridorId);
        }
    }

    // =================================
    // FIRST FLOOR LABORATORY CORRIDOR
    // =================================

    private static void addFirstFloorLaboratoryCorridor(
            NavigationGraph graph) {

        for (int i = 1; i <= 5; i++) {

            String roomId = String.format(Locale.ROOT, "N%03d", 113 - i);
            String corridorId =
                    String.format(Locale.ROOT, "F_LAB_COR_%03d", i);

            addLocation(graph, corridorId,
                    "Corridor near " + roomId, 1);

            if (i > 1) {
                String previousId =
                        String.format(Locale.ROOT, "F_LAB_COR_%03d", i - 1);

                connectRoom(graph, previousId, corridorId);
            }

            connectRoom(graph, roomId, corridorId);
        }
    }

    // =================================
    // FIRST FLOOR OFFICE CORRIDORS
    // =================================

    private static void addFirstFloorOfficeCorridors(
            NavigationGraph graph) {

        addLocation(graph, "F_OFFICE_COR_1",
                "Bottom Office Corridor", 1);

        connectOfficeRange(
                graph, "NF", 2, 13, "F_OFFICE_COR_1"
        );

        connectRoom(graph, "NF001", "F_OFFICE_COR_1");

        addLocation(graph, "F_OFFICE_COR_2",
                "Middle Office Corridor", 1);

        connectOfficeRange(
                graph, "NF", 14, 21, "F_OFFICE_COR_2"
        );

        addLocation(graph, "F_OFFICE_COR_3",
                "Right Office Corridor", 1);

        connectRoom(graph, "NF022", "F_OFFICE_COR_3");
        connectRoom(graph, "NF022A", "F_OFFICE_COR_3");
        connectRoom(graph, "NF022B", "F_OFFICE_COR_3");
        connectRoom(graph, "NF022C", "F_OFFICE_COR_3");
        connectRoom(graph, "NF022D", "F_OFFICE_COR_3");
        connectRoom(graph, "NF023", "F_OFFICE_COR_3");

        addLocation(graph, "F_OFFICE_COR_4",
                "Upper Office Corridor", 1);

        connectOfficeRange(
                graph, "NF", 24, 34, "F_OFFICE_COR_4"
        );

        addLocation(graph, "F_OFFICE_COR_5",
                "Upper Middle Office Corridor", 1);

        connectOfficeRange(
                graph, "NF", 35, 42, "F_OFFICE_COR_5"
        );

        connectRoom(graph, "NFP1", "F_OFFICE_COR_5");

        // TOILETS
        connectRoom(graph, "NFT1", "F_LAB_COR_001");
        connectRoom(graph, "NFT2", "F_LAB_COR_001");

        addLocation(graph, "F_TOILET_JUNCTION", "Toilet corridor", 1);
        connectRoom(graph, "F_LAB_COR_004", "F_TOILET_JUNCTION");
        connectRoom(graph, "F_TOILET_JUNCTION", "F_LAB_COR_005");
        connectRoom(graph, "NFT3", "F_TOILET_JUNCTION");
        connectRoom(graph, "NFT4", "F_TOILET_JUNCTION");
        connectRoom(graph, "NFT5", "F_TOILET_JUNCTION");

        connectRoom(graph, "NFT6", "F_OFFICE_COR_2");
        connectRoom(graph, "NFT7", "F_OFFICE_COR_3");
    }

    // =================================
    // CONNECT OFFICE RANGE
    // =================================

    private static void connectOfficeRange(
            NavigationGraph graph,
            String prefix,
            int start,
            int end,
            String corridorId) {

        for (int i = start; i <= end; i++) {

            String officeId =
                    prefix + String.format(Locale.ROOT, "%03d", i);

            connectRoom(graph, officeId, corridorId);
        }
    }

    // =================================
    // CONNECT ROOM / CORRIDOR
    // =================================

    private static void connectRoom(
            NavigationGraph graph,
            String firstId,
            String secondId) {

        NavigationNode first = graph.getNode(firstId);
        NavigationNode second = graph.getNode(secondId);
        double distance = Math.hypot(first.getX() - second.getX(), first.getY() - second.getY());
        graph.addBidirectionalEdge(
                first,
                second,
                Math.max(1.0, distance),
                true,
                "CORRIDOR"
        );
    }

    // =================================
    // FLOOR CONNECTIONS
    // =================================

    private static void addFloorConnections(
            NavigationGraph graph) {

        // GROUND FLOOR STAIRCASES
        addLocation(graph, "G_STAIR_1", "Staircase 1", 0);
        addLocation(graph, "G_STAIR_2", "Staircase 2", 0);
        addLocation(graph, "G_STAIR_3", "Staircase 3", 0);
        addLocation(graph, "G_STAIR_4", "Staircase 4", 0);

        // FIRST FLOOR STAIRCASES
        addLocation(graph, "F_STAIR_1", "Staircase 1", 1);
        addLocation(graph, "F_STAIR_2", "Staircase 2", 1);
        addLocation(graph, "F_STAIR_3", "Staircase 3", 1);
        addLocation(graph, "F_STAIR_4", "Staircase 4", 1);

        // GROUND FLOOR STAIRCASE ACCESS
        addLocation(graph, "G_WEST_CLASS", "West classroom junction", 0);
        connectRoom(graph, "G_STAIR_1", "G_WEST_LANDING");
        connectRoom(graph, "G_WEST_LANDING", "G_LAB_COR_001");
        connectRoom(graph, "G_WEST_LANDING", "G_WEST_CLASS");
        connectRoom(graph, "G_WEST_CLASS", "G_COR_001");
        connectRoom(graph, "G_STAIR_2", "G_MAIN_WEST");
        connectRoom(graph, "G_STAIR_3", "G_OFFICE_COR_2");
        connectRoom(graph, "G_STAIR_4", "G_OFFICE_EAST");

        // FIRST FLOOR STAIRCASE ACCESS
        addLocation(graph, "F_WEST_STAIR_LANDING", "West stair landing", 1);
        connectRoom(graph, "F_STAIR_1", "F_WEST_STAIR_LANDING");
        connectRoom(graph, "F_WEST_STAIR_LANDING", "F_LAB_COR_001");
        connectRoom(graph, "F_STAIR_2", "F_WEST_BRIDGE");
        connectRoom(graph, "F_STAIR_3", "F_OFFICE_COR_2");
        connectRoom(graph, "F_STAIR_4", "F_OFFICE_COR_3");

        // STAIRCASE CONNECTIONS BETWEEN FLOORS
        connectFloors(
                graph, "G_STAIR_1", "F_STAIR_1",
                false, "STAIRCASE"
        );

        connectFloors(
                graph, "G_STAIR_2", "F_STAIR_2",
                false, "STAIRCASE"
        );

        connectFloors(
                graph, "G_STAIR_3", "F_STAIR_3",
                false, "STAIRCASE"
        );

        connectFloors(
                graph, "G_STAIR_4", "F_STAIR_4",
                false, "STAIRCASE"
        );

        // SLOPE CONNECTION
        addLocation(graph, "G_SLOPE",
                "Ground Floor Slope", 0);

        addLocation(graph, "F_SLOPE",
                "First Floor Slope", 1);

        addLocation(graph, "G_SLOPE_ENTRY", "Ground Floor slope entrance", 0);
        connectRoom(graph, "G_MAIN_WEST", "G_SLOPE_ENTRY");
        connectRoom(graph, "G_SLOPE_ENTRY", "G_SLOPE");

        // FIRST FLOOR SLOPE ROUTE
        addLocation(graph, "F_SLOPE_PATH_1",
                "Slope Path 1", 1);

        addLocation(graph, "F_SLOPE_PATH_2",
                "Slope Path 2", 1);

        addLocation(graph, "F_SLOPE_EXIT",
                "Slope Exit Corridor", 1);

        addLocation(graph, "F_SLOPE_BRIDGE", "Slope west landing", 1);
        connectRoom(graph, "F_SLOPE", "F_SLOPE_BRIDGE");
        connectRoom(graph, "F_SLOPE_BRIDGE", "F_WEST_BRIDGE");
        connectRoom(graph, "F_SLOPE_BRIDGE", "F_WEST_LANDING");
        connectRoom(graph, "F_SLOPE", "F_SLOPE_PATH_1");
        connectRoom(graph, "F_SLOPE_PATH_1", "F_SLOPE_PATH_2");
        connectRoom(graph, "F_SLOPE_PATH_2", "F_SLOPE_EXIT");

        connectRoom(graph, "F_SLOPE_EXIT", "F_CLASS_COR_006");

        // Prototype connection from the supplied map model. Verify floor
        // connectivity and accessibility on site before using for guidance.
        connectFloors(
                graph, "G_SLOPE", "F_SLOPE",
                true, "SLOPE"
        );
    }

    // =================================
    // CONNECT TWO FLOORS
    // =================================

    private static void connectFloors(
            NavigationGraph graph,
            String groundId,
            String firstId,
            boolean stepFree,
            String connectionType) {

        graph.addBidirectionalEdge(
                graph.getNode(groundId),
                graph.getNode(firstId),
                "SLOPE".equals(connectionType) ? 280.0 : 100.0,
                stepFree,
                connectionType
        );
    }
}