import java.util.UUID;

public class Item {
    private String id;
    private String type; // "LOST" or "FOUND"
    private String title;
    private String description;
    private String category;
    private String date; // YYYY-MM-DD
    private String location;
    private String contactInfo;
    private String status; // "ACTIVE" or "CLAIMED"

    // Constructor for creating a new item
    public Item(String type, String title, String description, String category, String date, String location, String contactInfo) {
        this.id = UUID.randomUUID().toString();
        this.type = type.toUpperCase();
        this.title = title;
        this.description = description;
        this.category = category;
        this.date = date;
        this.location = location;
        this.contactInfo = contactInfo;
        this.status = "ACTIVE";
    }

    // Constructor for loading an item from serialized data
    public Item(String id, String type, String title, String description, String category, String date, String location, String contactInfo, String status) {
        this.id = id;
        this.type = type.toUpperCase();
        this.title = title;
        this.description = description;
        this.category = category;
        this.date = date;
        this.location = location;
        this.contactInfo = contactInfo;
        this.status = status;
    }

    // Getters and Setters
    public String getId() { return id; }
    public String getType() { return type; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public String getContactInfo() { return contactInfo; }
    public void setContactInfo(String contactInfo) { this.contactInfo = contactInfo; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    // Serialization helper to convert object to pipe-delimited format
    public String serialize() {
        return escape(id) + "|" +
               escape(type) + "|" +
               escape(title) + "|" +
               escape(description) + "|" +
               escape(category) + "|" +
               escape(date) + "|" +
               escape(location) + "|" +
               escape(contactInfo) + "|" +
               escape(status);
    }

    // Deserialization helper to reconstruct object from pipe-delimited format
    public static Item deserialize(String serializedLine) {
        // Split by | but only when not preceded by an unescaped backslash.
        // For simplicity with Java's split, we can split by "|" with positive lookbehind/lookahead,
        // or just split manually to be highly robust. Let's do a robust split logic.
        String[] tokens = splitSerialized(serializedLine);
        if (tokens.length < 9) {
            throw new IllegalArgumentException("Invalid serialized item string: " + serializedLine);
        }
        return new Item(
            unescape(tokens[0]),
            unescape(tokens[1]),
            unescape(tokens[2]),
            unescape(tokens[3]),
            unescape(tokens[4]),
            unescape(tokens[5]),
            unescape(tokens[6]),
            unescape(tokens[7]),
            unescape(tokens[8])
        );
    }

    // String escape helpers to handle delimiters and newlines
    public static String escape(String value) {
        if (value == null) return "";
        return value.replace("\\", "\\\\").replace("|", "\\p").replace("\n", "\\n").replace("\r", "\\r");
    }

    public static String unescape(String value) {
        if (value == null) return "";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            if (c == '\\' && i + 1 < value.length()) {
                char next = value.charAt(i + 1);
                if (next == '\\') {
                    sb.append('\\');
                } else if (next == 'p') {
                    sb.append('|');
                } else if (next == 'n') {
                    sb.append('\n');
                } else if (next == 'r') {
                    sb.append('\r');
                } else {
                    sb.append('\\').append(next);
                }
                i++;
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    // Custom split function that respects escaping
    private static String[] splitSerialized(String line) {
        // Since we escape pipes, any raw "|" character in the line is a delimiter.
        // We can just use standard split with limit -1 to prevent trailing empty strings from being discarded.
        return line.split("\\|", -1);
    }

    @Override
    public String toString() {
        return String.format("[%s] ID: %s | Category: %s | Title: %s | Location: %s | Date: %s | Status: %s",
            type, id.substring(0, 8), category, title, location, date, status);
    }
}
