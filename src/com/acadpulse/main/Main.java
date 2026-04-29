package com.acadpulse.main;

import com.acadpulse.db.DatabaseInitializer;
import com.acadpulse.ui.RoleSelectionScreen;
import com.acadpulse.util.UITheme;

import javax.swing.*;

/**
 * =====================================================
 * Main.java — Application Entry Point
 * =====================================================
 *
 * This is the ONLY class you run to start AcadPulse.
 * It does 3 things in order:
 *
 *  STEP 1: Apply a clean modern Look and Feel to Swing
 *  STEP 2: Initialize the SQLite database (create tables
 *          and seed demo data if not already present)
 *  STEP 3: Launch the Login Screen on the Swing
 *          Event Dispatch Thread (EDT)
 *
 * ─── HOW TO RUN ────────────────────────────────────
 *
 *  FROM ECLIPSE:
 *  1. Right-click on this file → Run As → Java Application
 *
 *  FROM INTELLIJ:
 *  1. Right-click → Run 'Main.main()'
 *
 *  FROM COMMAND LINE:
 *  1. Compile all .java files:
 *     javac -cp .;lib/sqlite-jdbc-*.jar -d out
 *           src/com/acadpulse/**\/*.java
 *  2. Run:
 *     java -cp out;lib/sqlite-jdbc-*.jar com.acadpulse.main.Main
 *
 * ─── PREREQUISITES ─────────────────────────────────
 *
 *  You MUST add the SQLite JDBC driver to your classpath:
 *  1. Download: https://github.com/xerial/sqlite-jdbc/releases
 *  2. Choose: sqlite-jdbc-3.45.x.x.jar (latest)
 *  3. In Eclipse:  Right-click project → Build Path →
 *                  Add External JARs → select the .jar file
 *  4. In IntelliJ: File → Project Structure → Libraries →
 *                  + → Java → select the .jar file
 *
 *  DATABASE FILE: acadpulse.db is created automatically
 *  in your project root folder on first run.
 *
 * ─── DEFAULT CREDENTIALS ───────────────────────────
 *
 *  Admin:   username = admin    | password = admin123
 *  Teacher: username = teacher  | password = teacher123
 *
 * =====================================================
 */
public class Main {

    public static void main(String[] args) {

        System.out.println("╔══════════════════════════════════╗");
        System.out.println("║   AcadPulse v1.0 — Starting...  ║");
        System.out.println("╚══════════════════════════════════╝");

        // ─── STEP 1: Apply UI Theme ──────────────────────────────────────────
        // This MUST be called before any Swing component is created.
        // Sets font, colors, and platform look and feel.
        UITheme.applyTheme();
        System.out.println("[Main] ✓ UI Theme applied.");

        // ─── STEP 2: Initialize Database ─────────────────────────────────────
        // Creates acadpulse.db if it doesn't exist.
        // Runs CREATE TABLE IF NOT EXISTS for all tables.
        // Inserts seed data (admin user, subjects).
        System.out.println("[Main] Initializing database...");
        DatabaseInitializer.initialize();

        // ─── STEP 3: Launch GUI on Event Dispatch Thread ──────────────────────
        // All Swing GUI operations MUST run on the EDT for thread safety.
        // SwingUtilities.invokeLater() schedules the GUI creation properly.
        SwingUtilities.invokeLater(() -> {
            System.out.println("[Main] ✓ Launching GUI...");
            RoleSelectionScreen roleScreen = new RoleSelectionScreen();
            roleScreen.setVisible(true);
            System.out.println("[Main] ✓ AcadPulse v2.0 is ready!");
        });
    }
}
