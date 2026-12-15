import java.io.*;
import java.util.*;

public class MobileSalesAnalysis {
    static class Mobile {
        String brand, model, color, fullName;
        double memory, storage, sellingPrice, originalPrice, discount, rating;
        int rTier;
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

    static double parseDoubleSafe(String s) {
        try { return Double.parseDouble(s.trim()); } catch (Exception e) { return -1; }
    }

    public static void main(String[] args) throws Exception {
        File csvFile = new File("MS/dataset/mobile_sales.csv");
        if (!csvFile.exists()) {
            System.out.println("ERROR: MS/dataset/mobile_sales.csv not found!");
            return;
        }
        List<Mobile> list = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(csvFile))) {
            String header = br.readLine();
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                List<String> c = parseCsvLine(line);
                if (c.size() < 10) continue;
                Mobile m = new Mobile();
                m.brand = c.get(0);
                m.model = c.get(1);
                m.color = c.get(2);
                m.fullName = c.get(3);
                m.memory = parseDoubleSafe(c.get(4));
                m.storage = parseDoubleSafe(c.get(5));
                m.sellingPrice = parseDoubleSafe(c.get(6));
                m.originalPrice = parseDoubleSafe(c.get(7));
                m.discount = parseDoubleSafe(c.get(8));
                m.rating = parseDoubleSafe(c.get(9));
                m.rTier = c.size() > 10 ? (int) parseDoubleSafe(c.get(10)) : 0;
                list.add(m);
            }
        }
        System.out.println("=================================================================");
        System.out.println("   MOBILE SALES ANALYSIS (Total Records Loaded: " + list.size() + ")");
        System.out.println("=================================================================");

        // Q1: Unique models per brand
        Map<String, Set<String>> brandModels = new HashMap<>();
        Map<String, List<Mobile>> byBrand = new HashMap<>();
        for (Mobile m : list) {
            brandModels.computeIfAbsent(m.brand, k -> new HashSet<>()).add(m.model);
            byBrand.computeIfAbsent(m.brand, k -> new ArrayList<>()).add(m);
        }
        System.out.println("\n--- Q1: Top 10 Brands by Unique Models ---");
        brandModels.entrySet().stream()
            .sorted((a, b) -> Integer.compare(b.getValue().size(), a.getValue().size()))
            .limit(10)
            .forEach(e -> System.out.printf("%-15s Unique Models: %-4d | Listings: %d%n",
                e.getKey(), e.getValue().size(), byBrand.get(e.getKey()).size()));

        // Q2: Top 10 models by selling price
        System.out.println("\n--- Q2: Top 10 Mobile Models by Selling Price ---");
        Map<String, Double> maxModelPrice = new HashMap<>();
        for (Mobile m : list) {
            String key = m.brand + " | " + m.model;
            maxModelPrice.put(key, Math.max(maxModelPrice.getOrDefault(key, 0.0), m.sellingPrice));
        }
        maxModelPrice.entrySet().stream()
            .sorted((a, b) -> Double.compare(b.getValue(), a.getValue()))
            .limit(10)
            .forEach(e -> System.out.printf("%-35s Rs. %.0f%n", e.getKey(), e.getValue()));

        // Q3, Q4, Q5: Brand averages
        System.out.println("\n--- Q3, Q4 & Q5: Brand Average Price, Discount & Rating ---");
        System.out.printf("%-15s %-12s %-12s %-10s%n", "Brand", "AvgPrice", "AvgDiscount", "AvgRating");
        byBrand.entrySet().stream()
            .sorted((a, b) -> Double.compare(
                b.getValue().stream().mapToDouble(x -> x.sellingPrice).average().orElse(0),
                a.getValue().stream().mapToDouble(x -> x.sellingPrice).average().orElse(0)))
            .forEach(e -> {
                double avgP = e.getValue().stream().mapToDouble(x -> x.sellingPrice).average().orElse(0);
                double avgD = e.getValue().stream().mapToDouble(x -> x.discount).average().orElse(0);
                double avgR = e.getValue().stream().mapToDouble(x -> x.rating).average().orElse(0);
                System.out.printf("%-15s %-12.2f %-12.2f %-10.2f%n", e.getKey(), avgP, avgD, avgR);
            });

        // Q6: Storage vs Avg Price
        System.out.println("\n--- Q6: Storage Capacity vs Average Selling Price ---");
        Set<Double> stdStor = new HashSet<>(Arrays.asList(16.0, 32.0, 64.0, 128.0, 256.0, 512.0));
        Map<Double, List<Mobile>> byStorage = new TreeMap<>();
        for (Mobile m : list) if (stdStor.contains(m.storage)) byStorage.computeIfAbsent(m.storage, k -> new ArrayList<>()).add(m);
        for (Map.Entry<Double, List<Mobile>> e : byStorage.entrySet()) {
            double avgP = e.getValue().stream().mapToDouble(x -> x.sellingPrice).average().orElse(0);
            System.out.printf("%4.0f GB -> Count: %-4d | Avg Price: Rs. %.2f%n", e.getKey(), e.getValue().size(), avgP);
        }

        // Q7: Top 10 Discount Models
        System.out.println("\n--- Q7: Top 10 Models by Highest Discount Amount ---");
        list.stream()
            .sorted((a, b) -> Double.compare(b.discount, a.discount))
            .limit(10)
            .forEach(m -> {
                double pct = m.originalPrice > 0 ? (m.discount / m.originalPrice) * 100.0 : 0.0;
                System.out.printf("%-30s Discount: Rs. %8.0f (%.2f%% off Rs. %.0f)%n",
                    m.brand + " " + m.model, m.discount, pct, m.originalPrice);
            });

        // Q8: Memory + Storage Combinations
        System.out.println("\n--- Q8: Top RAM + Storage Combinations (Count >= 20) ---");
        Map<String, List<Mobile>> byCombo = new HashMap<>();
        for (Mobile m : list) {
            if (m.memory > 0 && m.storage > 0) {
                String combo = String.format("%.0fGB RAM + %.0fGB Storage", m.memory, m.storage);
                byCombo.computeIfAbsent(combo, k -> new ArrayList<>()).add(m);
            }
        }
        byCombo.entrySet().stream()
            .filter(e -> e.getValue().size() >= 20)
            .sorted((a, b) -> Integer.compare(b.getValue().size(), a.getValue().size()))
            .forEach(e -> {
                double avgP = e.getValue().stream().mapToDouble(x -> x.sellingPrice).average().orElse(0);
                double avgR = e.getValue().stream().mapToDouble(x -> x.rating).average().orElse(0);
                System.out.printf("%-26s Count: %-4d | Avg Price: Rs. %8.2f | Avg Rating: %.2f%n",
                    e.getKey(), e.getValue().size(), avgP, avgR);
            });

        // Q9: Value-for-Money Score
        System.out.println("\n--- Q9: Top 10 Value-for-Money Mobile Models ---");
        double maxP = list.stream().mapToDouble(m -> m.sellingPrice).max().orElse(1);
        double minP = list.stream().filter(m -> m.sellingPrice > 0).mapToDouble(m -> m.sellingPrice).min().orElse(0);
        double maxS = list.stream().mapToDouble(m -> m.storage).max().orElse(1);
        double maxM = list.stream().mapToDouble(m -> m.memory).max().orElse(1);
        Map<String, Double> bestModelScore = new HashMap<>();
        for (Mobile m : list) {
            if (m.rating <= 0 || m.sellingPrice <= 0) continue;
            double rNorm = (m.rating / 5.0) * 100.0;
            double affordNorm = ((maxP - m.sellingPrice) / (maxP - minP)) * 100.0;
            double discPct = m.originalPrice > 0 ? Math.min(100.0, (m.discount / m.originalPrice) * 100.0) : 0;
            double storNorm = (Math.min(m.storage, maxS) / maxS) * 100.0;
            double memNorm = (Math.min(m.memory, maxM) / maxM) * 100.0;
            double score = 0.30 * rNorm + 0.25 * affordNorm + 0.20 * discPct + 0.15 * storNorm + 0.10 * memNorm;
            String key = m.brand + " " + m.model;
            bestModelScore.put(key, Math.max(bestModelScore.getOrDefault(key, 0.0), score));
        }
        bestModelScore.entrySet().stream()
            .sorted((a, b) -> Double.compare(b.getValue(), a.getValue()))
            .limit(10)
            .forEach(e -> System.out.printf("%-32s Value Score: %.2f / 100%n", e.getKey(), e.getValue()));

        // Q10: Good Product Summary (Rating >= 4.3)
        long goodCount = list.stream().filter(m -> m.rating >= 4.3).count();
        System.out.printf("\n--- Q10: Good Product Classification (Rating >= 4.3) ---\nTotal Good Products: %d / %d (%.2f%%)%n",
            goodCount, list.size(), (goodCount * 100.0) / list.size());
    }
}
