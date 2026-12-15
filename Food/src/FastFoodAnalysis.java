import java.io.*;
import java.util.*;

public class FastFoodAnalysis {
    static class Food {
        String restaurant, item, salad;
        double calories, calFat, totalFat, satFat, transFat, cholesterol, sodium, carbs, fiber, sugar, protein, vitA, vitC, calcium;
    }

    static List<String> parseCsvLine(String line) {
        List<String> out = new ArrayList<>();
        StringBuilder cur = new StringBuilder();
        boolean inQuotes = false;
        for (char c : line.toCharArray()) {
            if (c == '"') inQuotes = !inQuotes;
            else if (c == ',' && !inQuotes) { out.add(cur.toString().trim()); cur.setLength(0); }
            else cur.append(c);
        }
        out.add(cur.toString().trim());
        return out;
    }

    static double num(List<String> c, int idx) {
        if (idx < 0 || idx >= c.size()) return 0.0;
        try { return Double.parseDouble(c.get(idx).trim()); } catch (Exception e) { return 0.0; }
    }

    public static void main(String[] args) throws Exception {
        File csvFile = new File("Food/dataset/fastfood.csv");
        if (!csvFile.exists()) {
            System.out.println("INFO: Food/dataset/fastfood.csv not found yet. Place fastfood.csv in Food/dataset/ to run.");
            return;
        }
        List<Food> list = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(csvFile))) {
            String header = br.readLine();
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                List<String> c = parseCsvLine(line);
                if (c.size() < 14) continue;
                Food f = new Food();
                f.restaurant = c.get(0);
                f.item = c.get(1);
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
                f.salad = c.size() > 16 ? c.get(16) : "Other";
                list.add(f);
            }
        }
        System.out.println("=================================================================");
        System.out.println("   FAST FOOD NUTRITION ANALYSIS (Total Items Loaded: " + list.size() + ")");
        System.out.println("=================================================================");

        Map<String, List<Food>> byRest = new HashMap<>();
        for (Food f : list) byRest.computeIfAbsent(f.restaurant, k -> new ArrayList<>()).add(f);

        System.out.println("\n--- Q1, Q3, Q4, Q5 & Q8: Restaurant Nutritional Summary ---");
        System.out.printf("%-15s %-6s %-9s %-9s %-9s %-14s%n", "Restaurant", "Items", "AvgCal", "AvgProt", "AvgFat", "Prot/100kcal");
        byRest.entrySet().stream()
            .sorted((a, b) -> Integer.compare(b.getValue().size(), a.getValue().size()))
            .forEach(e -> {
                List<Food> items = e.getValue();
                double avgCal = items.stream().mapToDouble(x -> x.calories).average().orElse(0);
                double avgProt = items.stream().mapToDouble(x -> x.protein).average().orElse(0);
                double avgFat = items.stream().mapToDouble(x -> x.totalFat).average().orElse(0);
                double ratio = avgCal > 0 ? (avgProt / avgCal) * 100.0 : 0;
                System.out.printf("%-15s %-6d %-9.2f %-9.2f %-9.2f %-14.2f%n",
                    e.getKey(), items.size(), avgCal, avgProt, avgFat, ratio);
            });

        System.out.println("\n--- Q2: Top 10 Highest Calorie Items ---");
        list.stream()
            .sorted((a, b) -> Double.compare(b.calories, a.calories))
            .limit(10)
            .forEach(f -> System.out.printf("%-14s | %-48s | %.0f kcal%n", f.restaurant, f.item, f.calories));

        System.out.println("\n--- Q6: Top 5 Highest Sugar Items ---");
        list.stream()
            .sorted((a, b) -> Double.compare(b.sugar, a.sugar))
            .limit(5)
            .forEach(f -> System.out.printf("%-14s | %-48s | %.0fg sugar (%.0f kcal)%n", f.restaurant, f.item, f.sugar, f.calories));

        // Q7: Salad vs Other (parsed by item name containing "Salad")
        List<Food> salads = new ArrayList<>(), others = new ArrayList<>();
        for (Food f : list) {
            if (f.item.toLowerCase().contains("salad")) salads.add(f);
            else others.add(f);
        }
        System.out.println("\n--- Q7: Salad vs Non-Salad Comparison ---");
        System.out.printf("Salads (%d items)    -> Avg Cal: %.1f | Fat: %.1fg | Carbs: %.1fg | Protein: %.1fg%n",
            salads.size(),
            salads.stream().mapToDouble(x -> x.calories).average().orElse(0),
            salads.stream().mapToDouble(x -> x.totalFat).average().orElse(0),
            salads.stream().mapToDouble(x -> x.carbs).average().orElse(0),
            salads.stream().mapToDouble(x -> x.protein).average().orElse(0));
        System.out.printf("Non-Salad (%d items) -> Avg Cal: %.1f | Fat: %.1fg | Carbs: %.1fg | Protein: %.1fg%n",
            others.size(),
            others.stream().mapToDouble(x -> x.calories).average().orElse(0),
            others.stream().mapToDouble(x -> x.totalFat).average().orElse(0),
            others.stream().mapToDouble(x -> x.carbs).average().orElse(0),
            others.stream().mapToDouble(x -> x.protein).average().orElse(0));
    }
}
