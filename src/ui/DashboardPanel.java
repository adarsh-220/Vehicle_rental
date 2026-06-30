package ui;

import service.RentalException;
import service.RentalService;
import util.UIConstants;

import javax.swing.*;
import java.awt.*;

/**
 * DashboardPanel — the home screen showing four summary stat cards.
 *
 * Cards are painted as rounded rectangles with custom Graphics2D to achieve
 * a "premium card" look rather than plain JLabel grids. Calls RentalService
 * (never the DAO directly) to fetch aggregate statistics.
 */
public class DashboardPanel extends JPanel {

    private final RentalService service;

    // References to the mutable number labels inside each card
    private JLabel lblTotal;
    private JLabel lblAvailable;
    private JLabel lblRented;
    private JLabel lblRevenue;

    public DashboardPanel(RentalService service) {
        this.service = service;
        setBackground(UIConstants.CONTENT_BG);
        setLayout(new BorderLayout());
        initComponents();
    }

    /** Builds the panel's full UI structure. */
    private void initComponents() {
        // --- Header ---
        JPanel header = buildHeader();
        add(header, BorderLayout.NORTH);

        // --- Card grid ---
        JPanel grid = new JPanel(new GridLayout(1, 4, UIConstants.GAP_MEDIUM, 0));
        grid.setOpaque(false);
        grid.setBorder(BorderFactory.createEmptyBorder(
            UIConstants.GAP_MEDIUM, UIConstants.GAP_LARGE,
            UIConstants.GAP_LARGE,  UIConstants.GAP_LARGE));

        Color[] cardColors = {
            new Color(59, 130, 246),   // blue  – Total Vehicles
            new Color(34, 197, 94),    // green – Available
            new Color(239, 68, 68),    // red   – Rented
            new Color(168, 85, 247)    // purple– Revenue
        };
        String[] icons  = {"🚘", "✅", "🔑", "💰"};
        String[] labels = {"Total Vehicles", "Available", "Currently Rented", "Total Revenue (₹)"};

        lblTotal     = makeStatLabel("—");
        lblAvailable = makeStatLabel("—");
        lblRented    = makeStatLabel("—");
        lblRevenue   = makeStatLabel("—");
        JLabel[] statLabels = {lblTotal, lblAvailable, lblRented, lblRevenue};

        for (int i = 0; i < 4; i++) {
            grid.add(buildCard(cardColors[i], icons[i], labels[i], statLabels[i]));
        }
        add(grid, BorderLayout.CENTER);

        // --- Quick-tips footer ---
        JLabel tip = new JLabel("💡  Use the sidebar to add vehicles, rent them out, and track history.");
        tip.setFont(UIConstants.FONT_SMALL);
        tip.setForeground(UIConstants.TEXT_SECONDARY);
        tip.setBorder(BorderFactory.createEmptyBorder(0, UIConstants.GAP_LARGE, UIConstants.GAP_LARGE, 0));
        add(tip, BorderLayout.SOUTH);
    }

    /**
     * Creates a single stat card as a custom-painted rounded panel.
     *
     * @param accentColor card gradient accent colour
     * @param icon        emoji icon shown in the top-right
     * @param label       descriptive stat name
     * @param numLabel    the mutable number label to embed
     */
    private JPanel buildCard(Color accentColor, String icon, String label, JLabel numLabel) {
        // RoundedCard overrides paintComponent for the gradient/shadow effect
        JPanel card = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                    RenderingHints.VALUE_ANTIALIAS_ON);
                // Subtle shadow
                g2.setColor(new Color(0, 0, 0, 20));
                g2.fillRoundRect(4, 4, getWidth() - 4, getHeight() - 4,
                                 UIConstants.CARD_RADIUS, UIConstants.CARD_RADIUS);
                // Card body
                g2.setColor(UIConstants.CARD_BG);
                g2.fillRoundRect(0, 0, getWidth() - 4, getHeight() - 4,
                                 UIConstants.CARD_RADIUS, UIConstants.CARD_RADIUS);
                // Coloured top accent bar
                g2.setColor(accentColor);
                g2.fillRoundRect(0, 0, getWidth() - 4, UIConstants.CARD_RADIUS * 2,
                                 UIConstants.CARD_RADIUS, UIConstants.CARD_RADIUS);
                g2.fillRect(0, UIConstants.CARD_RADIUS, getWidth() - 4, UIConstants.CARD_RADIUS);
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0; gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets(16, 0, 4, 0);
        gbc.weightx = 1.0;

        // Icon + label row
        JLabel iconLbl = new JLabel(icon);
        iconLbl.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 24));
        card.add(iconLbl, gbc);

        gbc.gridy = 1; gbc.insets = new Insets(0, 0, 4, 0);
        card.add(numLabel, gbc);

        JLabel nameLbl = new JLabel(label);
        nameLbl.setFont(UIConstants.FONT_STAT_LABEL);
        nameLbl.setForeground(UIConstants.TEXT_SECONDARY);
        gbc.gridy = 2; gbc.insets = new Insets(0, 0, 0, 0);
        card.add(nameLbl, gbc);

        return card;
    }

    /** Creates the large bold number label used inside stat cards. */
    private JLabel makeStatLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(UIConstants.FONT_STAT_NUMBER);
        lbl.setForeground(UIConstants.TEXT_PRIMARY);
        return lbl;
    }

    /** Builds the "Dashboard" section header with title and subtitle. */
    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(BorderFactory.createEmptyBorder(
            UIConstants.GAP_LARGE, UIConstants.GAP_LARGE,
            UIConstants.GAP_SMALL, UIConstants.GAP_LARGE));

        JLabel title = new JLabel("Dashboard");
        title.setFont(UIConstants.FONT_TITLE);
        title.setForeground(UIConstants.TEXT_PRIMARY);

        JLabel subtitle = new JLabel("Live overview of your fleet and revenue");
        subtitle.setFont(UIConstants.FONT_BODY);
        subtitle.setForeground(UIConstants.TEXT_SECONDARY);

        JPanel text = new JPanel(new GridLayout(2, 1, 0, 2));
        text.setOpaque(false);
        text.add(title);
        text.add(subtitle);
        header.add(text, BorderLayout.CENTER);
        return header;
    }

    /**
     * Reloads statistics from the service and updates the stat label text.
     * Called by MainFrame whenever a navigation switch lands on this panel.
     */
    public void refresh() {
        try {
            double[] stats = service.getDashboardStats();
            lblTotal.setText(String.valueOf((int) stats[0]));
            lblAvailable.setText(String.valueOf((int) stats[1]));
            lblRented.setText(String.valueOf((int) stats[2]));
            lblRevenue.setText(String.format("%.0f", stats[3]));
        } catch (RentalException e) {
            // Non-critical; show placeholder rather than crashing
            lblTotal.setText("?");
            lblAvailable.setText("?");
            lblRented.setText("?");
            lblRevenue.setText("?");
        }
    }
}
