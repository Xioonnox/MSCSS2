package com.musicschool.ui;

import com.musicschool.exception.DataException;
import com.musicschool.exception.ScheduleConflictException;
import com.musicschool.exception.ValidationException;
import java.awt.Component;
import javax.swing.JComboBox;
import javax.swing.JOptionPane;

/** Central place for user-facing error handling and combo helpers. */
public final class Dialogs {
    private Dialogs() { }

    public static void handle(Component parent, Exception ex) {
        if (ex instanceof ValidationException || ex instanceof ScheduleConflictException || ex instanceof DataException) {
            JOptionPane.showMessageDialog(parent, ex.getMessage(), "Please check", JOptionPane.WARNING_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(parent, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void select(JComboBox<ComboItem> box, String label) {
        for (int i = 0; i < box.getItemCount(); i++) {
            if (box.getItemAt(i).getLabel().equals(label)) { box.setSelectedIndex(i); return; }
        }
    }

    public static int requireItem(JComboBox<ComboItem> box, String what) throws ValidationException {
        ComboItem item = (ComboItem) box.getSelectedItem();
        if (item == null) throw new ValidationException("Select a " + what + " (add one first if the list is empty).");
        return item.getId();
    }
}
