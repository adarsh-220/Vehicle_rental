package ui;

import com.formdev.flatlaf.FlatDarkLaf;
import dao.DBConnection;
import service.RentalService;
import util.UIConstants;

import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.sql.SQLException;

/**
 * MainFrame — the root JFrame and application entry point.
 *
 * Sets up FlatLaf look-and-feel, verifies the database connection before
 * showing the window, builds the sidebar navigation, and wires up all
 * five content panels. If the DB is unreachable a polished error dialog
 * is shown and the app exits cleanly.
 */
public class MainFrame extends JFrame {

    private final RentalService service;

    // Content panels (created once, swapped via CardLayout)
    private DashboardPanel dashboardPanel;
    private VehiclePanel   vehiclePanel;
    private RentPanel      rentPanel;
    private ReturnPanel    returnPanel;
    private HistoryPanel   historyPanel;

    private JPanel     contentArea;
    private CardLayout cardLayout;

    // Sidebar nav panel references for active-state tracking
    private final java.util.List<JPanel> navPanels     = new java.util.ArrayList<>();
    private final java.util.List<JLabel> navTextLabels = new java.util.ArrayList<>();
    private JPanel activeNavPanel = null;

    /** Entry point — applies FlatLaf then shows the main window on the EDT. */
    public static void main(String[] args) {
        try {
            FlatDarkLaf.setup();
            // Override a few global FlatLaf tokens for our palette
            UIManager.put("Panel.background",     UIConstants.CONTENT_BG);
            UIManager.put("Button.arc",            12);
            UIManager.put("Component.arc",         8);
            UIManager.put("TextComponent.arc",     8);
            UIManager.put("ScrollBar.thumbArc",    999);
            UIManager.put("ScrollBar.width",       8);
        } catch (Exception e) {
            // FlatLaf unavailable — fall back to Nimbus gracefully
            try { UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel"); }
            catch (Exception ignored) {}
        }

        SwingUtilities.invokeLater(() -> {
            // Verify DB before showing the window
            try {
                DBConnection.getConnection();
            } catch (SQLException | IOException e) {
                showDbError(e.getMessage());
                return;
            }

            MainFrame frame = new MainFrame(new RentalService());
            frame.setVisible(true);
        });
    }

    /**
     * Constructs the main window with sidebar + content area.
     *
     * @param service the shared RentalService passed to all panels
     */
    public MainFrame(RentalService service) {
        this.service = service;
        setTitle("Vehicle Rental Management System");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(UIConstants.MIN_WIDTH, UIConstants.MIN_HEIGHT));
        setSize(new Dimension(1280, 760));
        setLocationRelativeTo(null);

        // Set a simple app icon using emoji-based label painting
        setIconImage(createAppIcon());

        initComponents();
        // Show dashboard first
        showPanel("Dashboard");

        // Gracefully close the DB connection on window close
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                DBConnection.closeConnection();
            }
        });
    }

    /** Builds and assembles the sidebar + content layout. */
    private void initComponents() {
        setLayout(new BorderLayout());

        // --- Sidebar ---
        JPanel sidebar = buildSidebar();
        add(sidebar, BorderLayout.WEST);

        // --- Content area with CardLayout ---
        cardLayout  = new CardLayout();
        contentArea = new JPanel(cardLayout);
        contentArea.setBackground(UIConstants.CONTENT_BG);

        dashboardPanel = new DashboardPanel(service);
        vehiclePanel   = new VehiclePanel(service, this::onVehiclesChanged);
        rentPanel      = new RentPanel(service, this::onVehiclesChanged);
        returnPanel    = new ReturnPanel(service, this::onVehiclesChanged);
        historyPanel   = new HistoryPanel(service);

        contentArea.add(dashboardPanel, "Dashboard");
        contentArea.add(vehiclePanel,   "Vehicles");
        contentArea.add(rentPanel,      "Rent");
        contentArea.add(returnPanel,    "Return");
        contentArea.add(historyPanel,   "History");

        add(contentArea, BorderLayout.CENTER);
    }

    /** Builds the styled sidebar with icon + nav buttons. */
    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setPreferredSize(new Dimension(UIConstants.SIDEBAR_WIDTH, 0));
        sidebar.setBackground(UIConstants.SIDEBAR_BG);
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));

        // Logo/brand header
        JPanel brand = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 20));
        brand.setBackground(UIConstants.SIDEBAR_BG);
        brand.setMaximumSize(new Dimension(UIConstants.SIDEBAR_WIDTH, 72));

        JLabel logoIcon = new JLabel("🚗");
        logoIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 22));

        JLabel logoText = new JLabel("VehicleRent");
        logoText.setFont(UIConstants.FONT_HEADING);
        logoText.setForeground(UIConstants.TEXT_LIGHT);

        brand.add(logoIcon);
        brand.add(logoText);
        sidebar.add(brand);

        // Divider
        sidebar.add(makeDivider());

        // Nav items — each is a JPanel with separate icon + text labels
        String[][] navItems = {
            {"📊", "Dashboard"},
            {"🚙", "Vehicles"},
            {"📋", "Rent"},
            {"↩",  "Return"},
            {"📜", "History"}
        };

        for (String[] item : navItems) {
            JPanel navItem = makeSidebarNavItem(item[0], item[1]);
            sidebar.add(navItem);
            sidebar.add(Box.createRigidArea(new Dimension(0, 2)));
        }

        sidebar.add(Box.createVerticalGlue());

        // Version label at bottom
        JLabel version = new JLabel("v1.0  ·  VEHIREGI");
        version.setFont(UIConstants.FONT_SMALL);
        version.setForeground(new Color(71, 85, 105));
        version.setBorder(BorderFactory.createEmptyBorder(0, 16, 16, 0));
        sidebar.add(version);

        return sidebar;
    }

    /**
     * Creates a sidebar nav item as a JPanel with a separate emoji JLabel
     * (using Segoe UI Emoji font) and a text JLabel. This ensures emoji
     * glyphs render correctly regardless of the UI look-and-feel font.
     */
    private JPanel makeSidebarNavItem(String emoji, String name) {
        JPanel item = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 0));
        item.setBackground(UIConstants.SIDEBAR_BG);
        item.setOpaque(true);
        item.setMaximumSize(new Dimension(UIConstants.SIDEBAR_WIDTH, 44));
        item.setPreferredSize(new Dimension(UIConstants.SIDEBAR_WIDTH, 44));
        item.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        item.setName(name);

        // Emoji icon — use dedicated emoji font so glyphs render on all JDKs
        JLabel iconLbl = new JLabel(emoji);
        iconLbl.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 15));

        // Text label
        JLabel textLbl = new JLabel(name);
        textLbl.setFont(UIConstants.FONT_SIDEBAR);
        textLbl.setForeground(UIConstants.SIDEBAR_TEXT);

        item.add(iconLbl);
        item.add(textLbl);

        // Track references for active-state management in showPanel()
        navPanels.add(item);
        navTextLabels.add(textLbl);

        item.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent e) {
                showPanel(name);
            }
            @Override public void mouseEntered(java.awt.event.MouseEvent e) {
                if (item != activeNavPanel) {
                    item.setBackground(UIConstants.SIDEBAR_HOVER);
                    textLbl.setForeground(UIConstants.TEXT_LIGHT);
                }
            }
            @Override public void mouseExited(java.awt.event.MouseEvent e) {
                if (item != activeNavPanel) {
                    item.setBackground(UIConstants.SIDEBAR_BG);
                    textLbl.setForeground(UIConstants.SIDEBAR_TEXT);
                }
            }
        });

        return item;
    }

    /**
     * Switches the displayed content panel and updates the active sidebar nav item.
     *
     * @param name the card name matching one of the CardLayout keys
     */
    public void showPanel(String name) {
        cardLayout.show(contentArea, name);

        // Refresh data in the revealed panel
        switch (name) {
            case "Dashboard": dashboardPanel.refresh(); break;
            case "Vehicles":  vehiclePanel.refresh();   break;
            case "Rent":      rentPanel.refresh();      break;
            case "Return":    returnPanel.refresh();    break;
            case "History":   historyPanel.refresh();   break;
        }

        // Update sidebar nav item appearance using stored references
        for (int i = 0; i < navPanels.size(); i++) {
            JPanel panel   = navPanels.get(i);
            JLabel textLbl = navTextLabels.get(i);
            if (name.equals(panel.getName())) {
                panel.setBackground(UIConstants.SIDEBAR_HOVER);
                textLbl.setForeground(UIConstants.ACCENT);
                textLbl.setFont(UIConstants.FONT_SIDEBAR_BOLD);
                activeNavPanel = panel;
            } else {
                panel.setBackground(UIConstants.SIDEBAR_BG);
                textLbl.setForeground(UIConstants.SIDEBAR_TEXT);
                textLbl.setFont(UIConstants.FONT_SIDEBAR);
            }
        }
    }

    /**
     * Callback fired by Rent/Return/Vehicles panels after data changes,
     * so that the Dashboard and related panels stay in sync.
     */
    private void onVehiclesChanged() {
        dashboardPanel.refresh();
        vehiclePanel.refresh();
        rentPanel.refresh();
        returnPanel.refresh();
    }

    /** Thin horizontal rule for the sidebar. */
    private JPanel makeDivider() {
        JPanel div = new JPanel();
        div.setBackground(new Color(30, 41, 59));
        div.setMaximumSize(new Dimension(UIConstants.SIDEBAR_WIDTH, 1));
        div.setPreferredSize(new Dimension(UIConstants.SIDEBAR_WIDTH, 1));
        return div;
    }

    /**
     * Creates a simple 32×32 app icon by rendering onto a BufferedImage.
     * Avoids any external image file dependency.
     */
    private Image createAppIcon() {
        java.awt.image.BufferedImage img =
            new java.awt.image.BufferedImage(32, 32,
                java.awt.image.BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                           RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(UIConstants.BUTTON_PRIMARY);
        g.fillRoundRect(0, 0, 32, 32, 8, 8);
        g.setColor(Color.WHITE);
        g.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 20));
        g.drawString("🚗", 4, 24);
        g.dispose();
        return img;
    }

    /**
     * Shows a styled error dialog when the DB cannot be reached,
     * then exits the application.
     */
    private static void showDbError(String detail) {
        String msg = "<html><b>Cannot connect to the database.</b><br><br>"
                   + "Please check that MySQL is running and that<br>"
                   + "<tt>db.properties</tt> contains the correct credentials.<br><br>"
                   + "<font color='#DC2626'>" + detail + "</font></html>";
        JOptionPane.showMessageDialog(null, msg,
            "Database Connection Error", JOptionPane.ERROR_MESSAGE);
        System.exit(1);
    }
}
