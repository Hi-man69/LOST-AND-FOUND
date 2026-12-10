import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

public class LostAndFoundGUI extends JFrame {
    private final LostAndFoundSystem system;
    
    // Core color system
    private static final Color COLOR_BG_DARK = new Color(15, 23, 42);     // Slate 900
    private static final Color COLOR_BG_CARD = new Color(30, 41, 59);     // Slate 800
    private static final Color COLOR_BG_SIDEBAR = new Color(11, 15, 25);   // Slate 950
    private static final Color COLOR_BG_INPUT = new Color(51, 65, 85);     // Slate 700
    private static final Color COLOR_ACCENT = new Color(99, 102, 241);     // Indigo 500
    private static final Color COLOR_ACCENT_HOVER = new Color(79, 70, 229); // Indigo 600
    private static final Color COLOR_TEXT_MAIN = new Color(248, 250, 252); // Slate 50
    private static final Color COLOR_TEXT_MUTED = new Color(148, 163, 184); // Slate 400
    private static final Color COLOR_SUCCESS = new Color(16, 185, 129);    // Emerald 500
    private static final Color COLOR_DANGER = new Color(239, 68, 68);      // Red 500
    private static final Color COLOR_WARNING = new Color(245, 158, 11);    // Amber 500
    private static final Color COLOR_BORDER = new Color(71, 85, 105);      // Slate 600

    private static final String[] CATEGORIES = {
        "Electronics", "Wallet/Purse", "Keys", "Documents", 
        "Clothing", "Jewelry/Watch", "Bag/Backpack", "Other"
    };

    // GUI Layout Elements
    private JPanel cardPanel;
    private CardLayout cardLayout;
    private JPanel sidebarPanel;
    private final List<JButton> sidebarButtons = new ArrayList<>();
    private String activeCard = "Dashboard";

    // Dashboard widgets
    private JLabel kpiTotalItemsVal;
    private JLabel kpiActiveLostVal;
    private JLabel kpiActiveFoundVal;
    private JLabel kpiPendingClaimsVal;
    private JLabel kpiReturnRateVal;
    private DefaultTableModel recentItemsModel;
    private JTable recentItemsTable;

    // Report Form Components
    private JComboBox<String> formTypeCombo;
    private JTextField formTitleField;
    private JTextArea formDescArea;
    private JComboBox<String> formCategoryCombo;
    private JTextField formDateField;
    private JTextField formLocationField;
    private JTextField formContactField;

    // Search and View Components
    private JTextField searchKeywordField;
    private JComboBox<String> searchCategoryCombo;
    private JComboBox<String> searchTypeCombo;
    private JComboBox<String> searchStatusCombo;
    private DefaultTableModel itemsTableModel;
    private JTable itemsTable;
    private JButton fileClaimBtn;

    // Claims Components
    private DefaultTableModel claimsTableModel;
    private JTable claimsTable;
    private JTextArea claimDetailsPane;
    private JButton approveClaimBtn;
    private JButton rejectClaimBtn;
    private Claim selectedClaimForReview;

    // Logs Components
    private JTextArea auditLogArea;
    private JTextField exportFilenameField;

    public LostAndFoundGUI() {
        this.system = new LostAndFoundSystem();
        initializeFrame();
        createSidebar();
        createContentPanels();
        
        // Add layouts to Frame
        add(sidebarPanel, BorderLayout.WEST);
        add(cardPanel, BorderLayout.CENTER);
        
        // Log application start
        logEvent("Lost and Found GUI initialized successfully.");
        logEvent(String.format("Loaded %d items and %d claims from local databases.", 
                 system.getItems().size(), system.getClaims().size()));
        
        // Initial data refresh
        refreshAllData();
    }

    private void initializeFrame() {
        setTitle("Lost & Found Management Console");
        setSize(1080, 680);
        setMinimumSize(new Dimension(960, 600));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(COLOR_BG_DARK);
    }

    private void createSidebar() {
        sidebarPanel = new JPanel();
        sidebarPanel.setLayout(new BorderLayout());
        sidebarPanel.setBackground(COLOR_BG_SIDEBAR);
        sidebarPanel.setPreferredSize(new Dimension(240, getHeight()));
        sidebarPanel.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, COLOR_BORDER));

        // Header Panel (Logo/Branding)
        JPanel logoPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 25));
        logoPanel.setBackground(COLOR_BG_SIDEBAR);
        JLabel logoIcon = new JLabel("🔍");
        logoIcon.setFont(new Font("Segoe UI", Font.PLAIN, 28));
        JLabel logoText = new JLabel("Lost & Found");
        logoText.setFont(new Font("Segoe UI", Font.BOLD, 20));
        logoText.setForeground(COLOR_TEXT_MAIN);
        logoPanel.add(logoIcon);
        logoPanel.add(logoText);
        sidebarPanel.add(logoPanel, BorderLayout.NORTH);

        // Sidebar Navigation Links
        JPanel navPanel = new JPanel();
        navPanel.setLayout(new BoxLayout(navPanel, BoxLayout.Y_AXIS));
        navPanel.setBackground(COLOR_BG_SIDEBAR);
        navPanel.setBorder(new EmptyBorder(20, 15, 20, 15));

        String[] menuItems = {"Dashboard", "Report Item", "View & Search", "Claims Manager", "System Logs"};
        for (String item : menuItems) {
            JButton btn = createSidebarButton(item);
            navPanel.add(btn);
            navPanel.add(Box.createRigidArea(new Dimension(0, 10)));
            sidebarButtons.add(btn);
        }
        
        // Default highlighted button
        updateSidebarHighlight("Dashboard");

        sidebarPanel.add(navPanel, BorderLayout.CENTER);

        // Footer version info
        JPanel footerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 15));
        footerPanel.setBackground(COLOR_BG_SIDEBAR);
        JLabel versionText = new JLabel("v1.0.0 (Windows Native GUI)");
        versionText.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        versionText.setForeground(COLOR_TEXT_MUTED);
        footerPanel.add(versionText);
        sidebarPanel.add(footerPanel, BorderLayout.SOUTH);
    }

    private JButton createSidebarButton(String text) {
        JButton btn = new JButton(text);
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        btn.setMaximumSize(new Dimension(210, 42));
        btn.setPreferredSize(new Dimension(210, 42));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 0));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Interaction styles
        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (!activeCard.equalsIgnoreCase(text)) {
                    btn.setBackground(COLOR_BG_CARD);
                    btn.setForeground(COLOR_TEXT_MAIN);
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (!activeCard.equalsIgnoreCase(text)) {
                    btn.setBackground(COLOR_BG_SIDEBAR);
                    btn.setForeground(COLOR_TEXT_MUTED);
                }
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                switchCard(text);
            }
        });

        return btn;
    }

    private void updateSidebarHighlight(String activeName) {
        activeCard = activeName;
        for (JButton btn : sidebarButtons) {
            if (btn.getText().equalsIgnoreCase(activeName)) {
                btn.setBackground(COLOR_ACCENT);
                btn.setForeground(COLOR_TEXT_MAIN);
            } else {
                btn.setBackground(COLOR_BG_SIDEBAR);
                btn.setForeground(COLOR_TEXT_MUTED);
            }
        }
    }

    private void switchCard(String cardName) {
        updateSidebarHighlight(cardName);
        cardLayout.show(cardPanel, cardName);
        refreshAllData();
    }

    private void createContentPanels() {
        cardLayout = new CardLayout();
        cardPanel = new JPanel(cardLayout);
        cardPanel.setBackground(COLOR_BG_DARK);

        cardPanel.add(createDashboardPanel(), "Dashboard");
        cardPanel.add(createReportPanel(), "Report Item");
        cardPanel.add(createSearchViewPanel(), "View & Search");
        cardPanel.add(createClaimsPanel(), "Claims Manager");
        cardPanel.add(createLogsPanel(), "System Logs");
    }

    // ==========================================
    // CARD 1: DASHBOARD
    // ==========================================
    private JPanel createDashboardPanel() {
        JPanel mainPanel = new JPanel(new BorderLayout(20, 20));
        mainPanel.setBackground(COLOR_BG_DARK);
        mainPanel.setBorder(new EmptyBorder(30, 30, 30, 30));

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(COLOR_BG_DARK);
        JLabel title = new JLabel("System Statistics & Overview");
        title.setFont(new Font("Segoe UI", Font.BOLD, 26));
        title.setForeground(COLOR_TEXT_MAIN);
        JLabel subtitle = new JLabel("Monitor recent activity, active matches, and system efficiency.");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitle.setForeground(COLOR_TEXT_MUTED);
        headerPanel.add(title, BorderLayout.NORTH);
        headerPanel.add(subtitle, BorderLayout.SOUTH);
        mainPanel.add(headerPanel, BorderLayout.NORTH);

        // Center Panel - KPI Cards (Grid) and Recent Registrations
        JPanel centerPanel = new JPanel(new GridBagLayout());
        centerPanel.setBackground(COLOR_BG_DARK);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weightx = 1.0;
        gbc.insets = new Insets(0, 0, 20, 0);

        // KPI container (5 cards)
        JPanel kpiContainer = new JPanel(new GridLayout(1, 5, 15, 15));
        kpiContainer.setBackground(COLOR_BG_DARK);

        kpiTotalItemsVal = new JLabel("0", SwingConstants.CENTER);
        kpiActiveLostVal = new JLabel("0", SwingConstants.CENTER);
        kpiActiveFoundVal = new JLabel("0", SwingConstants.CENTER);
        kpiPendingClaimsVal = new JLabel("0", SwingConstants.CENTER);
        kpiReturnRateVal = new JLabel("0.0%", SwingConstants.CENTER);

        kpiContainer.add(createKpiCard("TOTAL ITEMS", kpiTotalItemsVal, COLOR_ACCENT, "Database Size"));
        kpiContainer.add(createKpiCard("ACTIVE LOST", kpiActiveLostVal, COLOR_DANGER, "Awaiting recovery"));
        kpiContainer.add(createKpiCard("ACTIVE FOUND", kpiActiveFoundVal, COLOR_SUCCESS, "Awaiting claims"));
        kpiContainer.add(createKpiCard("PENDING CLAIMS", kpiPendingClaimsVal, COLOR_WARNING, "Requires review"));
        kpiContainer.add(createKpiCard("RETURN RATE", kpiReturnRateVal, COLOR_SUCCESS, "Found-to-claimed"));

        gbc.gridy = 0;
        centerPanel.add(kpiContainer, gbc);

        // Recent registrations table
        JPanel tableContainer = new JPanel(new BorderLayout(0, 10));
        tableContainer.setBackground(COLOR_BG_CARD);
        tableContainer.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(COLOR_BORDER),
            new EmptyBorder(15, 15, 15, 15)
        ));

        JLabel tableTitle = new JLabel("Recent Activity Stream");
        tableTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        tableTitle.setForeground(COLOR_TEXT_MAIN);
        tableContainer.add(tableTitle, BorderLayout.NORTH);

        String[] colNames = {"ID", "Type", "Category", "Title", "Location", "Date", "Status"};
        recentItemsModel = new DefaultTableModel(colNames, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        recentItemsTable = new JTable(recentItemsModel);
        styleTable(recentItemsTable);
        JScrollPane scrollPane = new JScrollPane(recentItemsTable);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(COLOR_BG_CARD);
        tableContainer.add(scrollPane, BorderLayout.CENTER);

        gbc.gridy = 1;
        gbc.weighty = 1.0;
        centerPanel.add(tableContainer, gbc);

        mainPanel.add(centerPanel, BorderLayout.CENTER);
        return mainPanel;
    }

    private JPanel createKpiCard(String title, JLabel valueLabel, Color accentColor, String desc) {
        JPanel card = new JPanel(new BorderLayout(5, 5));
        card.setBackground(COLOR_BG_CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(COLOR_BORDER, 1),
            new EmptyBorder(15, 15, 15, 15)
        ));

        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(new Font("Segoe UI", Font.BOLD, 11));
        titleLbl.setForeground(COLOR_TEXT_MUTED);

        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        valueLabel.setForeground(COLOR_TEXT_MAIN);

        JLabel descLbl = new JLabel(desc);
        descLbl.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        descLbl.setForeground(accentColor);

        card.add(titleLbl, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        card.add(descLbl, BorderLayout.SOUTH);
        return card;
    }

    // ==========================================
    // CARD 2: REPORT ITEM FORM
    // ==========================================
    private JPanel createReportPanel() {
        JPanel mainPanel = new JPanel(new BorderLayout(20, 20));
        mainPanel.setBackground(COLOR_BG_DARK);
        mainPanel.setBorder(new EmptyBorder(30, 30, 30, 30));

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(COLOR_BG_DARK);
        JLabel title = new JLabel("Report Lost / Found Item");
        title.setFont(new Font("Segoe UI", Font.BOLD, 26));
        title.setForeground(COLOR_TEXT_MAIN);
        JLabel subtitle = new JLabel("Fill out the properties below to register an item. The match engine runs automatically.");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitle.setForeground(COLOR_TEXT_MUTED);
        headerPanel.add(title, BorderLayout.NORTH);
        headerPanel.add(subtitle, BorderLayout.SOUTH);
        mainPanel.add(headerPanel, BorderLayout.NORTH);

        // Form Container Panel
        JPanel formContainer = new JPanel(new GridBagLayout());
        formContainer.setBackground(COLOR_BG_CARD);
        formContainer.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(COLOR_BORDER, 1),
            new EmptyBorder(25, 40, 25, 40)
        ));

        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(10, 10, 10, 10);
        g.fill = GridBagConstraints.HORIZONTAL;
        g.anchor = GridBagConstraints.WEST;

        // Form fields
        g.gridx = 0; g.gridy = 0; g.weightx = 0.2;
        formContainer.add(createFormLabel("Report Type:"), g);
        g.gridx = 1; g.weightx = 0.8;
        formTypeCombo = createStyledComboBox(new String[]{"LOST", "FOUND"});
        formContainer.add(formTypeCombo, g);

        g.gridx = 0; g.gridy = 1; g.weightx = 0.2;
        formContainer.add(createFormLabel("Title / Summary:"), g);
        g.gridx = 1; g.weightx = 0.8;
        formTitleField = createStyledTextField("e.g. Leather Black Wallet");
        formContainer.add(formTitleField, g);

        g.gridx = 0; g.gridy = 2; g.weightx = 0.2;
        formContainer.add(createFormLabel("Category:"), g);
        g.gridx = 1; g.weightx = 0.8;
        formCategoryCombo = createStyledComboBox(CATEGORIES);
        formContainer.add(formCategoryCombo, g);

        g.gridx = 0; g.gridy = 3; g.weightx = 0.2;
        formContainer.add(createFormLabel("Date (YYYY-MM-DD):"), g);
        g.gridx = 1; g.weightx = 0.8;
        formDateField = createStyledTextField(LocalDate.now().toString());
        formContainer.add(formDateField, g);

        g.gridx = 0; g.gridy = 4; g.weightx = 0.2;
        formContainer.add(createFormLabel("Location details:"), g);
        g.gridx = 1; g.weightx = 0.8;
        formLocationField = createStyledTextField("e.g. Central Park Bench near fountain");
        formContainer.add(formLocationField, g);

        g.gridx = 0; g.gridy = 5; g.weightx = 0.2;
        formContainer.add(createFormLabel("Contact Info:"), g);
        g.gridx = 1; g.weightx = 0.8;
        formContactField = createStyledTextField("e.g. Alice, 555-0199");
        formContainer.add(formContactField, g);

        g.gridx = 0; g.gridy = 6; g.weightx = 0.2;
        formContainer.add(createFormLabel("Description:"), g);
        g.gridx = 1; g.weightx = 0.8;
        formDescArea = createStyledTextArea("Provide details (serial numbers, logos, color shades, defects)");
        JScrollPane descScroll = new JScrollPane(formDescArea);
        descScroll.setBorder(BorderFactory.createLineBorder(COLOR_BORDER));
        descScroll.setPreferredSize(new Dimension(300, 75));
        formContainer.add(descScroll, g);

        // Submit Button Container
        g.gridx = 0; g.gridy = 7; g.gridwidth = 2; g.fill = GridBagConstraints.NONE; g.anchor = GridBagConstraints.CENTER;
        g.insets = new Insets(20, 10, 10, 10);
        JButton submitBtn = createStyledButton("Register Item Report", COLOR_ACCENT, COLOR_TEXT_MAIN);
        submitBtn.setPreferredSize(new Dimension(220, 45));
        submitBtn.addActionListener(e -> handleReportSubmit());
        formContainer.add(submitBtn, g);

        mainPanel.add(formContainer, BorderLayout.CENTER);
        return mainPanel;
    }

    private JLabel createFormLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", Font.BOLD, 13));
        l.setForeground(COLOR_TEXT_MAIN);
        return l;
    }

    private void handleReportSubmit() {
        String type = (String) formTypeCombo.getSelectedItem();
        String title = formTitleField.getText().trim();
        String category = (String) formCategoryCombo.getSelectedItem();
        String dateStr = formDateField.getText().trim();
        String location = formLocationField.getText().trim();
        String contact = formContactField.getText().trim();
        String desc = formDescArea.getText().trim();

        if (title.isEmpty() || title.startsWith("e.g.") || 
            location.isEmpty() || location.startsWith("e.g.") || 
            contact.isEmpty() || contact.startsWith("e.g.") || 
            desc.isEmpty() || desc.startsWith("Provide")) {
            showErrorDialog("Please fill out all input fields with valid parameters.");
            return;
        }

        // Validate Date Format
        try {
            LocalDate.parse(dateStr);
        } catch (DateTimeParseException ex) {
            showErrorDialog("Invalid date format! Use YYYY-MM-DD.");
            return;
        }

        Item item = new Item(type, title, desc, category, dateStr, location, contact);
        system.addItem(item);
        logEvent(String.format("Reported new %s item: %s [%s]", type, title, item.getId().substring(0, 8)));
        
        // Show confirmation popup
        showSuccessDialog("Item registered successfully in the local database.");

        // Clean fields
        formTitleField.setText("");
        formLocationField.setText("");
        formContactField.setText("");
        formDescArea.setText("");
        formDateField.setText(LocalDate.now().toString());

        // Check for matches automatically
        List<LostAndFoundSystem.MatchResult> matches = system.getMatches(item);
        if (!matches.isEmpty()) {
            showMatchDialog(item, matches);
        } else {
            showInfoDialog("No automatic matches detected at this moment.");
        }

        refreshAllData();
    }

    // ==========================================
    // CARD 3: SEARCH & VIEW ITEMS
    // ==========================================
    private JPanel createSearchViewPanel() {
        JPanel mainPanel = new JPanel(new BorderLayout(20, 20));
        mainPanel.setBackground(COLOR_BG_DARK);
        mainPanel.setBorder(new EmptyBorder(30, 30, 30, 30));

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(COLOR_BG_DARK);
        JLabel title = new JLabel("Database Directory & Search");
        title.setFont(new Font("Segoe UI", Font.BOLD, 26));
        title.setForeground(COLOR_TEXT_MAIN);
        JLabel subtitle = new JLabel("Search reported items, filter categories, or file a claim request.");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitle.setForeground(COLOR_TEXT_MUTED);
        headerPanel.add(title, BorderLayout.NORTH);
        headerPanel.add(subtitle, BorderLayout.SOUTH);
        mainPanel.add(headerPanel, BorderLayout.NORTH);

        // Filter / Search panel
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        filterPanel.setBackground(COLOR_BG_CARD);
        filterPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(COLOR_BORDER),
            new EmptyBorder(10, 10, 10, 10)
        ));

        filterPanel.add(createFormLabel("Keyword:"));
        searchKeywordField = createStyledTextField("");
        searchKeywordField.setPreferredSize(new Dimension(150, 32));
        searchKeywordField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { executeFilterSearch(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { executeFilterSearch(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { executeFilterSearch(); }
        });
        filterPanel.add(searchKeywordField);

        filterPanel.add(createFormLabel("Category:"));
        String[] catFilter = new String[CATEGORIES.length + 1];
        catFilter[0] = "All";
        System.arraycopy(CATEGORIES, 0, catFilter, 1, CATEGORIES.length);
        searchCategoryCombo = createStyledComboBox(catFilter);
        searchCategoryCombo.setPreferredSize(new Dimension(120, 32));
        searchCategoryCombo.addActionListener(e -> executeFilterSearch());
        filterPanel.add(searchCategoryCombo);

        filterPanel.add(createFormLabel("Type:"));
        searchTypeCombo = createStyledComboBox(new String[]{"All", "LOST", "FOUND"});
        searchTypeCombo.setPreferredSize(new Dimension(90, 32));
        searchTypeCombo.addActionListener(e -> executeFilterSearch());
        filterPanel.add(searchTypeCombo);

        filterPanel.add(createFormLabel("Status:"));
        searchStatusCombo = createStyledComboBox(new String[]{"All", "ACTIVE", "CLAIMED"});
        searchStatusCombo.setPreferredSize(new Dimension(100, 32));
        searchStatusCombo.addActionListener(e -> executeFilterSearch());
        filterPanel.add(searchStatusCombo);

        JButton filterBtn = createStyledButton("Search", COLOR_ACCENT, COLOR_TEXT_MAIN);
        filterBtn.setPreferredSize(new Dimension(90, 32));
        filterBtn.addActionListener(e -> executeFilterSearch());
        filterPanel.add(filterBtn);

        JButton resetBtn = createStyledButton("Reset", COLOR_BG_INPUT, COLOR_TEXT_MAIN);
        resetBtn.setPreferredSize(new Dimension(90, 32));
        resetBtn.addActionListener(e -> {
            searchKeywordField.setText("");
            searchCategoryCombo.setSelectedIndex(0);
            searchTypeCombo.setSelectedIndex(0);
            searchStatusCombo.setSelectedIndex(0);
            executeFilterSearch();
        });
        filterPanel.add(resetBtn);

        JPanel centerPanel = new JPanel(new BorderLayout(0, 15));
        centerPanel.setBackground(COLOR_BG_DARK);
        centerPanel.add(filterPanel, BorderLayout.NORTH);

        // JTable Panel
        String[] colNames = {"ID", "Type", "Category", "Title", "Location", "Date", "Status"};
        itemsTableModel = new DefaultTableModel(colNames, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        itemsTable = new JTable(itemsTableModel);
        styleTable(itemsTable);
        
        // Listener for table row selection to enable/disable claim filing
        itemsTable.getSelectionModel().addListSelectionListener(e -> {
            int selectedRow = itemsTable.getSelectedRow();
            if (selectedRow >= 0) {
                String type = (String) itemsTableModel.getValueAt(selectedRow, 1);
                String status = (String) itemsTableModel.getValueAt(selectedRow, 6);
                fileClaimBtn.setEnabled("FOUND".equalsIgnoreCase(type) && "ACTIVE".equalsIgnoreCase(status));
            } else {
                fileClaimBtn.setEnabled(false);
            }
        });

        JScrollPane scrollPane = new JScrollPane(itemsTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(COLOR_BORDER));
        scrollPane.getViewport().setBackground(COLOR_BG_CARD);
        centerPanel.add(scrollPane, BorderLayout.CENTER);

        // Actions bottom bar
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actionPanel.setBackground(COLOR_BG_DARK);

        fileClaimBtn = createStyledButton("File Owner Claim for Selected Found Item", COLOR_SUCCESS, COLOR_TEXT_MAIN);
        fileClaimBtn.setEnabled(false);
        fileClaimBtn.setPreferredSize(new Dimension(320, 40));
        fileClaimBtn.addActionListener(e -> handleFileClaimAction());
        actionPanel.add(fileClaimBtn);
        centerPanel.add(actionPanel, BorderLayout.SOUTH);

        mainPanel.add(centerPanel, BorderLayout.CENTER);
        return mainPanel;
    }

    private void executeFilterSearch() {
        String keyword = searchKeywordField.getText().trim();
        String cat = (String) searchCategoryCombo.getSelectedItem();
        String type = (String) searchTypeCombo.getSelectedItem();
        String stat = (String) searchStatusCombo.getSelectedItem();

        if (cat.equalsIgnoreCase("All")) cat = null;
        if (type.equalsIgnoreCase("All")) type = null;
        if (stat.equalsIgnoreCase("All")) stat = null;

        List<Item> filtered = system.searchItems(keyword, cat, type, stat);
        itemsTableModel.setRowCount(0);
        for (Item item : filtered) {
            itemsTableModel.addRow(new Object[]{
                item.getId().substring(0, 8),
                item.getType(),
                item.getCategory(),
                item.getTitle(),
                item.getLocation(),
                item.getDate(),
                item.getStatus()
            });
        }
    }

    private void handleFileClaimAction() {
        int selectedRow = itemsTable.getSelectedRow();
        if (selectedRow < 0) return;
        
        String shortId = (String) itemsTableModel.getValueAt(selectedRow, 0);
        Item item = system.findItemById(shortId);
        if (item == null) {
            showErrorDialog("Selected item could not be retrieved from active storage.");
            return;
        }

        // Show File Claim Dialog
        JDialog claimDialog = new JDialog(this, "Submit Ownership Claim Request", true);
        claimDialog.setSize(500, 480);
        claimDialog.setLocationRelativeTo(this);
        claimDialog.getContentPane().setBackground(COLOR_BG_DARK);
        claimDialog.setLayout(new BorderLayout());

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(COLOR_BG_CARD);
        form.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(COLOR_BORDER),
            new EmptyBorder(20, 20, 20, 20)
        ));

        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(10, 10, 10, 10);
        g.fill = GridBagConstraints.HORIZONTAL;
        g.anchor = GridBagConstraints.WEST;

        g.gridx = 0; g.gridy = 0; g.gridwidth = 2;
        JLabel header = new JLabel("Claiming Item: " + item.getTitle());
        header.setFont(new Font("Segoe UI", Font.BOLD, 15));
        header.setForeground(COLOR_ACCENT);
        form.add(header, g);

        g.gridy = 1; g.gridwidth = 1; g.weightx = 0.3;
        form.add(createFormLabel("Your Full Name:"), g);
        g.gridx = 1; g.weightx = 0.7;
        JTextField nameField = createStyledTextField("");
        form.add(nameField, g);

        g.gridx = 0; g.gridy = 2; g.weightx = 0.3;
        form.add(createFormLabel("Contact Info:"), g);
        g.gridx = 1; g.weightx = 0.7;
        JTextField contactField = createStyledTextField("Phone or Email");
        form.add(contactField, g);

        g.gridx = 0; g.gridy = 3; g.weightx = 0.3;
        form.add(createFormLabel("Proof Description:"), g);
        g.gridx = 1; g.weightx = 0.7;
        JTextArea proofArea = createStyledTextArea("Describe details only the owner would know...");
        JScrollPane proofScroll = new JScrollPane(proofArea);
        proofScroll.setBorder(BorderFactory.createLineBorder(COLOR_BORDER));
        proofScroll.setPreferredSize(new Dimension(200, 100));
        form.add(proofScroll, g);

        g.gridx = 0; g.gridy = 4; g.gridwidth = 2; g.fill = GridBagConstraints.NONE; g.anchor = GridBagConstraints.CENTER;
        JButton submitClaimBtn = createStyledButton("Submit Verification Claim", COLOR_SUCCESS, COLOR_TEXT_MAIN);
        submitClaimBtn.addActionListener(evt -> {
            String name = nameField.getText().trim();
            String cont = contactField.getText().trim();
            String proof = proofArea.getText().trim();

            if (name.isEmpty() || cont.isEmpty() || cont.equalsIgnoreCase("Phone or Email") ||
                proof.isEmpty() || proof.startsWith("Describe")) {
                JOptionPane.showMessageDialog(claimDialog, "All fields are required to process the claim.", "Validation Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            Claim claim = new Claim(item.getId(), name, cont, proof, LocalDate.now().toString());
            system.addClaim(claim);
            logEvent(String.format("Filed claim request [%s] by %s for found item %s", 
                     claim.getClaimId().substring(0, 8), name, item.getTitle()));
            JOptionPane.showMessageDialog(claimDialog, "Claim successfully recorded! Staff will review this claim.", "Claim Filed", JOptionPane.INFORMATION_MESSAGE);
            claimDialog.dispose();
            refreshAllData();
        });
        form.add(submitClaimBtn, g);

        claimDialog.add(form, BorderLayout.CENTER);
        claimDialog.setVisible(true);
    }

    // ==========================================
    // CARD 4: CLAIMS MANAGER
    // ==========================================
    private JPanel createClaimsPanel() {
        JPanel mainPanel = new JPanel(new BorderLayout(20, 20));
        mainPanel.setBackground(COLOR_BG_DARK);
        mainPanel.setBorder(new EmptyBorder(30, 30, 30, 30));

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(COLOR_BG_DARK);
        JLabel title = new JLabel("Pending Claims Review Board");
        title.setFont(new Font("Segoe UI", Font.BOLD, 26));
        title.setForeground(COLOR_TEXT_MAIN);
        JLabel subtitle = new JLabel("Examine owner proof descriptions and approve or reject submissions.");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitle.setForeground(COLOR_TEXT_MUTED);
        headerPanel.add(title, BorderLayout.NORTH);
        headerPanel.add(subtitle, BorderLayout.SOUTH);
        mainPanel.add(headerPanel, BorderLayout.NORTH);

        // Split Pane (Claims JTable / Details Inspector Panel)
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        splitPane.setBackground(COLOR_BG_DARK);
        splitPane.setBorder(BorderFactory.createEmptyBorder());
        splitPane.setDividerLocation(520);
        splitPane.setDividerSize(6);

        // Claims Table Pane
        String[] colNames = {"Claim ID", "Item Title", "Claimant Name", "Claim Date", "Status"};
        claimsTableModel = new DefaultTableModel(colNames, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        claimsTable = new JTable(claimsTableModel);
        styleTable(claimsTable);

        claimsTable.getSelectionModel().addListSelectionListener(e -> {
            int selectedRow = claimsTable.getSelectedRow();
            if (selectedRow >= 0) {
                // Find Claim
                String shortClaimId = (String) claimsTableModel.getValueAt(selectedRow, 0);
                selectedClaimForReview = system.findClaimById(shortClaimId);
                displayClaimDetails(selectedClaimForReview);
            } else {
                selectedClaimForReview = null;
                clearClaimDetails();
            }
        });

        JScrollPane tableScroll = new JScrollPane(claimsTable);
        tableScroll.setBorder(BorderFactory.createLineBorder(COLOR_BORDER));
        tableScroll.getViewport().setBackground(COLOR_BG_CARD);
        splitPane.setLeftComponent(tableScroll);

        // Details Pane (Inspector)
        JPanel detailsPanel = new JPanel(new BorderLayout(10, 15));
        detailsPanel.setBackground(COLOR_BG_CARD);
        detailsPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(COLOR_BORDER),
            new EmptyBorder(20, 20, 20, 20)
        ));

        JLabel detailsTitle = new JLabel("Claim Document Inspector");
        detailsTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        detailsTitle.setForeground(COLOR_ACCENT);
        detailsPanel.add(detailsTitle, BorderLayout.NORTH);

        claimDetailsPane = new JTextArea();
        claimDetailsPane.setBackground(COLOR_BG_INPUT);
        claimDetailsPane.setForeground(COLOR_TEXT_MAIN);
        claimDetailsPane.setFont(new Font("Consolas", Font.PLAIN, 12));
        claimDetailsPane.setEditable(false);
        claimDetailsPane.setMargin(new Insets(10, 10, 10, 10));
        claimDetailsPane.setLineWrap(true);
        claimDetailsPane.setWrapStyleWord(true);
        JScrollPane detailsScroll = new JScrollPane(claimDetailsPane);
        detailsScroll.setBorder(BorderFactory.createLineBorder(COLOR_BORDER));
        detailsPanel.add(detailsScroll, BorderLayout.CENTER);

        // Approve / Reject controls
        JPanel btnPanel = new JPanel(new GridLayout(1, 2, 10, 0));
        btnPanel.setBackground(COLOR_BG_CARD);

        approveClaimBtn = createStyledButton("Approve & Match", COLOR_SUCCESS, COLOR_TEXT_MAIN);
        approveClaimBtn.setEnabled(false);
        approveClaimBtn.addActionListener(e -> handleApproveClaim());
        btnPanel.add(approveClaimBtn);

        rejectClaimBtn = createStyledButton("Reject Claim", COLOR_DANGER, COLOR_TEXT_MAIN);
        rejectClaimBtn.setEnabled(false);
        rejectClaimBtn.addActionListener(e -> handleRejectClaim());
        btnPanel.add(rejectClaimBtn);

        detailsPanel.add(btnPanel, BorderLayout.SOUTH);
        splitPane.setRightComponent(detailsPanel);

        mainPanel.add(splitPane, BorderLayout.CENTER);
        return mainPanel;
    }

    private void displayClaimDetails(Claim claim) {
        if (claim == null) return;
        Item target = system.findItemById(claim.getItemId());
        
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("=====================================\n"));
        sb.append(String.format(" CLAIM REFERENCE ID: %s\n", claim.getClaimId()));
        sb.append(String.format("=====================================\n"));
        sb.append(String.format("Claimant Name   : %s\n", claim.getClaimantName()));
        sb.append(String.format("Contact Details : %s\n", claim.getClaimantContact()));
        sb.append(String.format("Claim Submitted : %s\n", claim.getClaimDate()));
        sb.append(String.format("Review Status   : %s\n\n", claim.getStatus()));
        
        sb.append(String.format("--- TARGET FOUND ITEM ---\n"));
        if (target != null) {
            sb.append(String.format("Item ID/Ref     : %s\n", target.getId().substring(0, 8)));
            sb.append(String.format("Title/Label     : %s\n", target.getTitle()));
            sb.append(String.format("Category        : %s\n", target.getCategory()));
            sb.append(String.format("Reported Location: %s\n", target.getLocation()));
            sb.append(String.format("Finder Contact  : %s\n\n", target.getContactInfo()));
        } else {
            sb.append(String.format("[Error: Found item was deleted or matches reference corrupted]\n\n"));
        }

        sb.append(String.format("--- PROOF OF OWNERSHIP ---\n"));
        sb.append(claim.getProofOfOwnership()).append("\n");

        claimDetailsPane.setText(sb.toString());
        claimDetailsPane.setCaretPosition(0);

        boolean isPending = "PENDING".equalsIgnoreCase(claim.getStatus());
        approveClaimBtn.setEnabled(isPending);
        rejectClaimBtn.setEnabled(isPending);
    }

    private void clearClaimDetails() {
        claimDetailsPane.setText("Select a claim request from the review board directory on the left to inspect detailed parameters.");
        approveClaimBtn.setEnabled(false);
        rejectClaimBtn.setEnabled(false);
    }

    private void handleApproveClaim() {
        if (selectedClaimForReview == null) return;
        
        int confirm = JOptionPane.showConfirmDialog(this, 
            "Approving this claim will set the found item status to 'CLAIMED' and reject all other pending claims. Do you want to proceed?",
            "Confirm Claim Approval", JOptionPane.YES_NO_OPTION);
            
        if (confirm == JOptionPane.YES_OPTION) {
            boolean ok = system.approveClaim(selectedClaimForReview);
            if (ok) {
                logEvent(String.format("APPROVED Claim [%s] for Item [%s]", 
                         selectedClaimForReview.getClaimId().substring(0, 8), selectedClaimForReview.getItemId().substring(0, 8)));
                showSuccessDialog("Claim approved successfully. Associated found item status resolved.");
                displayClaimDetails(selectedClaimForReview);
                refreshAllData();
            } else {
                showErrorDialog("Unable to complete claim approval. Target item might be missing.");
            }
        }
    }

    private void handleRejectClaim() {
        if (selectedClaimForReview == null) return;

        int confirm = JOptionPane.showConfirmDialog(this, 
            "Are you sure you want to reject this claim submission?",
            "Confirm Claim Rejection", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            system.rejectClaim(selectedClaimForReview);
            logEvent(String.format("REJECTED Claim [%s] for Item [%s]", 
                     selectedClaimForReview.getClaimId().substring(0, 8), selectedClaimForReview.getItemId().substring(0, 8)));
            showSuccessDialog("Claim has been marked as rejected.");
            displayClaimDetails(selectedClaimForReview);
            refreshAllData();
        }
    }

    // ==========================================
    // CARD 5: SYSTEM LOGS & UTILITIES
    // ==========================================
    private JPanel createLogsPanel() {
        JPanel mainPanel = new JPanel(new BorderLayout(20, 20));
        mainPanel.setBackground(COLOR_BG_DARK);
        mainPanel.setBorder(new EmptyBorder(30, 30, 30, 30));

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(COLOR_BG_DARK);
        JLabel title = new JLabel("System Management & Audit Logs");
        title.setFont(new Font("Segoe UI", Font.BOLD, 26));
        title.setForeground(COLOR_TEXT_MAIN);
        JLabel subtitle = new JLabel("Review console system audit trails and export system summary files.");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitle.setForeground(COLOR_TEXT_MUTED);
        headerPanel.add(title, BorderLayout.NORTH);
        headerPanel.add(subtitle, BorderLayout.SOUTH);
        mainPanel.add(headerPanel, BorderLayout.NORTH);

        // Center Split Layout
        JPanel centerPanel = new JPanel(new BorderLayout(15, 15));
        centerPanel.setBackground(COLOR_BG_DARK);

        // Audit Logs Pane (Top / Center)
        JPanel logContainer = new JPanel(new BorderLayout(0, 10));
        logContainer.setBackground(COLOR_BG_CARD);
        logContainer.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(COLOR_BORDER),
            new EmptyBorder(15, 15, 15, 15)
        ));

        JLabel logTitle = new JLabel("Live Application Event Log Stream");
        logTitle.setFont(new Font("Segoe UI", Font.BOLD, 15));
        logTitle.setForeground(COLOR_TEXT_MAIN);
        logContainer.add(logTitle, BorderLayout.NORTH);

        auditLogArea = new JTextArea();
        auditLogArea.setBackground(COLOR_BG_INPUT);
        auditLogArea.setForeground(new Color(134, 239, 172)); // Light Green Text
        auditLogArea.setFont(new Font("Consolas", Font.PLAIN, 12));
        auditLogArea.setEditable(false);
        auditLogArea.setMargin(new Insets(10, 10, 10, 10));
        JScrollPane logScroll = new JScrollPane(auditLogArea);
        logScroll.setBorder(BorderFactory.createLineBorder(COLOR_BORDER));
        logContainer.add(logScroll, BorderLayout.CENTER);
        centerPanel.add(logContainer, BorderLayout.CENTER);

        // Actions Utilities Pane (Bottom)
        JPanel utilityPanel = new JPanel(new GridBagLayout());
        utilityPanel.setBackground(COLOR_BG_CARD);
        utilityPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(COLOR_BORDER),
            new EmptyBorder(15, 15, 15, 15)
        ));

        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(10, 15, 10, 15);
        g.fill = GridBagConstraints.HORIZONTAL;

        g.gridx = 0; g.gridy = 0; g.weightx = 0.15;
        JLabel fnLbl = createFormLabel("Export Filename:");
        utilityPanel.add(fnLbl, g);

        g.gridx = 1; g.weightx = 0.45;
        exportFilenameField = createStyledTextField("system_report.txt");
        utilityPanel.add(exportFilenameField, g);

        g.gridx = 2; g.weightx = 0.2;
        JButton exportBtn = createStyledButton("Export Summary Report", COLOR_ACCENT, COLOR_TEXT_MAIN);
        exportBtn.addActionListener(e -> handleExportReport());
        utilityPanel.add(exportBtn, g);

        g.gridx = 3; g.weightx = 0.2;
        JButton forceSaveBtn = createStyledButton("Force Save Databases", COLOR_SUCCESS, COLOR_TEXT_MAIN);
        forceSaveBtn.addActionListener(e -> {
            system.saveData();
            logEvent("Forced database file write executed.");
            showSuccessDialog("Database files saved successfully.");
        });
        utilityPanel.add(forceSaveBtn, g);

        centerPanel.add(utilityPanel, BorderLayout.SOUTH);

        mainPanel.add(centerPanel, BorderLayout.CENTER);
        return mainPanel;
    }

    private void handleExportReport() {
        String fn = exportFilenameField.getText().trim();
        if (fn.isEmpty() || fn.endsWith("Name")) {
            showErrorDialog("Provide a valid filename for exporting.");
            return;
        }

        try {
            system.exportHumanReadableReport(fn);
            logEvent(String.format("Exported summary report to directory location: %s", fn));
            showSuccessDialog(String.format("Successfully exported summary report as: %s", fn));
        } catch (IOException e) {
            logEvent(String.format("[ERROR] Report export failed: %s", e.getMessage()));
            showErrorDialog("An error occurred during output streams writing: " + e.getMessage());
        }
    }

    // ==========================================
    // STYLING & COMPONENT UTILITY HELPERS
    // ==========================================
    private JTextField createStyledTextField(String placeholder) {
        JTextField tf = new JTextField(placeholder);
        tf.setBackground(COLOR_BG_INPUT);
        tf.setForeground(COLOR_TEXT_MAIN);
        tf.setCaretColor(COLOR_TEXT_MAIN);
        tf.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tf.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(COLOR_BORDER, 1),
            BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));
        
        // Dynamic placeholder support
        if (!placeholder.isEmpty()) {
            tf.addFocusListener(new java.awt.event.FocusAdapter() {
                @Override
                public void focusGained(java.awt.event.FocusEvent e) {
                    if (tf.getText().equals(placeholder)) {
                        tf.setText("");
                    }
                }
                @Override
                public void focusLost(java.awt.event.FocusEvent e) {
                    if (tf.getText().trim().isEmpty()) {
                        tf.setText(placeholder);
                    }
                }
            });
        }
        return tf;
    }

    private JTextArea createStyledTextArea(String placeholder) {
        JTextArea ta = new JTextArea(placeholder);
        ta.setBackground(COLOR_BG_INPUT);
        ta.setForeground(COLOR_TEXT_MAIN);
        ta.setCaretColor(COLOR_TEXT_MAIN);
        ta.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        ta.setLineWrap(true);
        ta.setWrapStyleWord(true);
        ta.setBorder(BorderFactory.createEmptyBorder(5, 8, 5, 8));

        if (!placeholder.isEmpty()) {
            ta.addFocusListener(new java.awt.event.FocusAdapter() {
                @Override
                public void focusGained(java.awt.event.FocusEvent e) {
                    if (ta.getText().equals(placeholder)) {
                        ta.setText("");
                    }
                }
                @Override
                public void focusLost(java.awt.event.FocusEvent e) {
                    if (ta.getText().trim().isEmpty()) {
                        ta.setText(placeholder);
                    }
                }
            });
        }
        return ta;
    }

    private <T> JComboBox<T> createStyledComboBox(T[] items) {
        JComboBox<T> cb = new JComboBox<>(items);
        cb.setBackground(COLOR_BG_INPUT);
        cb.setForeground(COLOR_TEXT_MAIN);
        cb.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        cb.setBorder(BorderFactory.createLineBorder(COLOR_BORDER, 1));
        return cb;
    }

    private JButton createStyledButton(String text, Color bg, Color fg) {
        JButton btn = new JButton(text);
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFocusPainted(false);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(bg.darker(), 1),
            BorderFactory.createEmptyBorder(8, 15, 8, 15)
        ));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (btn.isEnabled()) {
                    btn.setBackground(bg == COLOR_BG_INPUT ? COLOR_BG_CARD : bg.brighter());
                }
            }
            @Override
            public void mouseExited(MouseEvent e) {
                if (btn.isEnabled()) {
                    btn.setBackground(bg);
                }
            }
        });

        return btn;
    }

    private void styleTable(JTable table) {
        table.setBackground(COLOR_BG_CARD);
        table.setForeground(COLOR_TEXT_MAIN);
        table.setGridColor(COLOR_BORDER);
        table.setRowHeight(32);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setSelectionBackground(COLOR_ACCENT);
        table.setSelectionForeground(COLOR_TEXT_MAIN);
        table.setShowVerticalLines(false);

        // Header Styling
        JTableHeader header = table.getTableHeader();
        header.setBackground(COLOR_BG_SIDEBAR);
        header.setForeground(COLOR_TEXT_MAIN);
        header.setFont(new Font("Segoe UI", Font.BOLD, 13));
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, COLOR_BORDER));
        header.setReorderingAllowed(false);
        header.setPreferredSize(new Dimension(100, 36));

        // Alignments & cell highlights
        DefaultTableCellRenderer cellRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object val, boolean sel, boolean foc, int row, int col) {
                Component c = super.getTableCellRendererComponent(t, val, sel, foc, row, col);
                c.setBackground(sel ? COLOR_ACCENT : (row % 2 == 0 ? COLOR_BG_CARD : new Color(24, 33, 49)));
                c.setForeground(COLOR_TEXT_MAIN);
                setBorder(new EmptyBorder(0, 10, 0, 10));

                // Colorize types
                if (col == 1) { 
                    String type = (String) val;
                    if ("LOST".equalsIgnoreCase(type)) c.setForeground(COLOR_DANGER);
                    else if ("FOUND".equalsIgnoreCase(type)) c.setForeground(COLOR_SUCCESS);
                }
                
                // Colorize Status column (column index 6 in items table, or column index 4 in claims table)
                if ((col == 6 && t.getColumnCount() == 7) || (col == 4 && t.getColumnCount() == 5)) {
                    String status = (String) val;
                    if ("ACTIVE".equalsIgnoreCase(status) || "PENDING".equalsIgnoreCase(status)) {
                        c.setForeground(COLOR_WARNING);
                    } else if ("CLAIMED".equalsIgnoreCase(status) || "APPROVED".equalsIgnoreCase(status)) {
                        c.setForeground(COLOR_SUCCESS);
                    } else if ("REJECTED".equalsIgnoreCase(status)) {
                        c.setForeground(COLOR_DANGER);
                    }
                }
                return c;
            }
        };
        
        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(cellRenderer);
        }
    }

    // ==========================================
    // POPUPS & DYNAMIC WINDOWS
    // ==========================================
    private void showMatchDialog(Item reported, List<LostAndFoundSystem.MatchResult> matches) {
        JDialog matchDialog = new JDialog(this, "Match Detection Alert System", true);
        matchDialog.setSize(600, 420);
        matchDialog.setLocationRelativeTo(this);
        matchDialog.getContentPane().setBackground(COLOR_BG_DARK);
        matchDialog.setLayout(new BorderLayout());

        JPanel headerPanel = new JPanel(new BorderLayout(5, 5));
        headerPanel.setBackground(COLOR_BG_DARK);
        headerPanel.setBorder(new EmptyBorder(15, 15, 10, 15));
        JLabel title = new JLabel("★ Match Engine Results: Potential Parity Found!");
        title.setFont(new Font("Segoe UI", Font.BOLD, 16));
        title.setForeground(COLOR_WARNING);
        JLabel sub = new JLabel(String.format("Found candidates comparing with reported: '%s'", reported.getTitle()));
        sub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        sub.setForeground(COLOR_TEXT_MUTED);
        headerPanel.add(title, BorderLayout.NORTH);
        headerPanel.add(sub, BorderLayout.SOUTH);
        matchDialog.add(headerPanel, BorderLayout.NORTH);

        // List layout
        JPanel listPanel = new JPanel();
        listPanel.setLayout(new BoxLayout(listPanel, BoxLayout.Y_AXIS));
        listPanel.setBackground(COLOR_BG_DARK);
        listPanel.setBorder(new EmptyBorder(10, 15, 10, 15));

        for (LostAndFoundSystem.MatchResult mr : matches) {
            JPanel card = new JPanel(new BorderLayout(10, 5));
            card.setBackground(COLOR_BG_CARD);
            card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COLOR_BORDER),
                new EmptyBorder(10, 12, 10, 12)
            ));
            card.setMaximumSize(new Dimension(560, 75));
            card.setPreferredSize(new Dimension(560, 75));

            JLabel scoreLbl = new JLabel(String.format("%.0f%%", mr.getScore()), SwingConstants.CENTER);
            scoreLbl.setFont(new Font("Segoe UI", Font.BOLD, 22));
            scoreLbl.setForeground(mr.getScore() >= 70.0 ? COLOR_SUCCESS : (mr.getScore() >= 45.0 ? COLOR_WARNING : COLOR_ACCENT));
            scoreLbl.setPreferredSize(new Dimension(70, 50));
            card.add(scoreLbl, BorderLayout.WEST);

            Item matched = mr.getItem();
            String matchedDetails = String.format("<html><b>%s</b> &nbsp;&nbsp;<font color='#94A3B8'>Loc: %s | Contact: %s</font><br/>Desc: %s</html>", 
                                    matched.getTitle(), matched.getLocation(), matched.getContactInfo(), 
                                    matched.getDescription().length() > 60 ? matched.getDescription().substring(0, 57) + "..." : matched.getDescription());
            JLabel details = new JLabel(matchedDetails);
            details.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            details.setForeground(COLOR_TEXT_MAIN);
            card.add(details, BorderLayout.CENTER);

            listPanel.add(card);
            listPanel.add(Box.createRigidArea(new Dimension(0, 8)));
        }

        JScrollPane scroll = new JScrollPane(listPanel);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(COLOR_BG_DARK);
        matchDialog.add(scroll, BorderLayout.CENTER);

        JPanel bot = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bot.setBackground(COLOR_BG_DARK);
        bot.setBorder(new EmptyBorder(10, 15, 15, 15));
        JButton closeBtn = createStyledButton("Acknowledge Results", COLOR_ACCENT, COLOR_TEXT_MAIN);
        closeBtn.addActionListener(e -> matchDialog.dispose());
        bot.add(closeBtn);
        matchDialog.add(bot, BorderLayout.SOUTH);

        matchDialog.setVisible(true);
    }

    private void showSuccessDialog(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Operation Success", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showErrorDialog(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error Encountered", JOptionPane.ERROR_MESSAGE);
    }

    private void showInfoDialog(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Information", JOptionPane.INFORMATION_MESSAGE);
    }

    // ==========================================
    // LOG & DATA REFRESHERS
    // ==========================================
    private void logEvent(String message) {
        String log = String.format("[%s] %s\n", java.time.LocalTime.now().toString().substring(0, 8), message);
        if (auditLogArea != null) {
            auditLogArea.append(log);
            auditLogArea.setCaretPosition(auditLogArea.getDocument().getLength());
        }
    }

    private void refreshAllData() {
        // Refresh KPIs
        int totalItems = system.getItems().size();
        int activeLost = 0;
        int activeFound = 0;
        int claimedFound = 0;
        int pendingClaims = 0;

        for (Item item : system.getItems()) {
            if ("LOST".equalsIgnoreCase(item.getType())) {
                if ("ACTIVE".equalsIgnoreCase(item.getStatus())) activeLost++;
            } else if ("FOUND".equalsIgnoreCase(item.getType())) {
                if ("ACTIVE".equalsIgnoreCase(item.getStatus())) activeFound++;
                else if ("CLAIMED".equalsIgnoreCase(item.getStatus())) claimedFound++;
            }
        }

        int totalClaims = system.getClaims().size();
        for (Claim claim : system.getClaims()) {
            if ("PENDING".equalsIgnoreCase(claim.getStatus())) pendingClaims++;
        }

        double rate = (totalClaims == 0 || activeFound + claimedFound == 0) ? 0.0 : ((double) claimedFound / (activeFound + claimedFound)) * 100.0;

        if (kpiTotalItemsVal != null) kpiTotalItemsVal.setText(String.valueOf(totalItems));
        if (kpiActiveLostVal != null) kpiActiveLostVal.setText(String.valueOf(activeLost));
        if (kpiActiveFoundVal != null) kpiActiveFoundVal.setText(String.valueOf(activeFound));
        if (kpiPendingClaimsVal != null) kpiPendingClaimsVal.setText(String.valueOf(pendingClaims));
        if (kpiReturnRateVal != null) kpiReturnRateVal.setText(String.format("%.1f%%", rate));

        // Refresh Recent Items on Dashboard (limit to last 7)
        if (recentItemsModel != null) {
            recentItemsModel.setRowCount(0);
            List<Item> items = system.getItems();
            int count = 0;
            for (int i = items.size() - 1; i >= 0 && count < 7; i--) {
                Item item = items.get(i);
                recentItemsModel.addRow(new Object[]{
                    item.getId().substring(0, 8),
                    item.getType(),
                    item.getCategory(),
                    item.getTitle(),
                    item.getLocation(),
                    item.getDate(),
                    item.getStatus()
                });
                count++;
            }
        }

        // Refresh Search / View JTable
        if (itemsTableModel != null) {
            executeFilterSearch();
        }

        // Refresh Claims Review table
        if (claimsTableModel != null) {
            claimsTableModel.setRowCount(0);
            for (Claim claim : system.getClaims()) {
                Item targetItem = system.findItemById(claim.getItemId());
                String title = targetItem != null ? targetItem.getTitle() : "Unknown";
                claimsTableModel.addRow(new Object[]{
                    claim.getClaimId().substring(0, 8),
                    title,
                    claim.getClaimantName(),
                    claim.getClaimDate(),
                    claim.getStatus()
                });
            }
        }

        // Refresh currently viewed claim detail
        if (selectedClaimForReview != null) {
            // Re-find in list to ensure fresh status state
            Claim updated = system.findClaimById(selectedClaimForReview.getClaimId());
            displayClaimDetails(updated);
        } else {
            clearClaimDetails();
        }
    }
}
