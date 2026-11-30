package sports;

import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Scanner;

public class Main {
    static Scanner sc = new Scanner(System.in);
    static Tournament tournament;
    static TeamDB db = new TeamDB();
    static boolean dbWarned = false;

    public static void main(String[] args) {
        loadSavedTournament();
        int choice = 0;
        while (choice != 16) {
            showMenu();
            choice = readInt("Enter choice: ");
            try {
                switch (choice) {
                case 1:  registerTournament(); break;
                case 2:  addTeam(); break;
                case 3:  removeTeam(); break;
                case 4:  addPlayer(); break;
                case 5:  showPlayers(); break;
                case 6:  generateFixtures(); break;
                case 7:  show(tournament == null ? null : tournament.scheduleText()); break;
                case 8:  show(tournament == null ? null : tournament.backwardText()); break;
                case 9:  recordResult(); break;
                case 10: show(tournament == null ? null : tournament.rankingText()); break;
                case 11: playMatches(); break;
                case 12: sellTickets(); break;
                case 13: databaseMenu(); break;
                case 14: saveReport(); break;
                case 15: show(tournament == null ? null : tournament.completedText()); break;
                case 16: System.out.println("Goodbye!"); break;
                default: System.out.println("Enter only numbers from the menu.");
                }
            } catch (Exception e) {
                System.out.println("ERROR: " + e.getMessage());
            }
        }
    }

    static void showMenu() {
        System.out.println("\n===== SPORTS TOURNAMENT FIXTURE GENERATOR =====");
        System.out.println("1.  Register tournament");
        System.out.println("2.  Add team");
        System.out.println("3.  Remove team");
        System.out.println("4.  Add player to a team");
        System.out.println("5.  Show players (sorted by age)");
        System.out.println("6.  Generate round-robin fixtures");
        System.out.println("7.  Show schedule (round wise)");
        System.out.println("8.  Show fixtures last to first");
        System.out.println("9.  Record match result");
        System.out.println("10. Show rankings");
        System.out.println("11. Play pending matches (live scores)");
        System.out.println("12. Sell stadium tickets (spectator gates)");
        System.out.println("13. Database menu");
        System.out.println("14. Save report to file");
        System.out.println("15. Show completed fixtures");
        System.out.println("16. Exit");
        System.out.println("===============================================");
    }

    static int readInt(String msg) {
        while (true) { System.out.print(msg);
            try {
                return Integer.parseInt(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a number.");
            } } }

    static String readText(String msg) {
        System.out.print(msg);
        return sc.nextLine().trim(); }

    static boolean ready() {
        if (tournament == null) {
            System.out.println("Register a tournament first (option 1).");
            return false;
        }
        return true;   }

    static void show(String text) {
        if (text == null) {
            System.out.println("Register a tournament first (option 1).");
        } else {
            System.out.println(text);  } }

    static void saveToDb() {
        if (tournament == null) return;
        try {
            db.saveAll(tournament);
            System.out.println("   [MySQL] records saved.");
        } catch (Exception e) {
            if (!dbWarned) {
                System.out.println("   [MySQL] NOT saved: " + e.getMessage());
                System.out.println("   Check: MySQL running? database SportsProject created? connector JAR added? password in Util.java?");
                dbWarned = true;
            } else {
                System.out.println("   [MySQL] not saved."); } } }

    static void loadSavedTournament() {
        try {
            Tournament saved = db.loadTournament();
            if (saved == null || saved.getTeams().isEmpty()) {
                System.out.println("MySQL connected. No saved tournament yet - start with option 1.");
                return;
            }
            System.out.println("Saved tournament found in MySQL: '" + saved.getName() + "' ("
                    + saved.getTeams().size() + " teams, " + saved.getMatches().size() + " matches).");
            if (readText("Load it? (y/n): ").equalsIgnoreCase("y")) {
                tournament = saved;
                System.out.println("Loaded.");
            } else {
                System.out.println("Starting fresh. (Saved data is replaced when you make your first change.)");
            }
        } catch (Exception e) {
            System.out.println("MySQL is not reachable, so records will NOT be saved: " + e.getMessage());
            System.out.println("Check: MySQL running? database SportsProject created? connector JAR added? password in Util.java?");
            dbWarned = true; }}

    static Team pickTeam() {
        ArrayList<Team> teams = tournament.getTeams();
        if (teams.isEmpty()) {
            System.out.println("No teams added yet.");
            return null;
        }
        for (int i = 0; i < teams.size(); i++) {
            System.out.println("  " + (i + 1) + ". " + teams.get(i).getName());
        }
        String input = readText("Enter team number or name: ");
        try {
            int no = Integer.parseInt(input);
            if (no >= 1 && no <= teams.size()) {
                return teams.get(no - 1);
            }
            return null;
        } catch (NumberFormatException e) {
            return tournament.findTeam(input);
        } }

    static void registerTournament() {
        String tournamentName = readText("Tournament name: ");
        int formatChoice = 0;
        while (formatChoice != 1 && formatChoice != 2) {
            System.out.println("Competition format:  1. Single round-robin   2. Double round-robin");
            formatChoice = readInt("Choose format (1 or 2): ");
        }
        tournament = new Tournament(tournamentName);
        tournament.setFormat(formatChoice == 1 ? Tournament.SINGLE : Tournament.DOUBLE);
        int n = readInt("How many teams? ");
        for (int i = 1; i <= n; i++) {
            try {
                tournament.addTeam(readText("Team " + i + " name: "));
            } catch (DuplicateTeamException | IllegalArgumentException e) {
                System.out.println("ERROR: " + e.getMessage());
                i--;    
            }
        }
        System.out.println("Tournament registered.");
        saveToDb();
    }

    static void addTeam() throws DuplicateTeamException {
        if (!ready()) return;
        tournament.addTeam(readText("Team name: "));
        System.out.println("Team added.");
        saveToDb();
    }

    static void removeTeam() {
        if (!ready()) return;
        Team t = pickTeam();
        if (t == null) {
            System.out.println("Team not found.");
            return;
        }
        tournament.removeTeam(t.getName());
        System.out.println("Team removed.");
        saveToDb();
    }

    static void addPlayer() {
        if (!ready()) return;
        Team t = pickTeam();
        if (t == null) {
            System.out.println("Team not found.");
            return;
        }
        String name = readText("Player name: ");
        int age = readInt("Age: ");
        String role = readText("Role (Captain, Goalkeeper...): ");
        t.addPlayer(new Player(name, age, role));
        System.out.println("Player added to " + t.getName() + ".");
        saveToDb();
    }

    static void showPlayers() {
        if (!ready()) return;
        for (Team t : tournament.getTeams()) {
            ArrayList<Player> list = new ArrayList<>(t.getPlayers());
            Collections.sort(list, new AgeComparator());   // youngest first
            System.out.println(t.getName() + ": " + list);
        }
    }

    static void generateFixtures() throws ScheduleConflictException {
        if (!ready()) return;
        boolean shuffle = readText("Random draw? (y/n): ").equalsIgnoreCase("y");
        tournament.generateFixtures(shuffle);
        System.out.println(tournament.scheduleText());
        saveToDb();
    }

    static void recordResult() {
        if (!ready()) return;
        if (tournament.getMatches().isEmpty()) {
            System.out.println("Generate fixtures first (option 6).");
            return;
        }
        for (int i = 0; i < tournament.getMatches().size(); i++) {
            System.out.println((i + 1) + ". " + tournament.getMatches().get(i));
        }
        int no = readInt("Match number: ");
        if (no < 1 || no > tournament.getMatches().size()) {
            System.out.println("Invalid match number.");
            return;
        }
        Match m = tournament.getMatches().get(no - 1);
        if (m.isPlayed()) {
            System.out.println("Result already recorded for this match.");
            return;
        }
        int a = readInt("Score of " + m.getTeamA() + ": ");
        int b = readInt("Score of " + m.getTeamB() + ": ");
        if (a < 0 || b < 0) {
            System.out.println("Score cannot be negative.");
            return;
        }
        tournament.recordResult(m, a, b);
        System.out.println("Result saved.");
        saveToDb();
    }

    static void playMatches() throws InterruptedException {
        if (!ready()) return;
        if (tournament.getMatches().isEmpty()) {
            System.out.println("Generate fixtures first (option 6).");
            return;
        }
        ArrayList<Match> pending = new ArrayList<>();
        for (Match m : tournament.getMatches()) {
            if (!m.isPlayed()) {
                pending.add(m);
            }
        }
        if (pending.isEmpty()) {
            System.out.println("All matches are already played. See rankings (option 10).");
            return;
        }

        int count = readInt("Pending matches: " + pending.size() + ". How many to play now? ");
        if (count < 1 || count > pending.size()) {
            System.out.println("Enter a number between 1 and " + pending.size() + ".");
            return;
        }
        ArrayList<Match> today = new ArrayList<>(pending.subList(0, count));

        System.out.println("Match day started...\n");
        ScoreBuffer buffer = new ScoreBuffer();
        ScoreProducer producer = new ScoreProducer(today, buffer);
        ScoreConsumer consumer = new ScoreConsumer(tournament, buffer);
        producer.start();
        consumer.start();
        producer.join();      
        consumer.join();
        System.out.println("\nMatch day finished.");
        System.out.println(tournament.rankingText());
        saveToDb();
    }

    static void sellTickets() throws InterruptedException {
        int capacity = readInt("Stadium capacity (seats): ");
        int gates = readInt("Number of gates (1-8): ");
        int requests = readInt("Ticket requests per gate (1-1000): ");
        if (capacity < 1 || gates < 1 || gates > 8 || requests < 1 || requests > 1000) {
            System.out.println("Please enter valid numbers (gates 1-8, requests 1-1000, capacity at least 1).");
            return;
        }

        TicketCounter counter = new TicketCounter(capacity);
        Gate[] gateList = new Gate[gates];
        System.out.println("Gates are open...");
        for (int i = 0; i < gates; i++) {
            gateList[i] = new Gate(i + 1, counter, requests);
            gateList[i].start();
        }
        for (Gate g : gateList) {
            g.join();
        }

        int totalRequests = gates * requests;
        System.out.println("\n=== TICKET SALES ===");
        for (int i = 0; i < gates; i++) {
            System.out.println("Gate " + (i + 1) + " sold : " + gateList[i].getSoldHere());
        }
        System.out.println("Total requests : " + totalRequests);
        System.out.println("Tickets sold   : " + counter.getSold() + " of " + capacity);
        System.out.println("Turned away    : " + (totalRequests - counter.getSold()));
        if (counter.getSold() == capacity) {
            System.out.println("HOUSE FULL - no seat was sold twice.");
        }
    }

    static void saveReport() {
        if (!ready()) return;
        try (FileWriter fw = new FileWriter("tournament_report.txt")) {
            fw.write(tournament.resultText() + "\n" + tournament.scheduleText() + "\n"
                    + tournament.completedText() + "\n" + tournament.rankingText());
            System.out.println("Saved in tournament_report.txt (project folder).");
        } catch (IOException e) {
            System.out.println("Could not save file: " + e.getMessage());
        }
    }

    static void databaseMenu() {
        int c = 0;
        while (c != 6) {
            System.out.println("\n--- DATABASE MENU ---");
            System.out.println("1. Show all teams from database");
            System.out.println("2. Show all players from database");
            System.out.println("3. Show all matches from database");
            System.out.println("4. Show one team from database");
            System.out.println("5. Remove all records from database");
            System.out.println("6. Back");
            c = readInt("Enter choice: ");
            try {
                switch (c) {
                case 1: db.showAll(); break;
                case 2: db.showPlayers(); break;
                case 3: db.showMatches(); break;
                case 4: db.showOne(readText("Team name: ")); break;
                case 5: removeAllRecords(); break;
                case 6: break;
                default: System.out.println("Enter only numbers from the menu.");
                }
            } catch (Exception e) {
                System.out.println("Database error: " + e.getMessage());
                System.out.println("Check: MySQL running? connector JAR added? username/password in Util.java?");
            }
        }
    }

    static void removeAllRecords() throws Exception {
        String answer = readText("This deletes ALL records from the database and clears the current tournament. Continue? (y/n): ");
        if (!answer.equalsIgnoreCase("y")) {
            System.out.println("Cancelled.");
            return;
        }
        db.deleteAll();
        tournament = null;
        System.out.println("All records removed from the database. Start again with option 1.");
    }
}
