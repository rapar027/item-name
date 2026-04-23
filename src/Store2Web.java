import java.io.*;
import java.util.*;
import java.util.regex.*;

public class Store2Web {

    public static void main(String[] args) throws IOException {
        String filePath = "/Users/ravi.parekh/Documents/personal/item_name/src/items";
        String outputPath = "/Users/ravi.parekh/Documents/personal/item_name/src/items_output";

        Set<String> brands = new HashSet<>(Arrays.asList(
                "Aashirvaad", "AHMED", "Anil", "ANM", "Annam", "ASH", "Ashoka", "BIK", "Bikaji",
                "Bikano", "BKJ", "BKN", "Britannia", "Charlee", "Chings", "Chitale", "Crown",
                "Daawat", "Dabur", "Dairy Valley", "Desi", "DV", "EVE", "Everest", "Famous",
                "Haldiram", "Heera", "Himalaya", "HR", "HRS", "IG", "Indiska", "Kaalar", "Kalra",
                "KLR", "Laziza", "LIV", "MDH", "MTR", "Natco", "NATIONAL", "Nestle", "Nitya", "NTY",
                "Parle", "Patak", "Patanjali", "Pillsbury", "Pringles", "Priya", "REGAL",
                "Shan", "SHAN", "SHN", "TATA", "Telugu", "TF", "TRS", "Vatika"
        ));

        Map<String, String> brandAliases = new HashMap<>();
        brandAliases.put("TF", "Telugu");
        brandAliases.put("EVE", "Everest");
        brandAliases.put("SHAAN", "Shan");
        brandAliases.put("DV", "Dairy Valley");
        brandAliases.put("HR", "Haldiram");
        brandAliases.put("BKJ", "Bikaji");
        brandAliases.put("BIK", "Bikano");
        brandAliases.put("BKN", "Bikano");
        brandAliases.put("IG", "Indian Gate");

        // Sort longest-first to avoid partial brand matches (e.g. "Pataks" before "Patak")
        List<String> sortedBrands = new ArrayList<>(brands);
        sortedBrands.sort((a, b) -> b.length() - a.length());

        // ✅ Fixed: supports decimals like 1.5kg, 500ml, 200G
        Pattern weightPattern = Pattern.compile("(?i)^\\d+(\\.\\d+)?\\s*(g|kg|ml|l|k|gram)$");

        List<String> results = new ArrayList<>();

        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;

                String[] parts = line.split("\\|", -1);

                String name  = parts.length > 0 ? parts[0].trim() : "";
                String col2  = parts.length > 1 ? parts[1].trim() : "";
                String col3  = parts.length > 2 ? parts[2].trim() : "";

                String brand  = "";
                String weight = "";

                // --- Resolve col2 ---
                if (!col2.isEmpty()) {
                    if (brands.contains(col2)) {
                        brand  = col2;
                        weight = col3;
                    } else if (weightPattern.matcher(col2).matches()) {
                        // col2 is a weight, brand was omitted
                        weight = col2;
                    } else {
                        // Unknown — treat as brand
                        brand  = col2;
                        weight = col3;
                    }
                }

                // --- Extract brand from name prefix if not already found ---
                if (brand.isEmpty()) {
                    for (String b : sortedBrands) {
                        if (name.toLowerCase().startsWith(b.toLowerCase() + " ")) {
                            brand = b;
                            name  = name.substring(b.length()).trim();
                            break;
                        }
                    }
                }

                // --- Normalize brand alias ---
                brand = normalizeBrand(brand, brandAliases);

                // --- Clean stray leading/trailing hyphens or spaces from name ---
                name = name.replaceAll("^[\\s\\-]+|[\\s\\-]+$", "").trim();

                // --- Apply camel case ---
                brand  = toCamelCase(brand);
                name   = toCamelCase(name);
                weight = weight.toLowerCase(); // weights like 200g, 1.5kg

                // --- Build output ---
                StringJoiner sj = new StringJoiner(" - ");
                if (!brand.isEmpty())  sj.add(brand);
                if (!name.isEmpty())   sj.add(name);
                if (!weight.isEmpty()) sj.add(weight);

                results.add(sj.toString());
            }
        }

        // --- Print to console ---
        results.forEach(System.out::println);

        // --- Write to output file ---
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(outputPath))) {
            for (String result : results) {
                bw.write(result);
                bw.newLine();
            }
        }

        System.out.println("\nDone! Output written to: " + outputPath);
    }

    private static String normalizeBrand(String brand, Map<String, String> brandAliases) {
        if (brand == null || brand.isBlank()) return "";
        return brandAliases.getOrDefault(brand.trim().toUpperCase(), brand.trim());
    }

    /**
     * Converts a string to Title/Camel Case.
     * Preserves known uppercase abbreviations like HEERA, MDH, TRS etc.
     * e.g. "mint chutney" -> "Mint Chutney"
     *      "POWER ADE"    -> "Power Ade"
     *      "VitaminWell"  -> "Vitaminwell"  (already mixed — capitalise first only)
     */
    private static String toCamelCase(String input) {
        if (input == null || input.isBlank()) return "";

        // Words that should stay fully uppercase
        Set<String> keepUpper = new HashSet<>(Arrays.asList(
                "MDH", "TRS", "MTR", "KLR", "TATA", "ANM", "HRS", "HEERA",
                "ASH", "SHN", "DV", "BKN", "BIK", "BKJ", "IG", "TF", "EVE",
                "AHMED", "REGAL", "NATIONAL", "NOCCO"
        ));

        String[] words = input.split("\\s+");
        StringBuilder sb = new StringBuilder();

        for (String word : words) {
            if (sb.length() > 0) sb.append(" ");
            if (keepUpper.contains(word.toUpperCase())) {
                sb.append(word.toUpperCase());
            } else {
                sb.append(Character.toUpperCase(word.charAt(0)));
                sb.append(word.substring(1).toLowerCase());
            }
        }

        return sb.toString();
    }
}