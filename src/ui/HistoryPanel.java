package ui;

import model.RentalRecord;
import service.RentalException;
import service.RentalService;
import util.UIConstants;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.util.List;

/**
 * HistoryPanel — shows the complete rental history as a styled, read-only table.
 *
 * Displays rental ID, vehicle name, customer, days, total cost, rent date,
 * and return date ("Active" if not yet returned). Alternating row colours
 * and a custom "Active" cell renderer keep the table readable.
 */
public class HistoryPanel extends JPanel {

    private final RentalService   service;
    private       DefaultTableModel tableModel;

    public HistoryPanel(RentalService service) {
        this.service = service;
        setBackground(UIConstants.CONTENT_BG);
        setLayout(new BorderLayout());
        initComponents();
    }

    private void initComponents() {
        add(buildHeader(),     BorderLayout.NORTH);
        add(buildTablePanel(), BorderLayout.CENTER);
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

        JLabel title = new JLabel("Rental History");
        title.setFont(UIConstants.FONT_TITLE);
        title.setForeground(UIConstants.TEXT_PRIMARY);

        JLabel sub = new JLabel("Complete log of all past and active rentals");
        sub.setFont(UIConstants.FONT_BODY);
        sub.setForeground(UIConstants.TEXT_SECONDARY);

        h.add(title);
        h.add(sub);
        return h;
    }

    // ------------------------------------------------------------------ //
    //  History table                                                      //
    // ------------------------------------------------------------------ //

    private JPanel buildTablePanel() {
        String[] cols = {"ID", "Vehicle", "Customer", "Days", "Total (₹)", "Rent Date", "Return Date"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        JTable table = new JTable(tableModel);
        table.setRowHeight(38);
        table.setShowVerticalLines(false);
        table.setGridColor(UIConstants.CARD_BORDER);
        table.setFont(UIConstants.FONT_BODY);
        table.setSelectionBackground(new Color(219, 234, 254));
        table.setFillsViewportHeight(true);

        // Alternating rows + special renderer for "Active" return-date cells
        table.setDefaultRenderer(Object.class, new HistoryRowRenderer());

        // Column widths
        int[] widths = {50, 160, 160, 60, 100, 110, 110};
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
            UIConstants.GAP_SMALL, UIConstants.GAP_LARGE,
            UIConstants.GAP_LARGE, UIConstants.GAP_LARGE));
        wrapper.add(scroll, BorderLayout.CENTER);
        return wrapper;
    }

    // ------------------------------------------------------------------ //
    //  Refresh                                                            //
    // ------------------------------------------------------------------ //

    /**
     * Reloads the full rental history from the service.
     */
    public void refresh() {
        tableModel.setRowCount(0);
        try {
            List<RentalRecord> records = service.getAllRentals();
            for (RentalRecord r : records) {
                String returnDate = (r.getReturnDate() != null)
                    ? r.getReturnDate().toString()
                    : "Active";
                tableModel.addRow(new Object[]{
                    r.getRentalId(),
                    r.getVehicleName(),
                    r.getCustomerName(),
                    r.getDays(),
                    String.format("%.2f", r.getTotalAmount()),
                    r.getRentDate().toString(),
                    returnDate
                });
            }
        } catch (RentalException e) {
            JOptionPane.showMessageDialog(this,
                "Failed to load history:\n" + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ------------------------------------------------------------------ //
    //  Renderers                                                          //
    // ------------------------------------------------------------------ //

    /**
     * Row renderer that applies alternating background colours and highlights
     * "Active" return-date cells in green to make ongoing rentals stand out.
     */
    private static class HistoryRowRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int col) {
            Component c = super.getTableCellRendererComponent(
                    table, value, isSelected, hasFocus, row, col);

            // Alternating row colour
            if (!isSelected) {
                c.setBackground(row % 2 == 0
                    ? UIConstants.TABLE_ROW_EVEN
                    : UIConstants.TABLE_ROW_ODD);
                c.setForeground(UIConstants.TEXT_PRIMARY);
            }

            // "Active" return-date cells get a green foreground
            if (col == 6 && "Active".equals(value)) {
                c.setForeground(UIConstants.STATUS_AVAILABLE);
                ((JLabel) c).setFont(UIConstants.FONT_BODY.deriveFont(Font.BOLD));
            } else {
                ((JLabel) c).setFont(UIConstants.FONT_BODY);
            }

            return c;
        }
    }
}
