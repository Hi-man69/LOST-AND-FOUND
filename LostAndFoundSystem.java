import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class LostAndFoundSystem {
    private List<Item> items;
    private List<Claim> claims;
    private final String itemsFile = "items_db.txt";
    private final String claimsFile = "claims_db.txt";

    public LostAndFoundSystem() {
        this.items = new ArrayList<>();
        this.claims = new ArrayList<>();
        loadData();
    }

    public List<Item> getItems() {
        return items;
    }

    public List<Claim> getClaims() {
        return claims;
    }

    // Add a new item and auto-check for matches
    public void addItem(Item item) {
        items.add(item);
        saveData();
    }

    // Retrieve potential matches for a given item
    public List<MatchResult> getMatches(Item targetItem) {
        List<MatchResult> matches = new ArrayList<>();
        for (Item other : items) {
            // Compare only active items of the opposite type
            if (other.getStatus().equalsIgnoreCase("ACTIVE") && !other.getId().equals(targetItem.getId())) {
                double score = Matcher.calculateMatchScore(targetItem, other);
                if (score >= 25.0) { // Threshold for a potential match
                    matches.add(new MatchResult(other, score));
                }
            }
        }
        // Sort descending by score
        matches.sort((a, b) -> Double.compare(b.getScore(), a.getScore()));
        return matches;
    }

    // Add a claim
    public void addClaim(Claim claim) {
        claims.add(claim);
        saveData();
    }

    // Find item by ID or short ID (first 8 chars)
    public Item findItemById(String searchId) {
        for (Item item : items) {
            if (item.getId().equalsIgnoreCase(searchId) || 
                (item.getId().length() >= 8 && item.getId().substring(0, 8).equalsIgnoreCase(searchId))) {
                return item;
            }
        }
        return null;
    }

    // Find claim by ID or short ID
    public Claim findClaimById(String searchId) {
        for (Claim claim : claims) {
            if (claim.getClaimId().equalsIgnoreCase(searchId) || 
                (claim.getClaimId().length() >= 8 && claim.getClaimId().substring(0, 8).equalsIgnoreCase(searchId))) {
                return claim;
            }
        }
        return null;
    }

    // Find claims for a specific item
    public List<Claim> getClaimsForItem(String itemId) {
        List<Claim> itemClaims = new ArrayList<>();
        for (Claim claim : claims) {
            if (claim.getItemId().equalsIgnoreCase(itemId)) {
                itemClaims.add(claim);
            }
        }
        return itemClaims;
    }

    // Process/Approve a claim
    public boolean approveClaim(Claim claim) {
        Item item = findItemById(claim.getItemId());
        if (item == null) {
            return false;
        }

        // Set claim to approved
        claim.setStatus("APPROVED");
        
        // Update item status to CLAIMED (for found items) or RESOLVED (for lost items)
        item.setStatus("CLAIMED");

        // Automatically reject all other pending claims for this item
        for (Claim other : claims) {
            if (other.getItemId().equalsIgnoreCase(item.getId()) && !other.getClaimId().equals(claim.getClaimId())) {
                if (other.getStatus().equalsIgnoreCase("PENDING")) {
                    other.setStatus("REJECTED");
                }
            }
        }

        saveData();
        return true;
    }

    // Reject a claim
    public void rejectClaim(Claim claim) {
        claim.setStatus("REJECTED");
        saveData();
    }

    // Search and filter items
    public List<Item> searchItems(String keyword, String category, String type, String status) {
        List<Item> results = new ArrayList<>();
        for (Item item : items) {
            boolean matchesKeyword = keyword == null || keyword.isEmpty() ||
                item.getTitle().toLowerCase().contains(keyword.toLowerCase()) ||
                item.getDescription().toLowerCase().contains(keyword.toLowerCase()) ||
                item.getLocation().toLowerCase().contains(keyword.toLowerCase());

            boolean matchesCategory = category == null || category.isEmpty() || category.equalsIgnoreCase("All") ||
                item.getCategory().equalsIgnoreCase(category);

            boolean matchesType = type == null || type.isEmpty() || type.equalsIgnoreCase("All") ||
                item.getType().equalsIgnoreCase(type);

            boolean matchesStatus = status == null || status.isEmpty() || status.equalsIgnoreCase("All") ||
                item.getStatus().equalsIgnoreCase(status);

            if (matchesKeyword && matchesCategory && matchesType && matchesStatus) {
                results.add(item);
            }
        }
        return results;
    }

    // Load data from text file
    private void loadData() {
        items.clear();
        claims.clear();

        File itemF = new File(itemsFile);
        if (itemF.exists()) {
            try (BufferedReader br = new BufferedReader(new InputStreamReader(new FileInputStream(itemF), StandardCharsets.UTF_8))) {
                String line;
                while ((line = br.readLine()) != null) {
                    if (line.trim().isEmpty()) continue;
                    try {
                        items.add(Item.deserialize(line));
                    } catch (Exception e) {
                        System.err.println("Warning: Skipping corrupted item line: " + line);
                    }
                }
            } catch (IOException e) {
                System.err.println("Error reading items database: " + e.getMessage());
            }
        }

        File claimF = new File(claimsFile);
        if (claimF.exists()) {
            try (BufferedReader br = new BufferedReader(new InputStreamReader(new FileInputStream(claimF), StandardCharsets.UTF_8))) {
                String line;
                while ((line = br.readLine()) != null) {
                    if (line.trim().isEmpty()) continue;
                    try {
                        claims.add(Claim.deserialize(line));
                    } catch (Exception e) {
                        System.err.println("Warning: Skipping corrupted claim line: " + line);
                    }
                }
            } catch (IOException e) {
                System.err.println("Error reading claims database: " + e.getMessage());
            }
        }
    }

    // Save data to text file
    public void saveData() {
        try (PrintWriter pw = new PrintWriter(new OutputStreamWriter(new FileOutputStream(itemsFile), StandardCharsets.UTF_8))) {
            for (Item item : items) {
                pw.println(item.serialize());
            }
        } catch (IOException e) {
            System.err.println("Error saving items database: " + e.getMessage());
        }

        try (PrintWriter pw = new PrintWriter(new OutputStreamWriter(new FileOutputStream(claimsFile), StandardCharsets.UTF_8))) {
            for (Claim claim : claims) {
                pw.println(claim.serialize());
            }
        } catch (IOException e) {
            System.err.println("Error saving claims database: " + e.getMessage());
        }
    }

    // Generate system stats report as String
    public String getStatisticsReport() {
        int totalLost = 0;
        int resolvedLost = 0;
        int totalFound = 0;
        int claimedFound = 0;
        int pendingClaims = 0;
        int approvedClaims = 0;

        for (Item item : items) {
            if (item.getType().equalsIgnoreCase("LOST")) {
                totalLost++;
                if (item.getStatus().equalsIgnoreCase("CLAIMED")) {
                    resolvedLost++;
                }
            } else if (item.getType().equalsIgnoreCase("FOUND")) {
                totalFound++;
                if (item.getStatus().equalsIgnoreCase("CLAIMED")) {
                    claimedFound++;
                }
            }
        }

        for (Claim claim : claims) {
            if (claim.getStatus().equalsIgnoreCase("PENDING")) {
                pendingClaims++;
            } else if (claim.getStatus().equalsIgnoreCase("APPROVED")) {
                approvedClaims++;
            }
        }

        StringBuilder sb = new StringBuilder();
        sb.append("==================================================\n");
        sb.append("         SYSTEM STATISTICS & METRICS            \n");
        sb.append("==================================================\n");
        sb.append(String.format("Total Items Reported   : %d\n", items.size()));
        sb.append(String.format("  - Lost Items Reports : %d (Resolved/Returned: %d)\n", totalLost, resolvedLost));
        sb.append(String.format("  - Found Items Reports: %d (Claimed/Resolved: %d)\n", totalFound, claimedFound));
        sb.append(String.format("Total Claims Filed     : %d\n", claims.size()));
        sb.append(String.format("  - Pending Review     : %d\n", pendingClaims));
        sb.append(String.format("  - Approved Claims    : %d\n", approvedClaims));
        sb.append("--------------------------------------------------\n");
        double successRate = totalFound == 0 ? 0.0 : ((double) claimedFound / totalFound) * 100.0;
        sb.append(String.format("Found Item Return Rate : %.1f%%\n", successRate));
        sb.append("==================================================\n");
        return sb.toString();
    }

    // Export a comprehensive summary report
    public void exportHumanReadableReport(String filename) throws IOException {
        try (PrintWriter pw = new PrintWriter(new OutputStreamWriter(new FileOutputStream(filename), StandardCharsets.UTF_8))) {
            pw.println("==========================================================================");
            pw.println("                LOST AND FOUND SYSTEM COMPREHENSIVE REPORT                ");
            pw.println("==========================================================================");
            pw.println("Generated Date: " + java.time.LocalDateTime.now());
            pw.println();
            pw.print(getStatisticsReport());
            pw.println();
            pw.println("--- ACTIVE LOST ITEMS ---");
            boolean hasLost = false;
            for (Item item : items) {
                if (item.getType().equals("LOST") && item.getStatus().equals("ACTIVE")) {
                    pw.printf("ID: %s | %s | Category: %s | Loc: %s | Date: %s | Contact: %s\n",
                        item.getId().substring(0, 8), item.getTitle(), item.getCategory(), item.getLocation(), item.getDate(), item.getContactInfo());
                    pw.println("  Description: " + item.getDescription());
                    pw.println();
                    hasLost = true;
                }
            }
            if (!hasLost) pw.println("None\n");

            pw.println("--- ACTIVE FOUND ITEMS (UNCLAIMED) ---");
            boolean hasFound = false;
            for (Item item : items) {
                if (item.getType().equals("FOUND") && item.getStatus().equals("ACTIVE")) {
                    pw.printf("ID: %s | %s | Category: %s | Loc: %s | Date: %s | Contact: %s\n",
                        item.getId().substring(0, 8), item.getTitle(), item.getCategory(), item.getLocation(), item.getDate(), item.getContactInfo());
                    pw.println("  Description: " + item.getDescription());
                    pw.println();
                    hasFound = true;
                }
            }
            if (!hasFound) pw.println("None\n");

            pw.println("--- RECENT CLAIMS ---");
            if (claims.isEmpty()) {
                pw.println("None\n");
            } else {
                for (Claim claim : claims) {
                    Item item = findItemById(claim.getItemId());
                    pw.printf("Claim ID: %s | Item: %s (%s) | Claimant: %s | Date: %s | Status: %s\n",
                        claim.getClaimId().substring(0, 8), 
                        (item != null ? item.getTitle() : "Unknown"),
                        claim.getItemId().substring(0, 8),
                        claim.getClaimantName(), claim.getClaimDate(), claim.getStatus());
                    pw.println("  Proof: " + claim.getProofOfOwnership());
                    pw.println();
                }
            }
        }
    }

    // Helper class to encapsulate matching results
    public static class MatchResult {
        private final Item item;
        private final double score;

        public MatchResult(Item item, double score) {
            this.item = item;
            this.score = score;
        }

        public Item getItem() { return item; }
        public double getScore() { return score; }
    }
}
