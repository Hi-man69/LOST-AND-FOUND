import java.io.File;
import java.util.List;

public class SystemTest {
    public static void main(String[] args) {
        System.out.println("==================================================");
        System.out.println("    RUNNING INTEGRATION TESTS FOR LOST & FOUND    ");
        System.out.println("==================================================");

        try {
            // Clean up any test database files from prior runs
            new File("items_db.txt").delete();
            new File("claims_db.txt").delete();

            testSerialization();
            testMatcher();
            testSystemFlowAndPersistence();

            System.out.println("\n==================================================");
            System.out.println("         ALL TESTS COMPLETED SUCCESSFULLY!        ");
            System.out.println("==================================================");

            // Clean up database files to keep workspace clean
            new File("items_db.txt").delete();
            new File("claims_db.txt").delete();
        } catch (Exception e) {
            System.err.println("\nTEST SUITE FAILED:");
            e.printStackTrace();
            System.exit(1);
        }
    }

    private static void testSerialization() {
        System.out.print("Testing Item Serialization & Deserialization... ");
        Item original = new Item("LOST", "iPhone 13 Pro", "Blue color, cracked screen | case", "Electronics", "2026-07-14", "Starbucks", "John, 555-0199");
        String serialized = original.serialize();
        Item deserialized = Item.deserialize(serialized);

        assertEquals(original.getId(), deserialized.getId());
        assertEquals(original.getType(), deserialized.getType());
        assertEquals(original.getTitle(), deserialized.getTitle());
        assertEquals(original.getDescription(), deserialized.getDescription());
        assertEquals(original.getCategory(), deserialized.getCategory());
        assertEquals(original.getDate(), deserialized.getDate());
        assertEquals(original.getLocation(), deserialized.getLocation());
        assertEquals(original.getContactInfo(), deserialized.getContactInfo());
        assertEquals(original.getStatus(), deserialized.getStatus());
        System.out.println("PASSED");
    }

    private static void testMatcher() {
        System.out.print("Testing Matcher Algorithm... ");
        // 1. Items of same type shouldn't match
        Item lost1 = new Item("LOST", "Black Wallet", "Leather wallet with visa card", "Wallet/Purse", "2026-07-14", "Central Park", "Alice");
        Item lost2 = new Item("LOST", "Black Wallet", "Leather wallet with visa card", "Wallet/Purse", "2026-07-14", "Central Park", "Bob");
        assertEquals(0.0, Matcher.calculateMatchScore(lost1, lost2));

        // 2. High match score
        Item found1 = new Item("FOUND", "Found Leather Black Wallet", "Contains some credit cards", "Wallet/Purse", "2026-07-14", "Central Park Bench", "Charlie");
        double scoreHigh = Matcher.calculateMatchScore(lost1, found1);
        assertTrue(scoreHigh >= 50.0, "Score should be high for similar wallet: " + scoreHigh);

        // 3. Low match score (different category, different keywords)
        Item found2 = new Item("FOUND", "Gold ring", "Engagement ring, diamonds", "Jewelry/Watch", "2026-07-14", "Subway Station", "Dave");
        double scoreLow = Matcher.calculateMatchScore(lost1, found2);
        assertTrue(scoreLow < 15.0, "Score should be very low for unrelated items: " + scoreLow);

        System.out.println("PASSED");
    }

    private static void testSystemFlowAndPersistence() {
        System.out.print("Testing System Operations & Persistence... ");
        LostAndFoundSystem sys = new LostAndFoundSystem();

        // Add items
        Item lost = new Item("LOST", "Keys", "Keyring with red keychain and house key", "Keys", "2026-07-10", "Library room 4", "Eve");
        Item found = new Item("FOUND", "Set of keys", "Has a red keychain", "Keys", "2026-07-11", "Library", "Frank");
        sys.addItem(lost);
        sys.addItem(found);

        // Verify matches
        List<LostAndFoundSystem.MatchResult> matches = sys.getMatches(lost);
        assertTrue(!matches.isEmpty(), "Matches should be found");
        assertEquals(found.getId(), matches.get(0).getItem().getId());

        // File claims
        Claim claim1 = new Claim(found.getId(), "Eve", "555-1234", "I lost my house key with a red plastic tag in the library", "2026-07-12");
        Claim claim2 = new Claim(found.getId(), "George", "555-5678", "Lost my keys near library entrance, no tag", "2026-07-12");
        sys.addClaim(claim1);
        sys.addClaim(claim2);

        // Verify claims query
        List<Claim> itemClaims = sys.getClaimsForItem(found.getId());
        assertEquals(2, itemClaims.size());

        // Approve claim1
        boolean approved = sys.approveClaim(claim1);
        assertTrue(approved, "Claim approval should succeed");

        // Verify state transitions
        assertEquals("APPROVED", claim1.getStatus());
        assertEquals("REJECTED", claim2.getStatus());
        assertEquals("CLAIMED", found.getStatus());

        // Save data explicitly
        sys.saveData();

        // Reload data into a fresh system instance to test persistence
        LostAndFoundSystem freshSys = new LostAndFoundSystem();
        Item loadedLost = freshSys.findItemById(lost.getId());
        Item loadedFound = freshSys.findItemById(found.getId());
        Claim loadedClaim1 = freshSys.findClaimById(claim1.getClaimId());
        Claim loadedClaim2 = freshSys.findClaimById(claim2.getClaimId());

        assertNotNull(loadedLost, "Lost item should be loaded");
        assertNotNull(loadedFound, "Found item should be loaded");
        assertEquals("CLAIMED", loadedFound.getStatus());
        assertNotNull(loadedClaim1, "Claim 1 should be loaded");
        assertEquals("APPROVED", loadedClaim1.getStatus());
        assertNotNull(loadedClaim2, "Claim 2 should be loaded");
        assertEquals("REJECTED", loadedClaim2.getStatus());

        System.out.println("PASSED");
    }

    private static void assertEquals(Object expected, Object actual) {
        if (!expected.equals(actual)) {
            throw new AssertionError("Expected '" + expected + "' but got '" + actual + "'");
        }
    }

    private static void assertEquals(double expected, double actual) {
        if (Math.abs(expected - actual) > 0.0001) {
            throw new AssertionError("Expected " + expected + " but got " + actual);
        }
    }

    private static void assertTrue(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    private static void assertTrue(boolean condition) {
        assertTrue(condition, "Condition expected to be true");
    }

    private static void assertNotNull(Object obj, String message) {
        if (obj == null) {
            throw new AssertionError(message);
        }
    }
}
