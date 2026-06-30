package ui;

import model.RentalRecord;
import model.Vehicle;
import service.RentalException;
import service.RentalService;
import util.UIConstants;

import javax.swing.*;
import java.awt.*;
import java.util.List;

/**
 * RentPanel — form to rent an available vehicle to a customer.
 *
 * Lets the user pick a vehicle from a dropdown (only available ones shown),
 * enter a customer name and number of days, see the live cost estimate,
 * and confirm the rental. All business rules are enforced by RentalService;
 * the panel only handles display and input collection.
 */
public class RentPanel extends JPanel {

    private final RentalService service;
    private final Runnable      onDataChanged;

    private JComboBox<VehicleItem> cmbVehicle;
    private JTextField             txtCustomer;
    private JTextField             txtDays;
    private JLabel                 lblCostPreview;
    private JLabel                 lblError;

    public RentPanel(RentalService service, Runnable onDataChanged) {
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

        JLabel title = new JLabel("Rent a Vehicle");
        title.setFont(UIConstants.FONT_TITLE);
        title.setForeground(UIConstants.TEXT_PRIMARY);

        JLabel sub = new JLabel("Select an available vehicle and enter rental details");
        sub.setFont(UIConstants.FONT_BODY);
        sub.setForeground(UIConstants.TEXT_SECONDARY);

        h.add(title);
        h.add(sub);
        return h;
    }

    // ------------------------------------------------------------------ //
    //  Rental form                                                        //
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

        // Vehicle selector
        gbc.gridy = row++; card.add(makeLabel("Select Vehicle"), gbc);
        cmbVehicle = new JComboBox<>();
        cmbVehicle.setFont(UIConstants.FONT_BODY);
        cmbVehicle.addActionListener(e -> updateCostPreview());
        gbc.gridy = row++; card.add(cmbVehicle, gbc);

        // Customer name
        gbc.gridy = row++; card.add(makeLabel("Customer Name"), gbc);
        txtCustomer = makePlaceholderField("Full name of the customer");
        gbc.gridy = row++; card.add(txtCustomer, gbc);

        // Days
        gbc.gridy = row++; card.add(makeLabel("Number of Days"), gbc);
        txtDays = makePlaceholderField("e.g. 3");
        txtDays.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { updateCostPreview(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { updateCostPreview(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) {}
        });
        gbc.gridy = row++; card.add(txtDays, gbc);

        // Cost preview
        lblCostPreview = new JLabel("Estimated cost: ₹ —");
        lblCostPreview.setFont(UIConstants.FONT_HEADING);
        lblCostPreview.setForeground(UIConstants.ACCENT);
        gbc.gridy = row++;
        gbc.insets = new Insets(12, 0, 4, 0);
        card.add(lblCostPreview, gbc);
        gbc.insets = new Insets(8, 0, 4, 0);

        // Inline error
        lblError = new JLabel(" ");
        lblError.setFont(UIConstants.FONT_SMALL);
        lblError.setForeground(UIConstants.ERROR_TEXT);
        gbc.gridy = row++; card.add(lblError, gbc);

        // Submit button
        JButton btnRent = makePrimaryButton("📋  Confirm Rental");
        btnRent.addActionListener(e -> onConfirmRent());
        gbc.gridy = row;
        gbc.insets = new Insets(8, 0, 0, 0);
        card.add(btnRent, gbc);

        outer.add(card, BorderLayout.CENTER);
        return outer;
    }

    // ------------------------------------------------------------------ //
    //  Live cost estimate                                                 //
    // ------------------------------------------------------------------ //

    /**
     * Recalculates and displays the estimated rental cost whenever the user
     * changes the vehicle selection or updates the days field.
     * Uses the polymorphic calculateRent() from the selected Vehicle object.
     */
    private void updateCostPreview() {
        VehicleItem selected = (VehicleItem) cmbVehicle.getSelectedItem();
        if (selected == null) {
            lblCostPreview.setText("Estimated cost: ₹ —");
            return;
        }
        try {
            int days = Integer.parseInt(txtDays.getText().trim());
            if (days > 0) {
                double cost = selected.vehicle.calculateRent(days);
                lblCostPreview.setText(String.format("Estimated cost: ₹ %.2f", cost));
            } else {
                lblCostPreview.setText("Estimated cost: ₹ —");
            }
        } catch (NumberFormatException ignored) {
            lblCostPreview.setText("Estimated cost: ₹ —");
        }
    }

    // ------------------------------------------------------------------ //
    //  Submit handler                                                     //
    // ------------------------------------------------------------------ //

    /** Validates form inputs, calls the service, and handles errors cleanly. */
    private void onConfirmRent() {
        lblError.setText(" ");
        VehicleItem selected = (VehicleItem) cmbVehicle.getSelectedItem();

        if (selected == null) {
            lblError.setText("No available vehicles to rent.");
            return;
        }

        String customer = txtCustomer.getText().trim();
        String daysText = txtDays.getText().trim();

        try {
            int days = Integer.parseInt(daysText);
            RentalRecord record = service.rentVehicle(selected.vehicle.getId(), customer, days);
            JOptionPane.showMessageDialog(this,
                String.format("<html><b>Rental confirmed!</b><br>" +
                              "Vehicle: %s<br>" +
                              "Customer: %s<br>" +
                              "Days: %d<br>" +
                              "Total: ₹ %.2f</html>",
                              record.getVehicleName(), record.getCustomerName(),
                              record.getDays(), record.getTotalAmount()),
                "Rental Success", JOptionPane.INFORMATION_MESSAGE);
            txtCustomer.setText("");
            txtDays.setText("");
            refresh();
            onDataChanged.run();
        } catch (NumberFormatException e) {
            lblError.setText("Days must be a whole number greater than zero.");
        } catch (RentalException e) {
            lblError.setText(e.getMessage());
        }
    }

    // ------------------------------------------------------------------ //
    //  Refresh                                                            //
    // ------------------------------------------------------------------ //

    /**
     * Reloads the vehicle dropdown to show only currently available vehicles.
     */
    public void refresh() {
        cmbVehicle.removeAllItems();
        try {
            List<Vehicle> all = service.getAllVehicles();
            for (Vehicle v : all) {
                if (v.isAvailable()) {
                    cmbVehicle.addItem(new VehicleItem(v));
                }
            }
        } catch (RentalException e) {
            lblError.setText("Could not load vehicles: " + e.getMessage());
        }
        updateCostPreview();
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

    private JTextField makePlaceholderField(String placeholder) {
        JTextField tf = new JTextField(20);
        tf.setFont(UIConstants.FONT_BODY);
        tf.putClientProperty("JTextField.placeholderText", placeholder);
        return tf;
    }

    private JButton makePrimaryButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(UIConstants.FONT_HEADING);
        btn.setBackground(UIConstants.BUTTON_PRIMARY);
        btn.setForeground(Color.WHITE);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(0, 40));
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseEntered(java.awt.event.MouseEvent e) {
                btn.setBackground(UIConstants.BUTTON_HOVER);
            }
            @Override public void mouseExited(java.awt.event.MouseEvent e) {
                btn.setBackground(UIConstants.BUTTON_PRIMARY);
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

    // ------------------------------------------------------------------ //
    //  VehicleItem wrapper for ComboBox display                          //
    // ------------------------------------------------------------------ //

    /**
     * Wraps a Vehicle so the JComboBox can display a friendly label
     * while retaining the full Vehicle object for ID lookups and cost calc.
     */
    private static class VehicleItem {
        final Vehicle vehicle;

        VehicleItem(Vehicle vehicle) {
            this.vehicle = vehicle;
        }

        @Override
        public String toString() {
            return String.format("[%s] %s  —  ₹%.2f/day",
                vehicle.getType(), vehicle.getName(), vehicle.getRatePerDay());
        }
    }
}
