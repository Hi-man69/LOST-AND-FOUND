import java.util.UUID;

public class Claim {
    private String claimId;
    private String itemId; // ID of the found item
    private String claimantName;
    private String claimantContact;
    private String proofOfOwnership;
    private String claimDate; // YYYY-MM-DD
    private String status; // "PENDING", "APPROVED", "REJECTED"

    // Constructor for creating a new claim
    public Claim(String itemId, String claimantName, String claimantContact, String proofOfOwnership, String claimDate) {
        this.claimId = UUID.randomUUID().toString();
        this.itemId = itemId;
        this.claimantName = claimantName;
        this.claimantContact = claimantContact;
        this.proofOfOwnership = proofOfOwnership;
        this.claimDate = claimDate;
        this.status = "PENDING";
    }

    // Constructor for loading a claim from serialized data
    public Claim(String claimId, String itemId, String claimantName, String claimantContact, String proofOfOwnership, String claimDate, String status) {
        this.claimId = claimId;
        this.itemId = itemId;
        this.claimantName = claimantName;
        this.claimantContact = claimantContact;
        this.proofOfOwnership = proofOfOwnership;
        this.claimDate = claimDate;
        this.status = status;
    }

    // Getters and Setters
    public String getClaimId() { return claimId; }
    public String getItemId() { return itemId; }
    public String getClaimantName() { return claimantName; }
    public void setClaimantName(String claimantName) { this.claimantName = claimantName; }
    public String getClaimantContact() { return claimantContact; }
    public void setClaimantContact(String claimantContact) { this.claimantContact = claimantContact; }
    public String getProofOfOwnership() { return proofOfOwnership; }
    public void setProofOfOwnership(String proofOfOwnership) { this.proofOfOwnership = proofOfOwnership; }
    public String getClaimDate() { return claimDate; }
    public void setClaimDate(String claimDate) { this.claimDate = claimDate; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    // Serialization helper to convert object to pipe-delimited format
    public String serialize() {
        return Item.escape(claimId) + "|" +
               Item.escape(itemId) + "|" +
               Item.escape(claimantName) + "|" +
               Item.escape(claimantContact) + "|" +
               Item.escape(proofOfOwnership) + "|" +
               Item.escape(claimDate) + "|" +
               Item.escape(status);
    }

    // Deserialization helper to reconstruct object from pipe-delimited format
    public static Claim deserialize(String serializedLine) {
        String[] tokens = serializedLine.split("\\|", -1);
        if (tokens.length < 7) {
            throw new IllegalArgumentException("Invalid serialized claim string: " + serializedLine);
        }
        return new Claim(
            Item.unescape(tokens[0]),
            Item.unescape(tokens[1]),
            Item.unescape(tokens[2]),
            Item.unescape(tokens[3]),
            Item.unescape(tokens[4]),
            Item.unescape(tokens[5]),
            Item.unescape(tokens[6])
        );
    }

    @Override
    public String toString() {
        return String.format("Claim ID: %s | Item ID: %s | Claimant: %s | Status: %s | Date: %s",
            claimId.substring(0, 8), itemId.substring(0, 8), claimantName, status, claimDate);
    }
}
