package com.musicschool.ui;

import com.musicschool.exception.ValidationException;
import java.awt.*;
import com.musicschool.exception.DataException;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

/** Abstract CRUD screen: a form on top, a table in the middle, buttons below. */
public abstract class EntityPanel extends JPanel implements Refreshable {
    protected final DefaultTableModel model;
    protected final JTable table = new JTable();

    private interface Task { void run() throws Exception; }

    protected EntityPanel(String[] columns) {
        super(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        model = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table.setModel(model);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(24);
    }

    // ---- to be supplied by each concrete screen ----
    protected abstract JPanel buildForm();
    protected abstract List<Object[]> fetch() throws DataException;
    protected abstract void populate(Object[] row);
    protected abstract void clearForm();
    protected abstract void insert() throws Exception;
    protected abstract void update(int id) throws Exception;
    protected abstract void delete(int id) throws Exception;
    protected void onRefresh() throws DataException { }

    /** Must be called at the end of every subclass constructor. */
    protected void init() {
        add(buildForm(), BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(buttons(), BorderLayout.SOUTH);
        table.getSelectionModel().addListSelectionListener(e -> {
            int r = table.getSelectedRow();
            if (!e.getValueIsAdjusting() && r >= 0) populate(rowAt(r));
        });
        refresh();
    }

    private JPanel buttons() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        JButton add = new JButton("Add"), upd = new JButton("Update"), del = new JButton("Delete"),
                clr = new JButton("Clear"), ref = new JButton("Refresh");
        add.addActionListener(e -> attempt(() -> { insert(); clearForm(); }));
        upd.addActionListener(e -> attempt(() -> update(selectedId())));
        del.addActionListener(e -> {
            if (table.getSelectedRow() < 0) { attempt(() -> selectedId()); return; }
            if (JOptionPane.showConfirmDialog(this, "Delete the selected record?", "Confirm",
                    JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                attempt(() -> { delete(selectedId()); clearForm(); });
            }
        });
        clr.addActionListener(e -> { table.clearSelection(); clearForm(); });
        ref.addActionListener(e -> refresh());
        for (JButton b : new JButton[]{add, upd, del, clr, ref}) p.add(b);
        return p;
    }

    private void attempt(Task t) {
        try {
            t.run();
            refresh();
        } catch (Exception ex) {
            Dialogs.handle(this, ex);
        }
    }

    private int selectedId() throws ValidationException {
        int r = table.getSelectedRow();
        if (r < 0) throw new ValidationException("Select a row in the table first.");
        return (Integer) model.getValueAt(r, 0);
    }

    private Object[] rowAt(int r) {
        Object[] row = new Object[model.getColumnCount()];
        for (int c = 0; c < row.length; c++) row[c] = model.getValueAt(r, c);
        return row;
    }

    @Override
    public void refresh() {
        try {
            onRefresh();
            model.setRowCount(0);
            for (Object[] row : fetch()) model.addRow(row);
        } catch (DataException ex) {
            Dialogs.handle(this, ex);
        }
    }

    protected static JPanel formPanel(String[] labels, JComponent[] fields) {
        JPanel p = new JPanel(new GridLayout(0, 4, 8, 6));
        for (int i = 0; i < labels.length; i++) { p.add(new JLabel(labels[i])); p.add(fields[i]); }
        if (labels.length % 2 == 1) { p.add(new JLabel()); p.add(new JLabel()); }
        return p;
    }
}
