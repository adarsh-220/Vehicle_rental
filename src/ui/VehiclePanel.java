package ui;

import model.Vehicle;
import service.RentalException;
import service.RentalService;
import util.UIConstants;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.List;

/**
 * VehiclePanel — displays the full vehicle fleet in a styled table with:
 *   - Alternating row colours
 *   - Coloured pill badges for availability status
 *   - Per-row Edit and Delete action buttons
 *   - An "Add Vehicle" form below (or above) the table
 *
 * The GUI calls RentalService exclusively — no DAO access from here.
 */
public class VehiclePanel extends JPanel {

    private final RentalService service;
    private final Runnable      onDataChanged;   // callback to refresh other panels

    private JTable          table;
    private DefaultTableModel tableModel;

    // Form field references
    private JTextField  txtName;
    private JComboBox<String> cmbType;
    private JTextField  txtRate;
    private JLabel      lblError;

    public VehiclePanel(RentalService service, Runnable onDataChanged) {
        this.service       = service;
        this.onDataChanged = onDataChanged;
        setBackground(UIConstants.CONTENT_BG);
        setLayout(new BorderLayout(0, UIConstants.GAP_MEDIUM));
        initComponents();
    }

    /** Builds the header, table panel, and add-vehicle form. */
    private void initComponents() {
        add(buildHeader(),    BorderLayout.NORTH);
        add(buildTablePanel(), BorderLayout.CENTER);
        add(buildAddForm(),    BorderLayout.SOUTH);
    }

    // ------------------------------------------------------------------ //
    //  Header                                                             //
    // ------------------------------------------------------------------ //

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(BorderFactory.createEmptyBorder(
            UIConstants.GAP_LARGE, UIConstants.GAP_LARGE,
            0, UIConstants.GAP_LARGE));

        JLabel title = new JLabel("Vehicle Fleet");
        title.setFont(UIConstants.FONT_TITLE);
        title.setForeground(UIConstants.TEXT_PRIMARY);

        JLabel sub = new JLabel("Manage your fleet — add, edit, or remove vehicles");
        sub.setFont(UIConstants.FONT_BODY);
        sub.setForeground(UIConstants.TEXT_SECONDARY);

        JPanel text = new JPanel(new GridLayout(2, 1, 0, 2));
        text.setOpaque(false);
        text.add(title);
        text.add(sub);
        header.add(text, BorderLayout.WEST);
        return header;
    }

    // ------------------------------------------------------------------ //
    //  Table                                                              //
    // ------------------------------------------------------------------ //

    /** Creates the vehicle table wrapped in a styled scroll pane. */
    private JPanel buildTablePanel() {
        String[] columns = {"ID", "Name", "Type", "Rate/Day (₹)", "Status", "Edit", "Delete"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
            @Override public Class<?> getColumnClass(int col) {
                return (col == 5 || col == 6) ? JButton.class : Object.class;
            }
        };

        table = new JTable(tableModel);
        table.setRowHeight(40);
        table.setShowVerticalLines(false);
        table.setGridColor(UIConstants.CARD_BORDER);
        table.setFont(UIConstants.FONT_BODY);
        table.setSelectionBackground(new Color(219, 234, 254));
        table.setFillsViewportHeight(true);

        // Alternating row colours
        table.setDefaultRenderer(Object.class, new AlternatingRowRenderer());

        // Status pill renderer
        table.getColumnModel().getColumn(4).setCellRenderer(new StatusPillRenderer());

        // Invisible edit/delete button columns rendered as styled buttons
        table.getColumnModel().getColumn(5).setCellRenderer(new ButtonRenderer("Edit",   UIConstants.WARNING));
        table.getColumnModel().getColumn(6).setCellRenderer(new ButtonRenderer("Delete", UIConstants.DANGER));
        table.getColumnModel().getColumn(5).setCellEditor(new ButtonEditor(new JCheckBox(), "Edit",   this::onEdit));
        table.getColumnModel().getColumn(6).setCellEditor(new ButtonEditor(new JCheckBox(), "Delete", this::onDelete));

        // Column widths
        int[] widths = {50, 200, 80, 110, 100, 70, 70};
        for (int i = 0; i < widths.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }

        // Styled header
        JTableHeader header = table.getTableHeader();
        header.setBackground(UIConstants.TABLE_HEADER_BG);
        header.setForeground(UIConstants.TABLE_HEADER_FG);
        header.setFont(UIConstants.FONT_HEADING);
        header.setPreferredSize(new Dimension(0, 40));
        header.setReorderingAllowed(false);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(UIConstants.CARD_BG);

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);
        wrapper.setBorder(BorderFactory.createEmptyBorder(
            UIConstants.GAP_SMALL, UIConstants.GAP_LARGE, 0, UIConstants.GAP_LARGE));
        wrapper.add(scroll, BorderLayout.CENTER);
        return wrapper;
    }

    // ------------------------------------------------------------------ //
    //  Add-vehicle form                                                   //
    // ------------------------------------------------------------------ //

    /** Builds the compact Add Vehicle form at the bottom of the panel. */
    private JPanel buildAddForm() {
        JPanel card = createCardPanel();
        card.setLayout(new GridBagLayout());
        card.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets  = new Insets(6, 6, 6, 6);
        gbc.fill    = GridBagConstraints.HORIZONTAL;
        gbc.anchor  = GridBagConstraints.WEST;

        // Row 0: section title
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 6;
        JLabel formTitle = new JLabel("➕  Add New Vehicle");
        formTitle.setFont(UIConstants.FONT_HEADING);
        formTitle.setForeground(UIConstants.TEXT_PRIMARY);
        card.add(formTitle, gbc);

        // Row 1: form fields
        gbc.gridwidth = 1; gbc.gridy = 1;

        gbc.gridx = 0; gbc.weightx = 0;
        card.add(makeLabel("Vehicle Name"), gbc);

        gbc.gridx = 1; gbc.weightx = 1.5;
        txtName = makePlaceholderField("e.g. Toyota Camry");
        card.add(txtName, gbc);

        gbc.gridx = 2; gbc.weightx = 0;
        card.add(makeLabel("Type"), gbc);

        gbc.gridx = 3; gbc.weightx = 0.8;
        cmbType = new JComboBox<>(new String[]{"Car", "Bike", "Truck"});
        cmbType.setFont(UIConstants.FONT_BODY);
        card.add(cmbType, gbc);

        gbc.gridx = 4; gbc.weightx = 0;
        card.add(makeLabel("Rate/Day (₹)"), gbc);

        gbc.gridx = 5; gbc.weightx = 0.8;
        txtRate = makePlaceholderField("e.g. 1500");
        card.add(txtRate, gbc);

        // Row 2: error label + add button
        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 5; gbc.weightx = 1;
        lblError = new JLabel(" ");
        lblError.setFont(UIConstants.FONT_SMALL);
        lblError.setForeground(UIConstants.ERROR_TEXT);
        card.add(lblError, gbc);

        gbc.gridx = 5; gbc.gridwidth = 1; gbc.weightx = 0;
        JButton btnAdd = makePrimaryButton("Add Vehicle");
        btnAdd.addActionListener(e -> onAddVehicle());
        card.add(btnAdd, gbc);

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);
        wrapper.setBorder(BorderFactory.createEmptyBorder(0, UIConstants.GAP_LARGE,
                                                          UIConstants.GAP_LARGE, UIConstants.GAP_LARGE));
        wrapper.add(card, BorderLayout.CENTER);
        return wrapper;
    }

    // ------------------------------------------------------------------ //
    //  Event handlers                                                     //
    // ------------------------------------------------------------------ //

    /** Called when the Add Vehicle button is pressed. */
    private void onAddVehicle() {
        lblError.setText(" ");
        String name = txtName.getText().trim();
        String type = (String) cmbType.getSelectedItem();
        String rateText = txtRate.getText().trim();

        try {
            double rate = parseRate(rateText);
            service.addVehicle(name, type, rate);
            txtName.setText("");
            txtRate.setText("");
            refresh();
            onDataChanged.run();
            JOptionPane.showMessageDialog(this,
                "Vehicle \"" + name + "\" added successfully!",
                "Success", JOptionPane.INFORMATION_MESSAGE);
        } catch (RentalException e) {
            lblError.setText(e.getMessage());
        } catch (NumberFormatException e) {
            lblError.setText("Rate per day must be a valid number.");
        }
    }

    /**
     * Called when the Edit button on a table row is clicked.
     * Opens a dialog pre-filled with the vehicle's current data.
     *
     * @param row the selected table row index
     */
    private void onEdit(int row) {
        int id    = (int) tableModel.getValueAt(row, 0);
        String currentName = tableModel.getValueAt(row, 1).toString();
        String rateStr     = tableModel.getValueAt(row, 3).toString();

        JTextField editName = makePlaceholderField(currentName);
        editName.setText(currentName);
        JTextField editRate = makePlaceholderField(rateStr);
        editRate.setText(rateStr);
        JLabel editError = new JLabel(" ");
        editError.setFont(UIConstants.FONT_SMALL);
        editError.setForeground(UIConstants.ERROR_TEXT);

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 4, 4, 4); g.fill = GridBagConstraints.HORIZONTAL;
        g.gridx = 0; g.gridy = 0; form.add(makeLabel("Name:"), g);
        g.gridx = 1; form.add(editName, g);
        g.gridx = 0; g.gridy = 1; form.add(makeLabel("Rate/Day (₹):"), g);
        g.gridx = 1; form.add(editRate, g);
        g.gridx = 0; g.gridy = 2; g.gridwidth = 2; form.add(editError, g);

        int result = JOptionPane.showConfirmDialog(this, form,
            "Edit Vehicle (ID " + id + ")", JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            try {
                double newRate = parseRate(editRate.getText().trim());
                service.updateVehicle(id, editName.getText().trim(), newRate);
                refresh();
                onDataChanged.run();
            } catch (RentalException e) {
                JOptionPane.showMessageDialog(this, e.getMessage(), "Validation Error",
                    JOptionPane.WARNING_MESSAGE);
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Rate must be a valid number.",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
            }
        }
    }

    /**
     * Called when the Delete button on a table row is clicked.
     * Asks for confirmation before delegating to the service.
     *
     * @param row the selected table row index
     */
    private void onDelete(int row) {
        int id   = (int) tableModel.getValueAt(row, 0);
        String nm = tableModel.getValueAt(row, 1).toString();

        int confirm = JOptionPane.showConfirmDialog(this,
            "Delete vehicle \"" + nm + "\" (ID " + id + ")?\nThis cannot be undone.",
            "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                service.deleteVehicle(id);
                refresh();
                onDataChanged.run();
            } catch (RentalException e) {
                JOptionPane.showMessageDialog(this, e.getMessage(),
                    "Cannot Delete", JOptionPane.WARNING_MESSAGE);
            }
        }
    }

    // ------------------------------------------------------------------ //
    //  Refresh                                                            //
    // ------------------------------------------------------------------ //

    /**
     * Reloads all vehicles from the service and repopulates the table.
     * Called by MainFrame on every navigation switch to this panel.
     */
    public void refresh() {
        tableModel.setRowCount(0);
        try {
            List<Vehicle> vehicles = service.getAllVehicles();
            for (Vehicle v : vehicles) {
                tableModel.addRow(new Object[]{
                    v.getId(),
                    v.getName(),
                    v.getType(),
                    String.format("%.2f", v.getRatePerDay()),
                    v.isAvailable() ? "Available" : "Rented",
                    "Edit",
                    "Delete"
                });
            }
        } catch (RentalException e) {
            JOptionPane.showMessageDialog(this,
                "Failed to load vehicles:\n" + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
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
        JTextField tf = new JTextField(12);
        tf.setFont(UIConstants.FONT_BODY);
        tf.putClientProperty("JTextField.placeholderText", placeholder);
        return tf;
    }

    private JButton makePrimaryButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(UIConstants.FONT_BODY);
        btn.setBackground(UIConstants.BUTTON_PRIMARY);
        btn.setForeground(Color.WHITE);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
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

    /** Creates a white card panel with rounded border painted in paintComponent. */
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

    /** Parses a rate string, throwing NumberFormatException on bad input. */
    private double parseRate(String text) {
        if (text == null || text.isBlank()) throw new NumberFormatException("empty");
        return Double.parseDouble(text);
    }

    // ------------------------------------------------------------------ //
    //  Inner renderer / editor classes                                   //
    // ------------------------------------------------------------------ //

    /** Paints alternating row background colours. */
    private static class AlternatingRowRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int col) {
            Component c = super.getTableCellRendererComponent(
                    table, value, isSelected, hasFocus, row, col);
            if (!isSelected) {
                c.setBackground(row % 2 == 0
                    ? UIConstants.TABLE_ROW_EVEN
                    : UIConstants.TABLE_ROW_ODD);
            }
            return c;
        }
    }

    /** Renders the "Available" / "Rented" cell as a coloured pill badge. */
    private static class StatusPillRenderer extends JLabel implements TableCellRenderer {
        StatusPillRenderer() {
            setOpaque(false);
            setHorizontalAlignment(CENTER);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int col) {
            setText(value == null ? "" : value.toString());
            return this;
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                RenderingHints.VALUE_ANTIALIAS_ON);
            // Row background
            Color bg = (getParent() != null && getParent() instanceof JViewport)
                ? UIConstants.TABLE_ROW_EVEN : UIConstants.TABLE_ROW_EVEN;
            // Pill colour
            boolean avail = "Available".equalsIgnoreCase(getText());
            Color pill = avail ? UIConstants.STATUS_AVAILABLE : UIConstants.STATUS_RENTED;

            int pw = 80, ph = UIConstants.PILL_HEIGHT;
            int px = (getWidth() - pw) / 2;
            int py = (getHeight() - ph) / 2;

            // Background fill first
            g2.setColor(getBackground());
            g2.fillRect(0, 0, getWidth(), getHeight());

            // Pill background (semi-transparent)
            Color pillBg = new Color(pill.getRed(), pill.getGreen(), pill.getBlue(), 30);
            g2.setColor(pillBg);
            g2.fillRoundRect(px, py, pw, ph, ph, ph);
            // Pill border
            g2.setColor(pill);
            g2.drawRoundRect(px, py, pw, ph, ph, ph);
            // Text
            g2.setColor(pill);
            g2.setFont(UIConstants.FONT_SMALL);
            FontMetrics fm = g2.getFontMetrics();
            String t = getText();
            g2.drawString(t, px + (pw - fm.stringWidth(t)) / 2,
                          py + (ph + fm.getAscent() - fm.getDescent()) / 2);
            g2.dispose();
        }
    }

    /** Renders a styled button inside a table cell (display only). */
    private static class ButtonRenderer extends JButton implements TableCellRenderer {
        ButtonRenderer(String text, Color bg) {
            setText(text);
            setFont(UIConstants.FONT_SMALL);
            setBackground(bg);
            setForeground(Color.WHITE);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(true);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int col) {
            return this;
        }
    }

    /**
     * Makes the button cells actually respond to clicks by delegating
     * to the provided action callback with the clicked row index.
     */
    private static class ButtonEditor extends DefaultCellEditor {
        private final String            label;
        private final java.util.function.IntConsumer action;
        private int currentRow;

        ButtonEditor(JCheckBox cb, String label,
                     java.util.function.IntConsumer action) {
            super(cb);
            this.label  = label;
            this.action = action;
        }

        @Override
        public Component getTableCellEditorComponent(JTable table, Object value,
                boolean isSelected, int row, int col) {
            currentRow = row;
            Color bg = "Edit".equals(label) ? UIConstants.WARNING : UIConstants.DANGER;
            JButton btn = new JButton(label);
            btn.setFont(UIConstants.FONT_SMALL);
            btn.setBackground(bg);
            btn.setForeground(Color.WHITE);
            btn.setBorderPainted(false);
            btn.addActionListener(e -> {
                fireEditingStopped();
                action.accept(currentRow);
            });
            return btn;
        }

        @Override public Object getCellEditorValue() { return label; }
    }
}
