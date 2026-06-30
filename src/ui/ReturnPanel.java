package ui;

import model.Vehicle;
import service.RentalException;
import service.RentalService;
import util.UIConstants;

import javax.swing.*;
import java.awt.*;
import java.util.List;

/**
 * ReturnPanel — form to process the return of a currently-rented vehicle.
 *
 * Displays a dropdown of rented (unavailable) vehicles. On confirmation,
 * calls RentalService.returnVehicle() and triggers a cross-panel refresh.
 */
public class ReturnPanel extends JPanel {

    private final RentalService service;
    private final Runnable      onDataChanged;

    private JComboBox<VehicleItem> cmbVehicle;
    private JLabel                 lblError;
    private JLabel                 lblInfo;

    public ReturnPanel(RentalService service, Runnable onDataChanged) {
        this.service       = service;
        this.onDataChanged = onDataChanged;
        setBackground(UIConstants.CONTENT_BG);
        setLayout(new BorderLayout());
        initComponents();
    }

    private void initComponents() {
        add(buildHeader(), BorderLayout.NORTH);
        add(buildForm(),   BorderLayout.CENTER);
    }

    // ------------------------------------------------------------------ //
    //  Header                                                             //
    // ------------------------------------------------------------------ //

    private JPanel buildHeader() {
        JPanel h = new JPanel(new GridLayout(2, 1, 0, 2));
        h.setOpaque(false);
        h.setBorder(BorderFactory.createEmptyBorder(
            UIConstants.GAP_LARGE, UIConstants.GAP_LARGE,
            UIConstants.GAP_SMALL, UIConstants.GAP_LARGE));

        JLabel title = new JLabel("Return a Vehicle");
        title.setFont(UIConstants.FONT_TITLE);
        title.setForeground(UIConstants.TEXT_PRIMARY);

        JLabel sub = new JLabel("Select a rented vehicle to mark as returned");
        sub.setFont(UIConstants.FONT_BODY);
        sub.setForeground(UIConstants.TEXT_SECONDARY);

        h.add(title);
        h.add(sub);
        return h;
    }

    // ------------------------------------------------------------------ //
    //  Return form                                                        //
    // ------------------------------------------------------------------ //

    private JPanel buildForm() {
        // Use BorderLayout so the card fills the available space properly
        JPanel outer = new JPanel(new BorderLayout());
        outer.setOpaque(false);
        outer.setBorder(BorderFactory.createEmptyBorder(
            UIConstants.GAP_MEDIUM, UIConstants.GAP_LARGE * 2,
            UIConstants.GAP_LARGE,  UIConstants.GAP_LARGE * 2));

        JPanel card = createCardPanel();
        card.setLayout(new GridBagLayout());
        card.setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));
        // No setPreferredSize — GridBagLayout computes natural height from children

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill    = GridBagConstraints.HORIZONTAL;
        gbc.anchor  = GridBagConstraints.WEST;
        gbc.insets  = new Insets(8, 0, 4, 0);
        gbc.weightx = 1.0;

        int row = 0;

        // Vehicle dropdown — shows only rented vehicles
        gbc.gridy = row++; card.add(makeLabel("Select Rented Vehicle"), gbc);
        cmbVehicle = new JComboBox<>();
        cmbVehicle.setFont(UIConstants.FONT_BODY);
        cmbVehicle.addActionListener(e -> updateInfoLabel());
        gbc.gridy = row++; card.add(cmbVehicle, gbc);

        // Info label showing vehicle details
        lblInfo = new JLabel(" ");
        lblInfo.setFont(UIConstants.FONT_BODY);
        lblInfo.setForeground(UIConstants.TEXT_SECONDARY);
        gbc.gridy = row++;
        gbc.insets = new Insets(12, 0, 4, 0);
        card.add(lblInfo, gbc);
        gbc.insets = new Insets(8, 0, 4, 0);

        // Inline error
        lblError = new JLabel(" ");
        lblError.setFont(UIConstants.FONT_SMALL);
        lblError.setForeground(UIConstants.ERROR_TEXT);
        gbc.gridy = row++; card.add(lblError, gbc);

        // Return button
        JButton btnReturn = makeDangerButton("↩️  Confirm Return");
        btnReturn.addActionListener(e -> onConfirmReturn());
        gbc.gridy = row;
        gbc.insets = new Insets(8, 0, 0, 0);
        card.add(btnReturn, gbc);

        outer.add(card, BorderLayout.CENTER);
        return outer;
    }

    // ------------------------------------------------------------------ //
    //  Handlers                                                           //
    // ------------------------------------------------------------------ //

    /** Updates the info label when a different vehicle is selected. */
    private void updateInfoLabel() {
        VehicleItem item = (VehicleItem) cmbVehicle.getSelectedItem();
        if (item != null) {
            lblInfo.setText(String.format("Type: %s  ·  Rate: ₹%.2f/day",
                item.vehicle.getType(), item.vehicle.getRatePerDay()));
        } else {
            lblInfo.setText(" ");
        }
    }

    /** Confirms the return, delegates to service, and refreshes the UI. */
    private void onConfirmReturn() {
        lblError.setText(" ");
        VehicleItem selected = (VehicleItem) cmbVehicle.getSelectedItem();

        if (selected == null) {
            lblError.setText("No rented vehicles to return.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
            "Mark \"" + selected.vehicle.getName() + "\" as returned?",
            "Confirm Return", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                service.returnVehicle(selected.vehicle.getId());
                JOptionPane.showMessageDialog(this,
                    "\"" + selected.vehicle.getName() + "\" has been returned successfully.",
                    "Return Confirmed", JOptionPane.INFORMATION_MESSAGE);
                refresh();
                onDataChanged.run();
            } catch (RentalException e) {
                lblError.setText(e.getMessage());
            }
        }
    }

    // ------------------------------------------------------------------ //
    //  Refresh                                                            //
    // ------------------------------------------------------------------ //

    /**
     * Reloads the vehicle dropdown to show only currently rented vehicles.
     */
    public void refresh() {
        cmbVehicle.removeAllItems();
        try {
            List<Vehicle> all = service.getAllVehicles();
            for (Vehicle v : all) {
                if (!v.isAvailable()) {
                    cmbVehicle.addItem(new VehicleItem(v));
                }
            }
        } catch (RentalException e) {
            lblError.setText("Could not load vehicles: " + e.getMessage());
        }
        updateInfoLabel();
    }

    // ------------------------------------------------------------------ //
    //  Helpers                                                            //
    // ------------------------------------------------------------------ //

    private JLabel makeLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(UIConstants.FONT_BODY);
        l.setForeground(UIConstants.TEXT_PRIMARY);
        return l;
    }

    private JButton makeDangerButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(UIConstants.FONT_HEADING);
        btn.setBackground(UIConstants.DANGER);
        btn.setForeground(Color.WHITE);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(0, 40));
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseEntered(java.awt.event.MouseEvent e) {
                btn.setBackground(new Color(185, 28, 28));
            }
            @Override public void mouseExited(java.awt.event.MouseEvent e) {
                btn.setBackground(UIConstants.DANGER);
            }
        });
        return btn;
    }

    private JPanel createCardPanel() {
        return new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                    RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(UIConstants.CARD_BG);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1,
                                 UIConstants.CARD_RADIUS, UIConstants.CARD_RADIUS);
                g2.setColor(UIConstants.CARD_BORDER);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1,
                                 UIConstants.CARD_RADIUS, UIConstants.CARD_RADIUS);
                g2.dispose();
            }
        };
    }

    /** Wraps a Vehicle for ComboBox display. */
    private static class VehicleItem {
        final Vehicle vehicle;

        VehicleItem(Vehicle v) { this.vehicle = v; }

        @Override
        public String toString() {
            return String.format("[%s] %s", vehicle.getType(), vehicle.getName());
        }
    }
}
