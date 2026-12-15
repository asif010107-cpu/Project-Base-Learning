import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class FastFoodAnalysis {
    static class Food {
        String restaurant, item, salad;
        double calories, calFat, totalFat, satFat, transFat, cholesterol, sodium, carbs, fiber, sugar, protein, vitA, vitC, calcium;
        double riskScore, healthScore;
    }

    static List<String> parseLine(String line, char sep) {
        List<String> out = new ArrayList<>();
        StringBuilder cur = new StringBuilder();
        boolean inQuotes = false;
        for (char c : line.toCharArray()) {
            if (c == '"') inQuotes = !inQuotes;
            else if (c == sep && !inQuotes) { out.add(cur.toString().trim()); cur.setLength(0); }
            else cur.append(c);
        }
        out.add(cur.toString().trim());
        return out;
    }

    static double num(List<String> c, int idx) {
        if (idx < 0 || idx >= c.size()) return 0.0;
        String v = c.get(idx).trim().replace("\"", "");
        if (v.isEmpty() || v.equalsIgnoreCase("NA") || v.equalsIgnoreCase("null")) return 0.0;
        try { return Double.parseDouble(v); } catch (Exception e) { return 0.0; }
    }

    public static void main(String[] args) throws Exception {
        File csvFile = new File("Food/dataset/fastfood.csv");
        List<Food> list = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new InputStreamReader(new FileInputStream(csvFile), StandardCharsets.UTF_8))) {
            String header = br.readLine();
            if (header == null) {
                System.out.println("ERROR: fastfood.csv is empty (0 bytes)!");
                return;
            }
            char sep = header.contains("\t") ? '\t' : (header.contains(";") ? ';' : ',');
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                List<String> c = parseLine(line, sep);
                if (c.size() < 12) continue;
                Food f = new Food();
                f.restaurant = c.get(0).replace("\"", "");
                f.item = c.get(1).replace("\"", "");
                f.calories = num(c, 2);
                f.calFat = num(c, 3);
                f.totalFat = num(c, 4);
                f.satFat = num(c, 5);
                f.transFat = num(c, 6);
                f.cholesterol = num(c, 7);
                f.sodium = num(c, 8);
                f.carbs = num(c, 9);
                f.fiber = num(c, 10);
                f.sugar = num(c, 11);
                f.protein = num(c, 12);
                f.vitA = num(c, 13);
                f.vitC = num(c, 14);
                f.calcium = num(c, 15);
                f.salad = c.size() > 16 ? c.get(16).replace("\"", "") : "Other";
                list.add(f);
            }
        }

        System.out.println("=========================================================================");
        System.out.println("   FAST FOOD NUTRITION ANALYSIS (Total Records Loaded: " + list.size() + ")");
        System.out.println("=========================================================================");

        Map<String, List<Food>> byRest = new HashMap<>();
        for (Food f : list) byRest.computeIfAbsent(f.restaurant, k -> new ArrayList<>()).add(f);

        System.out.println("\n--- Q1: Menu Item Count by Restaurant ---");
        byRest.entrySet().stream()
            .sorted((a, b) -> Integer.compare(b.getValue().size(), a.getValue().size()))
            .forEach(e -> System.out.printf("%-15s Items: %-4d (%.2f%%)%n",
                e.getKey(), e.getValue().size(), (e.getValue().size() * 100.0) / list.size()));

        System.out.println("\n--- Q2: Top 10 Highest-Calorie Food Items ---");
        list.stream()
            .sorted((a, b) -> Double.compare(b.calories, a.calories))
            .limit(10)
            .forEach(f -> System.out.printf("%-14s | %-50s | %6.0f kcal%n", f.restaurant, f.item, f.calories));

        System.out.println("\n--- Q3, Q4, Q5 & Q8: Restaurant Nutritional Averages ---");
        System.out.printf("%-15s %-6s %-10s %-10s %-10s %-14s%n", "Restaurant", "Items", "AvgCal", "AvgProt", "AvgFat", "Prot/100kcal");
        byRest.entrySet().stream()
            .sorted((a, b) -> Double.compare(
                b.getValue().stream().mapToDouble(x -> x.calories).average().orElse(0),
                a.getValue().stream().mapToDouble(x -> x.calories).average().orElse(0)))
            .forEach(e -> {
                List<Food> items = e.getValue();
                double avgCal = items.stream().mapToDouble(x -> x.calories).average().orElse(0);
                double avgProt = items.stream().mapToDouble(x -> x.protein).average().orElse(0);
                double avgFat = items.stream().mapToDouble(x -> x.totalFat).average().orElse(0);
                double ratio = avgCal > 0 ? (avgProt / avgCal) * 100.0 : 0;
                System.out.printf("%-15s %-6d %-10.2f %-10.2f %-10.2f %-14.2f%n",
                    e.getKey(), items.size(), avgCal, avgProt, avgFat, ratio);
            });

        System.out.println("\n--- Q6: Top 10 Highest Sugar Items & Calories ---");
        list.stream()
            .sorted((a, b) -> Double.compare(b.sugar, a.sugar))
            .limit(10)
            .forEach(f -> System.out.printf("%-14s | %-50s | %4.0fg sugar | %6.0f kcal%n",
                f.restaurant, f.item, f.sugar, f.calories));

        List<Food> salads = new ArrayList<>(), others = new ArrayList<>();
        for (Food f : list) {
            if (f.item.toLowerCase().contains("salad")) salads.add(f);
            else others.add(f);
        }
        System.out.println("\n--- Q7: Salad vs Non-Salad Comparison ---");
        System.out.printf("Salads (%d items)    -> Avg Cal: %.2f | Fat: %.2fg | Carbs: %.2fg | Protein: %.2fg%n",
            salads.size(),
            salads.stream().mapToDouble(x -> x.calories).average().orElse(0),
            salads.stream().mapToDouble(x -> x.totalFat).average().orElse(0),
            salads.stream().mapToDouble(x -> x.carbs).average().orElse(0),
            salads.stream().mapToDouble(x -> x.protein).average().orElse(0));
        System.out.printf("Non-Salad (%d items) -> Avg Cal: %.2f | Fat: %.2fg | Carbs: %.2fg | Protein: %.2fg%n",
            others.size(),
            others.stream().mapToDouble(x -> x.calories).average().orElse(0),
            others.stream().mapToDouble(x -> x.totalFat).average().orElse(0),
            others.stream().mapToDouble(x -> x.carbs).average().orElse(0),
            others.stream().mapToDouble(x -> x.protein).average().orElse(0));

        double maxCal = list.stream().mapToDouble(x -> x.calories).max().orElse(1);
        double maxFat = list.stream().mapToDouble(x -> x.totalFat).max().orElse(1);
        double maxSat = list.stream().mapToDouble(x -> x.satFat).max().orElse(1);
        double maxTrans = list.stream().mapToDouble(x -> x.transFat).max().orElse(1);
        double maxChol = list.stream().mapToDouble(x -> x.cholesterol).max().orElse(1);
        double maxSod = list.stream().mapToDouble(x -> x.sodium).max().orElse(1);

        for (Food f : list) {
            f.riskScore = (0.20 * (f.calories / maxCal)
                        + 0.15 * (f.totalFat / maxFat)
                        + 0.20 * (f.satFat / maxSat)
                        + 0.15 * (f.transFat / maxTrans)
                        + 0.15 * (f.cholesterol / maxChol)
                        + 0.15 * (f.sodium / maxSod)) * 100.0;
        }
        System.out.println("\n--- Q9: Top 10 Least Healthy Food Items (Health Risk Score) ---");
        list.stream()
            .sorted((a, b) -> Double.compare(b.riskScore, a.riskScore))
            .limit(10)
            .forEach(f -> System.out.printf("%-14s | %-48s | Risk Score: %.2f / 100%n",
                f.restaurant, f.item, f.riskScore));

        double minCal = list.stream().mapToDouble(x -> x.calories).min().orElse(0);
        double minFat = list.stream().mapToDouble(x -> x.totalFat).min().orElse(0);
        double maxSug = list.stream().mapToDouble(x -> x.sugar).max().orElse(1);
        double minSug = list.stream().mapToDouble(x -> x.sugar).min().orElse(0);
        double minSod = list.stream().mapToDouble(x -> x.sodium).min().orElse(0);
        double maxProt = list.stream().mapToDouble(x -> x.protein).max().orElse(1);
        double maxFib = list.stream().mapToDouble(x -> x.fiber).max().orElse(1);
        double maxVitA = list.stream().mapToDouble(x -> x.vitA).max().orElse(1);
        double maxVitC = list.stream().mapToDouble(x -> x.vitC).max().orElse(1);

        for (Food f : list) {
            double nCal = ((maxCal - f.calories) / (maxCal - minCal)) * 100.0;
            double nFat = ((maxFat - f.totalFat) / (maxFat - minFat)) * 100.0;
            double nSug = ((maxSug - f.sugar) / (maxSug - minSug)) * 100.0;
            double nSod = ((maxSod - f.sodium) / (maxSod - minSod)) * 100.0;
            double pProt = (f.protein / maxProt) * 100.0;
            double pFib = (f.fiber / maxFib) * 100.0;
            double pVitA = (f.vitA / maxVitA) * 100.0;
            double pVitC = (f.vitC / maxVitC) * 100.0;
            f.healthScore = 0.15 * nCal + 0.15 * nFat + 0.10 * nSug + 0.10 * nSod
                          + 0.20 * pProt + 0.15 * pFib + 0.075 * pVitA + 0.075 * pVitC;
        }
        System.out.println("\n--- Q10: Overall Menu Healthiness Ranking by Restaurant ---");
        byRest.entrySet().stream()
            .sorted((a, b) -> Double.compare(
                b.getValue().stream().mapToDouble(x -> x.healthScore).average().orElse(0),
                a.getValue().stream().mapToDouble(x -> x.healthScore).average().orElse(0)))
            .forEach(e -> {
                double avgH = e.getValue().stream().mapToDouble(x -> x.healthScore).average().orElse(0);
                System.out.printf("%-15s Overall Health Score: %.2f / 100%n", e.getKey(), avgH);
            });
    }
}