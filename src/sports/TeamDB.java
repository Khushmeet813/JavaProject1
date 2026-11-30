package sports;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class TeamDB {
    Util util = new Util();
    private boolean tablesReady = false;

    public void createTables() throws SQLException {
        try (Connection con = util.connectDb(); Statement st = con.createStatement()) {
            st.execute("create table if not exists tournament_info(id int primary key, name varchar(100), "
                    + "comp_format varchar(30))");
            st.execute("create table if not exists team(team_name varchar(50) primary key, "
                    + "played int, won int, drawn int, lost int, points int, "
                    + "goals_for int default 0, goals_against int default 0, team_no int default 0)");
            st.execute("create table if not exists player(team_name varchar(50), player_name varchar(50), "
                    + "age int, player_role varchar(30), player_no int)");
            st.execute("create table if not exists match_fixture(round_no int, team_a varchar(50), "
                    + "team_b varchar(50), score_a int, score_b int, status varchar(15), match_no int default 0)");
        }
        tablesReady = true;
    }

    // every method gets its connection from here, so the tables always exist
    private Connection open() throws SQLException {
        if (!tablesReady) {
            createTables();
        }
        return util.connectDb();
    }

    // ---------- save everything (called after every change in the program) ----------
    public void saveAll(Tournament tournament) throws SQLException {
        try (Connection con = open()) {
            con.setAutoCommit(false);
            try {
                try (Statement st = con.createStatement()) {
                    st.executeUpdate("delete from tournament_info");
                    st.executeUpdate("delete from team");
                    st.executeUpdate("delete from player");
                    st.executeUpdate("delete from match_fixture");
                }

                try (PreparedStatement ps = con.prepareStatement(
                        "insert into tournament_info(id, name, comp_format) values(1, ?, ?)")) {
                    ps.setString(1, tournament.getName());
                    ps.setString(2, tournament.getFormat());
                    ps.executeUpdate();
                }

                try (PreparedStatement teamPs = con.prepareStatement(
                        "insert into team(team_name, played, won, drawn, lost, points, goals_for, goals_against, team_no) "
                        + "values(?,?,?,?,?,?,?,?,?)");
                     PreparedStatement playerPs = con.prepareStatement(
                        "insert into player(team_name, player_name, age, player_role, player_no) values(?,?,?,?,?)")) {

                    int teamNo = 1;
                    for (Team team : tournament.getTeams()) {
                        teamPs.setString(1, team.getName());
                        teamPs.setInt(2, team.getPlayed());
                        teamPs.setInt(3, team.getWon());
                        teamPs.setInt(4, team.getDrawn());
                        teamPs.setInt(5, team.getLost());
                        teamPs.setInt(6, team.getPoints());
                        teamPs.setInt(7, team.getGoalsFor());
                        teamPs.setInt(8, team.getGoalsAgainst());
                        teamPs.setInt(9, teamNo++);
                        teamPs.executeUpdate();

                        int playerNo = 1;
                        for (Player player : team.getPlayers()) {
                            playerPs.setString(1, team.getName());
                            playerPs.setString(2, player.getName());
                            playerPs.setInt(3, player.getAge());
                            playerPs.setString(4, player.getRole());
                            playerPs.setInt(5, playerNo++);
                            playerPs.executeUpdate();
                        }
                    }
                }

                try (PreparedStatement matchPs = con.prepareStatement(
                        "insert into match_fixture(round_no, team_a, team_b, score_a, score_b, status, match_no) "
                        + "values(?,?,?,?,?,?,?)")) {
                    int matchNo = 1;
                    for (Match match : tournament.getMatches()) {
                        matchPs.setInt(1, match.getRound());
                        matchPs.setString(2, match.getTeamA().getName());
                        matchPs.setString(3, match.getTeamB().getName());
                        matchPs.setInt(4, match.getScoreA());
                        matchPs.setInt(5, match.getScoreB());
                        matchPs.setString(6, match.isPlayed() ? "PLAYED" : "PENDING");
                        matchPs.setInt(7, matchNo++);
                        matchPs.executeUpdate();
                    }
                }

                con.commit();
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        }
    }

    // ---------- load the saved tournament (returns null when nothing is saved) ----------
    public Tournament loadTournament() throws SQLException {
        try (Connection con = open(); Statement st = con.createStatement()) {
            Tournament tournament;
            try (ResultSet rs = st.executeQuery("select name, comp_format from tournament_info")) {
                if (!rs.next()) {
                    return null;
                }
                tournament = new Tournament(rs.getString("name"));
                tournament.setFormat(rs.getString("comp_format"));
            }

            try (ResultSet rs = st.executeQuery("select * from team order by team_no")) {
                while (rs.next()) {
                    Team team = new Team(rs.getString("team_name"));
                    team.restoreStats(rs.getInt("played"), rs.getInt("won"), rs.getInt("drawn"),
                            rs.getInt("lost"), rs.getInt("goals_for"), rs.getInt("goals_against"));
                    tournament.restoreTeam(team);
                }
            }

            try (ResultSet rs = st.executeQuery("select * from player order by team_name, player_no")) {
                while (rs.next()) {
                    Team team = tournament.findTeam(rs.getString("team_name"));
                    if (team != null) {
                        team.addPlayer(new Player(rs.getString("player_name"), rs.getInt("age"),
                                rs.getString("player_role")));
                    }
                }
            }

            try (ResultSet rs = st.executeQuery("select * from match_fixture order by match_no")) {
                while (rs.next()) {
                    Team a = tournament.findTeam(rs.getString("team_a"));
                    Team b = tournament.findTeam(rs.getString("team_b"));
                    if (a == null || b == null) {
                        continue;
                    }
                    Match match = new Match(rs.getInt("round_no"), a, b);
                    if ("PLAYED".equals(rs.getString("status"))) {
                        match.restoreResult(rs.getInt("score_a"), rs.getInt("score_b"));
                    }
                    tournament.getMatches().add(match);
                }
            }
            return tournament;
        }
    }

    // ---------- show records ----------
    public void showAll() throws SQLException {
        String sql = "select * from team order by points desc, (goals_for - goals_against) desc, team_name";
        System.out.println("=== TEAMS IN DATABASE ===");
        System.out.printf("%-15s %3s %3s %3s %3s %4s %4s%n", "Team", "P", "W", "D", "L", "GD", "Pts");

        try (Connection con = open(); Statement st = con.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            boolean found = false;
            while (rs.next()) {
                found = true;
                System.out.printf("%-15s %3d %3d %3d %3d %4d %4d%n",
                        rs.getString("team_name"), rs.getInt("played"), rs.getInt("won"),
                        rs.getInt("drawn"), rs.getInt("lost"),
                        rs.getInt("goals_for") - rs.getInt("goals_against"), rs.getInt("points"));
            }
            if (!found) {
                System.out.println("No data in the table.");
            }
        }
        System.out.println();
    }

    public void showPlayers() throws SQLException {
        String sql = "select p.team_name, p.player_name, p.age, p.player_role "
                + "from player p join team t on p.team_name = t.team_name order by t.team_no, p.player_no";
        System.out.println("=== PLAYERS IN DATABASE ===");
        System.out.printf("%-15s %-15s %3s  %-12s%n", "Team", "Player", "Age", "Role");

        try (Connection con = open(); Statement st = con.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            boolean found = false;
            while (rs.next()) {
                found = true;
                System.out.printf("%-15s %-15s %3d  %-12s%n", rs.getString("team_name"),
                        rs.getString("player_name"), rs.getInt("age"), rs.getString("player_role"));
            }
            if (!found) {
                System.out.println("No data in the table.");
            }
        }
        System.out.println();
    }

    public void showMatches() throws SQLException {
        String sql = "select * from match_fixture order by match_no";
        System.out.println("=== MATCHES IN DATABASE ===");
        System.out.printf("%-6s %-15s %-7s %-15s %-8s%n", "Round", "Team A", "Score", "Team B", "Status");

        try (Connection con = open(); Statement st = con.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            boolean found = false;
            while (rs.next()) {
                found = true;
                String status = rs.getString("status");
                String score = "-";
                if ("PLAYED".equals(status)) {
                    score = rs.getInt("score_a") + " - " + rs.getInt("score_b");
                }
                System.out.printf("%-6d %-15s %-7s %-15s %-8s%n", rs.getInt("round_no"),
                        rs.getString("team_a"), score, rs.getString("team_b"), status);
            }
            if (!found) {
                System.out.println("No data in the table.");
            }
        }
        System.out.println();
    }

    public void showOne(String teamName) throws SQLException {
        try (Connection con = open();
             PreparedStatement ps = con.prepareStatement("select * from team where team_name = ?");
             PreparedStatement playerPs = con.prepareStatement(
                     "select * from player where team_name = ? order by player_no")) {

            ps.setString(1, teamName);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    System.out.println("Team not found in database.");
                    return;
                }
                System.out.println("Team   : " + rs.getString("team_name"));
                System.out.println("Played : " + rs.getInt("played"));
                System.out.println("Won    : " + rs.getInt("won"));
                System.out.println("Drawn  : " + rs.getInt("drawn"));
                System.out.println("Lost   : " + rs.getInt("lost"));
                System.out.println("Points : " + rs.getInt("points"));
            }

            playerPs.setString(1, teamName);
            try (ResultSet rs = playerPs.executeQuery()) {
                System.out.println("Players:");
                boolean found = false;
                while (rs.next()) {
                    found = true;
                    System.out.println("   " + rs.getString("player_name") + " (age " + rs.getInt("age")
                            + ", " + rs.getString("player_role") + ")");
                }
                if (!found) {
                    System.out.println("   none");
                }
            }
        }
    }

    // ---------- remove everything ----------
    public void deleteAll() throws SQLException {
        try (Connection con = open()) {
            con.setAutoCommit(false);
            try (Statement st = con.createStatement()) {
                st.executeUpdate("delete from tournament_info");
                st.executeUpdate("delete from team");
                st.executeUpdate("delete from player");
                st.executeUpdate("delete from match_fixture");
                con.commit();
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        }
    }
}
