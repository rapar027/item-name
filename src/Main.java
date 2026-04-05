import java.io.*;
import java.util.*;
import java.util.regex.*;

public class Main {

    public static void main(String[] args) {
        String filePath = "/Users/ravi.parekh/Documents/personal/item_name/src/items";

        // Your known brands
        Set<String> brands = new HashSet<>(Arrays.asList(
                "Everest","Dairy Valley","Himalaya","Shan","Kalra","Nitya","Parle","Telugu", "Annam", "Crown","Dabur", "Charlee", "Anil","Chitale","Britannia","Pringles","KLR","TATA", "ANM", "HRS", "HEERA","Indiska","ASH","Laziza","SHN","Desi","Ashoka", "HR", "LIV",
                "Pataks","Patak","Daawat","Famous","KAALAR","DV","Natco","Aashirvaad","BKN", "Bikano","BIK", "Bikaji","Haldiram", "MTR", "TRS","BKJ", "IG","TF", "MDH", "EVE", "AHMED","REGAL","NATIONAL","SHAN","REGAL","Nestle", "NTY", "Priya", "Pillsbury"
        ));

        // Weight pattern (g, kg, ml, l, etc.)
        Pattern weightPattern = Pattern.compile("(?i)\\b\\d+\\s*(g|kg|ml|l|k|gram)\\b");

        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;

            while ((line = br.readLine()) != null) {

                String[] parts = line.split("-");
                String name = "";
                String brand = "";
                String weight = "";

                for (String part : parts) {
                    part = part.trim();

                    if (part.isEmpty()) continue;

                    // Check if it's a brand
                    if (brands.contains(part)) {
                        brand = part;
                    }
                    // Check if it's weight
                    else if (weightPattern.matcher(part).find()) {
                        weight = part;
                    }
                    // Otherwise assume it's name
                    else {
                        if (!name.isEmpty()) {
                            name += " " + part;
                        } else {
                            name = part;
                        }
                    }
                }

                // Extra logic: detect brand inside name (only if brand not yet found)
                if (brand.isEmpty()) for (String b : brands) {
                    Pattern brandPattern = Pattern.compile("(?i)(^|\\s|-)" + Pattern.quote(b) + "(\\s|-|$)");
                    Matcher matcher = brandPattern.matcher(name);

                    if (matcher.find()) {
                        brand = b;

                        // remove only the exact brand match
                        name = name.replaceAll("(?i)(^|\\s|-)" + Pattern.quote(b) + "(\\s|-|$)", " ").trim();

                        break;
                    }
                }

                String output = (brand.isEmpty() ? "" : brand + " - ") + name + " - " + weight;

                System.out.println(output);
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}