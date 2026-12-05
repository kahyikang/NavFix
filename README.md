# NavFix

**Indoor navigation and facility issue reporting for UTAR Kampar, FICT Block N.**

NavFix is an Android application developed as an academic group project. It helps students and visitors find rooms in Block N, follow floor-plan-based directions, and report facility problems. Users can explore the building and submit reports as guests without a separate login screen.

> **Project scope:** NavFix currently covers the **Ground Floor** and **First Floor** of FICT Block N. Routes follow manually marked connections on the floor plans; this is **not GPS or real-time indoor positioning**.

## Features

| Feature | Description |
| --- | --- |
| **Interactive floor maps** | View the Ground Floor and First Floor, zoom and pan around the plans, and inspect room locations. |
| **Room search** | Search for rooms, lecturers, or facilities and open room details. |
| **Starting-room picker** | Search and select a valid mapped starting room from a dropdown before beginning navigation. |
| **Indoor directions** | Display a route on the floor plan with a highlighted path, directional arrows, and step-by-step instructions. |
| **Shortest / Step-Free** | Switch between the lowest-cost route and a route that avoids stair connections. |
| **Cross-floor navigation** | Move through route steps using **Previous** and **Next**; the displayed floor changes to match the current step. |
| **Facility reporting** | Submit an issue for a room or facility, including a description and optional photo. |
| **Saved drafts** | Save incomplete reports on the device and resume them later. |
| **My Report / Tracking** | View submitted reports and follow their status and history. |
| **Guest access** | Use the app without creating an account through a separate login screen; the online reporting flow uses Supabase anonymous authentication. |

## Tech stack

- **Android:** Java and XML layouts, developed in Android Studio
- **Navigation:** Graph of marked room, corridor, stair, and slope nodes; Dijkstra's algorithm
- **Local data:** SQLite / Android Room for saved drafts and offline report data
- **Backend:** Supabase Authentication, PostgreSQL, Storage, and REST API
- **Maps:** Bundled Ground Floor and First Floor plan images

## Getting started

### Requirements

- Android Studio with the Android SDK installed
- A phone or emulator running **Android 8.0 (API 26) or later** (according to the available app module configuration)
- Internet connection for online reporting and report synchronization
- An existing Supabase project with the NavFix database schema, access policies, Storage configuration, and anonymous sign-in enabled, if using live reporting

### Run the project

1. Clone the repository:

   ```bash
   git clone https://github.com/kahyikang/NavFix.git
   ```

2. Open the cloned **NavFix** folder in Android Studio (the folder containing the Gradle project files).
3. Allow Gradle to sync and install any required Android SDK components.
4. Check the backend settings described below.
5. Select an Android emulator or connect a phone with USB debugging enabled.
6. Click **Run** in Android Studio.

If Gradle wrapper files are present in the repository, you can also build a debug APK from its root:

```bash
# Windows PowerShell
.\gradlew.bat :app:assembleDebug

# macOS / Linux
./gradlew :app:assembleDebug
```

### Supabase configuration

Backend settings are defined in:

`app/src/main/java/my/edu/utar/navfix/member4/AppSettings.java`

- `DEMO_MODE = false` enables the live Supabase reporting flow.
- `SUPABASE_URL` should point to your Supabase project.
- `SUPABASE_PUBLISHABLE_KEY` should contain its **publishable** client key, **not** a secret or service-role key.
- Enable **anonymous sign-ins** in Supabase Authentication for the guest reporting flow.
- Configure the database tables, Row Level Security policies, and report-photo Storage bucket required by the backend before submitting reports.

The full Supabase database setup scripts are **not included in the latest source-only upload used to prepare this README**. A fresh backend must be configured separately; opening the Android project alone does not create the database schema.

> **Security:** Never commit Supabase secret/service-role keys, passwords, or private credentials. A publishable key is intended for client use, but data access must still be protected with appropriate Row Level Security policies.

## How to use NavFix

### Find a room and navigate

1. Open **NavFix** and select the Ground Floor or First Floor.
2. Search for a room or choose it from the map, then open its details.
3. Tap **Get Directions**.
4. In the **Starting Point** dialog, search for and select a room from the suggestions.
5. Tap **Start Navigate**.
6. Choose **Shortest** or **Step-Free**.
7. Follow the red route and use **Previous** / **Next** to move through the instructions. The floor map switches when the current instruction changes floor.

### Report an issue

1. Open a room's details and select **Report an Issue**.
2. Enter the issue information and optionally attach a photo.
3. Choose **Save as Draft** to keep the report locally, or **Submit** to send it to Supabase.
4. After a successful submission, NavFix opens **My Report**, where the submitted report can be tracked.

**Offline behaviour:** Drafts are stored on the phone. Previously cached reports may also appear when the server cannot be reached; they are not necessarily up-to-date. Deleting records in Supabase does not automatically delete saved drafts or cached records from a device.

## Navigation data

The route graph is loaded from:

`app/src/main/assets/navfix_routes.json`

Each node represents a mapped location, such as a **ROOM**, **CORRIDOR**, **STAIR**, or **SLOPE**. Connections (`edges`) describe which locations can be reached directly:

- `WALK`: A walking connection on the same floor.
- `STAIRS`: A staircase connection between floors, excluded from Step-Free routing.
- `SLOPE`: A slope connection between floors; a slope must be explicitly marked as `stepFree` to be eligible in Step-Free mode.

The latest uploaded route-data version contains **277 nodes, 289 edges, and 141 room nodes**. Its verification flag is currently `"verified": false`.

To update the map, edit the marked nodes and connections, export the updated JSON, and replace `app/src/main/assets/navfix_routes.json`. Rebuild and reinstall the app so it reads the new bundled asset.

> **Important:** The latest route JSON was supplied separately from the last uploaded `main.zip`. That ZIP still has an older route file. Make sure the **newest JSON** is copied into the project's assets folder before the final commit.

> **Accessibility note:** Step-Free excludes marked stair connections; it is **not a guarantee** of wheelchair accessibility, unobstructed passage, or compliance with accessibility standards. Floor-plan paths, entrances, slopes, and costs require on-site verification before real-world reliance.

## Project structure

```text
NavFix/
├── app/
│   └── src/
│       └── main/
│           ├── AndroidManifest.xml
│           ├── assets/
│           │   └── navfix_routes.json
│           ├── java/my/edu/utar/navfix/
│           │   ├── MainActivity.java          # Main map and room search
│           │   ├── FloorMapView.java          # Interactive map rendering
│           │   ├── navigation/               # Routing and navigation screen
│           │   ├── data/                     # Local report/database classes
│           │   ├── ui/                       # Room details and report form
│           │   └── member4/                  # Reports, Supabase and tracking
│           └── res/
│               ├── drawable-nodpi/           # Floor-plan images
│               ├── layout/                  # Screen and dialog layouts
│               ├── drawable/                # Icons and shape resources
│               └── mipmap-*/                # Launcher icon assets
└── README.md
```

## Testing and troubleshooting

For a quick regression check, test the following on an emulator or phone:

1. Search for and open a room on each floor.
2. Choose a starting room from the dropdown; verify that free text alone cannot start a route.
3. Try a same-floor route and a cross-floor route using both **Shortest** and **Step-Free**.
4. Verify route drawing, directional arrows, and floor switching with **Previous** and **Next**.
5. Save a report draft, reopen it, and submit a report with and without a photo.
6. Check **My Report** and **Report Tracking** while online; check the offline message/cache behaviour with networking unavailable.

If reports do not load, confirm the device has internet access, the Supabase URL and publishable key are correct, anonymous sign-in is enabled, and the database policies allow the intended requests. If a route is unavailable or looks wrong, inspect the corresponding room nodes and edges in `navfix_routes.json`.

## Project status

NavFix is an **educational prototype** for UTAR Kampar FICT Block N. Map coverage, routing geometry, accessibility assumptions, and reporting backend configuration should be verified before broader use.
