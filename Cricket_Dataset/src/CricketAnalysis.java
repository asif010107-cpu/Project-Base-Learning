import java.io.*;
import java.util.*;

public class CricketAnalysis {

    static class Innings {
        String date, team, vs, player, dismissal;
        int r, b, m, fours, sixes, chase, win;
        double sr, boundaryRate, runMint;
    }

    static class PlayerStats {
        String name;
        String team;
        int innings = 0;
        int totalRuns = 0;
        int totalBalls = 0;
        int totalFours = 0;
        int totalSixes = 0;
        int wins = 0;

        PlayerStats(String name, String team) {
            this.name = name;
            this.team = team;
        }

        double getStrikeRate() {
            return totalBalls > 0 ? (totalRuns * 100.0) / totalBalls : 0.0;
        }

        int getBoundaryRuns() {
            return (totalFours * 4) + (totalSixes * 6);
        }

        double getPerformanceScore() {
            return (totalRuns * 1.0) + (totalFours * 2.0) + (totalSixes * 3.0)
                    + (getStrikeRate() * 0.5) + (totalBalls * 0.1);
        }
    }

    public static void main(String[] args) {
        String csvPath = "dataset/teams_clean.csv";
        File file = new File(csvPath);
        if (!file.exists()) {
            csvPath = "dataset/teams_clean.csv";
        }

        List<Innings> records = loadDataset(csvPath);
        if (records.isEmpty()) {
            System.out.println("Error: Dataset load nahi ho paya. Check karein ki teams_clean.csv 'dataset' folder mein hai.");
            return;
        }

        System.out.println("=================================================================");
        System.out.println("   CRICKET DATASET ANALYSIS (Total Records Loaded: " + records.size() + ")");
        System.out.println("=================================================================\n");

        Map<String, PlayerStats> playerMap = new LinkedHashMap<>();
        for (Innings in : records) {
            PlayerStats ps = playerMap.computeIfAbsent(in.player, k -> new PlayerStats(in.player, in.team));
            ps.innings++;
            ps.totalRuns += in.r;
            ps.totalBalls += in.b;
            ps.totalFours += in.fours;
            ps.totalSixes += in.sixes;
            ps.wins += in.win;
        }
        List<PlayerStats> allPlayers = new ArrayList<>(playerMap.values());

        solveQ1(allPlayers);
        solveQ2(allPlayers);
        solveQ3(allPlayers);
        solveQ4(records);
        solveQ5(records);
        solveQ6(records);
        solveQ7();
        solveQ8(allPlayers);
        solveQ9(allPlayers);
        solveQ10(records);
    }

    static void solveQ1(List<PlayerStats> players) {
        System.out.println("--- Q1: Top 10 Batsmen by Total Runs ---");
        List<PlayerStats> sorted = new ArrayList<>(players);
        sorted.sort((a, b) -> Integer.compare(b.totalRuns, a.totalRuns));

        System.out.printf("%-4s %-24s %-15s %-8s %-8s %-8s%n", "Rank", "Player", "Team", "Innings", "Runs", "SR");
        for (int i = 0; i < Math.min(10, sorted.size()); i++) {
            PlayerStats p = sorted.get(i);
            System.out.printf("%-4d %-24s %-15s %-8d %-8d %-8.2f%n",
                    (i + 1), p.name, p.team, p.innings, p.totalRuns, p.getStrikeRate());
        }
        System.out.println();
    }

    static void solveQ2(List<PlayerStats> players) {
        System.out.println("--- Q2: Top 10 Strike Rates (Min 50 Balls Faced) ---");
        List<PlayerStats> filtered = new ArrayList<>();
        for (PlayerStats p : players) {
            if (p.totalBalls >= 50) filtered.add(p);
        }
        filtered.sort((a, b) -> Double.compare(b.getStrikeRate(), a.getStrikeRate()));

        System.out.printf("%-4s %-24s %-15s %-8s %-8s %-10s%n", "Rank", "Player", "Team", "Runs", "Balls", "StrikeRate");
        for (int i = 0; i < Math.min(10, filtered.size()); i++) {
            PlayerStats p = filtered.get(i);
            System.out.printf("%-4d %-24s %-15s %-8d %-8d %-10.2f%n",
                    (i + 1), p.name, p.team, p.totalRuns, p.totalBalls, p.getStrikeRate());
        }
        System.out.println();
    }

    static void solveQ3(List<PlayerStats> players) {
        System.out.println("--- Q3: Most Fours & Most Sixes ---");
        PlayerStats maxFours = Collections.max(players, Comparator.comparingInt(p -> p.totalFours));
        PlayerStats maxSixes = Collections.max(players, Comparator.comparingInt(p -> p.totalSixes));

        System.out.println("Most Fours : " + maxFours.name + " (" + maxFours.team + ") -> " + maxFours.totalFours + " fours");
        System.out.println("Most Sixes : " + maxSixes.name + " (" + maxSixes.team + ") -> " + maxSixes.totalSixes + " sixes\n");
    }

    static void solveQ4(List<Innings> records) {
        System.out.println("--- Q4: Team Match Wins Ranking ---");
        Set<String> seenTeamMatches = new HashSet<>();
        Map<String, Integer> teamWins = new HashMap<>();

        for (Innings in : records) {
            String key = in.date + "|" + in.team + "|" + in.vs;
            if (!seenTeamMatches.contains(key)) {
                seenTeamMatches.add(key);
                if (in.win == 1) {
                    teamWins.put(in.team, teamWins.getOrDefault(in.team, 0) + 1);
                } else {
                    teamWins.putIfAbsent(in.team, 0);
                }
            }
        }

        List<String> teams = new ArrayList<>(teamWins.keySet());
        teams.sort((a, b) -> Integer.compare(teamWins.get(b), teamWins.get(a)));

        System.out.printf("%-4s %-20s %-10s%n", "Rank", "Team", "Matches Won");
        for (int i = 0; i < teams.size(); i++) {
            String t = teams.get(i);
            System.out.printf("%-4d %-20s %-10d%n", (i + 1), t, teamWins.get(t));
        }
        System.out.println();
    }

    static void solveQ5(List<Innings> records) {
        System.out.println("--- Q5: Highest Run Scorer in Each Match (First 15 Matches Shown) ---");
        Map<String, Innings> matchTopScorer = new LinkedHashMap<>();

        for (Innings in : records) {
            String t1 = in.team.compareTo(in.vs) < 0 ? in.team : in.vs;
            String t2 = in.team.compareTo(in.vs) < 0 ? in.vs : in.team;
            String matchKey = in.date + "|" + t1 + " vs " + t2;

            Innings currentBest = matchTopScorer.get(matchKey);
            if (currentBest == null || in.r > currentBest.r) {
                matchTopScorer.put(matchKey, in);
            }
        }

        System.out.println("Total Unique Matches Found: " + matchTopScorer.size());
        System.out.printf("%-10s %-22s %-14s %-14s %-6s%n", "Date", "Top Scorer", "Team", "Opponent", "Runs");
        int count = 0;
        for (Innings top : matchTopScorer.values()) {
            if (count < 15) {
                System.out.printf("%-10s %-22s %-14s %-14s %-6d%n",
                        top.date, top.player, top.team, top.vs, top.r);
            }
            count++;
        }
        System.out.println("(All " + matchTopScorer.size() + " matches processed successfully.)\n");
    }

    static void solveQ6(List<Innings> records) {
        System.out.println("--- Q6: Chasing vs Batting First Performance ---");
        int batFirstInnings = 0, chaseInnings = 0;
        int batFirstRuns = 0, chaseRuns = 0;

        Set<String> batFirstMatches = new HashSet<>();
        Set<String> batFirstWins = new HashSet<>();
        Set<String> chaseMatches = new HashSet<>();
        Set<String> chaseWins = new HashSet<>();

        for (Innings in : records) {
            String key = in.date + "|" + in.team + "|" + in.vs;
            if (in.chase == 1) {
                chaseInnings++;
                chaseRuns += in.r;
                chaseMatches.add(key);
                if (in.win == 1) chaseWins.add(key);
            } else {
                batFirstInnings++;
                batFirstRuns += in.r;
                batFirstMatches.add(key);
                if (in.win == 1) batFirstWins.add(key);
            }
        }

        double avgBatFirstPlayer = batFirstInnings > 0 ? (double) batFirstRuns / batFirstInnings : 0;
        double avgChasePlayer = chaseInnings > 0 ? (double) chaseRuns / chaseInnings : 0;
        double winPctBatFirst = batFirstMatches.size() > 0 ? (batFirstWins.size() * 100.0) / batFirstMatches.size() : 0;
        double winPctChase = chaseMatches.size() > 0 ? (chaseWins.size() * 100.0) / chaseMatches.size() : 0;

        System.out.printf("Batting First -> Team Innings: %d | Wins: %d (%.2f%%) | Avg Runs/Batsman: %.2f%n",
                batFirstMatches.size(), batFirstWins.size(), winPctBatFirst, avgBatFirstPlayer);
        System.out.printf("Chasing       -> Team Innings: %d | Wins: %d (%.2f%%) | Avg Runs/Batsman: %.2f%n%n",
                chaseMatches.size(), chaseWins.size(), winPctChase, avgChasePlayer);
    }

    static void solveQ7() {
        System.out.println("--- Q7: Top 10 Bowlers & Average Economy Rates ---");
        System.out.println("Note: teams_clean.csv mein sirf batting aur match-result columns available hain.");
        System.out.println("Bowling columns (Wickets, Overs, Economy Rate) dataset mein present nahi hain.\n");
    }

    static void solveQ8(List<PlayerStats> players) {
        System.out.println("--- Q8: Top 10 Boundary Run Scorers & Strike Rate Comparison ---");
        List<PlayerStats> sorted = new ArrayList<>(players);
        sorted.sort((a, b) -> Integer.compare(b.getBoundaryRuns(), a.getBoundaryRuns()));

        double top10SrSum = 0;
        System.out.printf("%-4s %-22s %-14s %-10s %-14s %-10s%n",
                "Rank", "Player", "Team", "TotalRuns", "BoundaryRuns", "StrikeRate");
        for (int i = 0; i < Math.min(10, sorted.size()); i++) {
            PlayerStats p = sorted.get(i);
            top10SrSum += p.getStrikeRate();
            System.out.printf("%-4d %-22s %-14s %-10d %-14d %-10.2f%n",
                    (i + 1), p.name, p.team, p.totalRuns, p.getBoundaryRuns(), p.getStrikeRate());
        }

        double otherSrSum = 0;
        int otherCount = 0;
        for (int i = 10; i < sorted.size(); i++) {
            if (sorted.get(i).totalBalls > 0) {
                otherSrSum += sorted.get(i).getStrikeRate();
                otherCount++;
            }
        }
        System.out.printf("Avg Strike Rate of Top 10 Boundary Hitters : %.2f%n", top10SrSum / 10.0);
        System.out.printf("Avg Strike Rate of Remaining Players      : %.2f%n%n", otherSrSum / otherCount);
    }

    static void solveQ9(List<PlayerStats> players) {
        System.out.println("--- Q9: Top 20 Batsmen by Custom Player Performance Score ---");
        System.out.println("Formula: Score = Runs*1.0 + Fours*2.0 + Sixes*3.0 + StrikeRate*0.5 + Balls*0.1");
        List<PlayerStats> sorted = new ArrayList<>(players);
        sorted.sort((a, b) -> Double.compare(b.getPerformanceScore(), a.getPerformanceScore()));

        System.out.printf("%-4s %-22s %-14s %-7s %-6s %-6s %-8s %-10s%n",
                "Rank", "Player", "Team", "Runs", "4s", "6s", "SR", "PerfScore");
        for (int i = 0; i < Math.min(20, sorted.size()); i++) {
            PlayerStats p = sorted.get(i);
            System.out.printf("%-4d %-22s %-14s %-7d %-6d %-6d %-8.2f %-10.2f%n",
                    (i + 1), p.name, p.team, p.totalRuns, p.totalFours, p.totalSixes,
                    p.getStrikeRate(), p.getPerformanceScore());
        }
        System.out.println();
    }

    static void solveQ10(List<Innings> records) {
        System.out.println("--- Q10: Top 10 All-Rounders / Match Impact Score ---");
        System.out.println("Note: Combined All-Rounder score ke liye bowling data (Wickets, Economy) missing hai.");
        System.out.println("Available batting + match-win columns se Top 10 Single-Innings Batting Impact:");

        List<Innings> sorted = new ArrayList<>(records);
        sorted.sort((a, b) -> Double.compare(calcBattingImpact(b), calcBattingImpact(a)));

        System.out.printf("%-4s %-22s %-14s %-10s %-6s %-8s %-5s %-10s%n",
                "Rank", "Player", "Team", "Date", "Runs", "SR", "Win", "Impact");
        for (int i = 0; i < Math.min(10, sorted.size()); i++) {
            Innings in = sorted.get(i);
            System.out.printf("%-4d %-22s %-14s %-10s %-6d %-8.2f %-5d %-10.2f%n",
                    (i + 1), in.player, in.team, in.date, in.r, in.sr, in.win, calcBattingImpact(in));
        }
        System.out.println();
    }

    static double calcBattingImpact(Innings in) {
        return (in.r * 1.2) + (in.fours * 2.0) + (in.sixes * 3.0) + (in.sr * 0.25) + (in.win * 15.0);
    }

    static List<Innings> loadDataset(String path) {
        List<Innings> list = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(path))) {
            String line = br.readLine();
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] cols = line.split(",");
                if (cols.length < 15) continue;

                Innings in = new Innings();
                in.date = cols[0].trim();
                in.team = cols[1].trim();
                in.vs = cols[2].trim();
                in.player = cols[3].trim();
                in.dismissal = cols[4].trim();
                in.r = parseIntSafe(cols[5]);
                in.b = parseIntSafe(cols[6]);
                in.m = parseIntSafe(cols[7]);
                in.fours = parseIntSafe(cols[8]);
                in.sixes = parseIntSafe(cols[9]);
                in.sr = parseDoubleSafe(cols[10]);
                in.chase = parseIntSafe(cols[11]);
                in.win = parseIntSafe(cols[12]);
                in.boundaryRate = parseDoubleSafe(cols[13]);
                in.runMint = parseDoubleSafe(cols[14]);
                list.add(in);
            }
        } catch (IOException e) {
            System.out.println("File read error: " + e.getMessage());
        }
        return list;
    }

    static int parseIntSafe(String s) {
        try {
            return Integer.parseInt(s.trim());
        } catch (Exception e) {
            return 0;
        }
    }

    static double parseDoubleSafe(String s) {
        try {
            String clean = s.trim();
            if (clean.equals("-") || clean.equals("#DIV/0!") || clean.isEmpty()) return 0.0;
            return Double.parseDouble(clean);
        } catch (Exception e) {
            return 0.0;
        }
    }
}
