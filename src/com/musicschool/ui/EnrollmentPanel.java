package com.musicschool.ui;

import com.musicschool.dao.ClassSessionDAO;
import com.musicschool.dao.EnrollmentDAO;
import com.musicschool.dao.StudentDAO;
import com.musicschool.exception.ValidationException;
import com.musicschool.model.ClassSession;
import com.musicschool.model.Student;
import com.musicschool.service.SchedulingService;
import java.awt.*;
import com.musicschool.exception.DataException;
import java.util.HashMap;
import java.util.Map;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

/** Enrol students into classes and view each class roster. */
public class EnrollmentPanel extends JPanel implements Refreshable {
    private final EnrollmentDAO enrollments = new EnrollmentDAO();
    private final SchedulingService service = new SchedulingService();
    private final Map<Integer, ClassSession> sessionById = new HashMap<>();
    private final JComboBox<ComboItem> student = new JComboBox<>();
    private final JComboBox<ComboItem> session = new JComboBox<>();
    private final JLabel status = new JLabel(" ");
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "Name", "Phone", "Email"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(model);
    private boolean loading;

    public EnrollmentPanel() {
        super(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        table.setRowHeight(24);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JPanel top = new JPanel(new GridLayout(0, 2, 8, 6));
        top.add(new JLabel("Class"));
        top.add(session);
        top.add(new JLabel("Student"));
        top.add(student);

        JButton enroll = new JButton("Enroll student");
        JButton remove = new JButton("Remove selected student");
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        buttons.add(enroll);
        buttons.add(remove);

        JPanel north = new JPanel(new BorderLayout());
        north.add(top, BorderLayout.CENTER);
        north.add(status, BorderLayout.SOUTH);
        add(north, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);

        session.addActionListener(e -> { if (!loading) loadRoster(); });
        enroll.addActionListener(e -> doEnroll());
        remove.addActionListener(e -> doRemove());
        refresh();
    }

    @Override
    public void refresh() {
        loading = true;
        try {
            student.removeAllItems();
            session.removeAllItems();
            sessionById.clear();
            for (Student s : new StudentDAO().findAll()) student.addItem(new ComboItem(s.getId(), s.getName()));
            for (ClassSession s : new ClassSessionDAO().findAll()) {
                sessionById.put(s.getId(), s);
                session.addItem(new ComboItem(s.getId(), s.getTitle() + " (" + s.getDay() + " " + s.getStart() + ")"));
            }
        } catch (DataException ex) {
            Dialogs.handle(this, ex);
        } finally {
            loading = false;
        }
        loadRoster();
    }

    private void loadRoster() {
        model.setRowCount(0);
        ComboItem item = (ComboItem) session.getSelectedItem();
        if (item == null) { status.setText("No classes yet - create one in the Classes tab."); return; }
        try {
            for (Student s : enrollments.studentsIn(item.getId())) {
                model.addRow(new Object[]{s.getId(), s.getName(), s.getPhone(), s.getEmail()});
            }
            status.setText("Enrolled: " + model.getRowCount() + " / " + sessionById.get(item.getId()).getMaxStudents());
        } catch (DataException ex) {
            Dialogs.handle(this, ex);
        }
    }

    private void doEnroll() {
        try {
            int studentId = Dialogs.requireItem(student, "student");
            int sessionId = Dialogs.requireItem(session, "class");
            service.enroll(studentId, sessionById.get(sessionId));
            loadRoster();
        } catch (Exception ex) {
            Dialogs.handle(this, ex);
        }
    }

    private void doRemove() {
        try {
            int row = table.getSelectedRow();
            if (row < 0) throw new ValidationException("Select a student in the roster first.");
            int studentId = (Integer) model.getValueAt(row, 0);
            enrollments.unenroll(studentId, Dialogs.requireItem(session, "class"));
            loadRoster();
        } catch (Exception ex) {
            Dialogs.handle(this, ex);
        }
    }
}
