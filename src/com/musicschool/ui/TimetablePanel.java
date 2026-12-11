package com.musicschool.ui;

import com.musicschool.dao.ClassSessionDAO;
import com.musicschool.dao.RoomDAO;
import com.musicschool.dao.StudentDAO;
import com.musicschool.dao.TeacherDAO;
import com.musicschool.model.ClassSession;
import com.musicschool.model.Room;
import com.musicschool.model.Student;
import com.musicschool.model.Teacher;
import java.awt.*;
import com.musicschool.exception.DataException;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

/** Read-only weekly timetable, filterable by teacher, room or student. */
public class TimetablePanel extends JPanel implements Refreshable {
    private static final String ALL = "All classes", TEACHER = "Teacher", ROOM = "Room", STUDENT = "Student";
    private final ClassSessionDAO dao = new ClassSessionDAO();
    private final JComboBox<String> viewBy = new JComboBox<>(new String[]{ALL, TEACHER, ROOM, STUDENT});
    private final JComboBox<ComboItem> target = new JComboBox<>();
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"Day", "Time", "Class", "Teacher", "Room", "Instrument"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private boolean loading;

    public TimetablePanel() {
        super(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JTable table = new JTable(model);
        table.setRowHeight(24);

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        top.add(new JLabel("View by:"));
        top.add(viewBy);
        top.add(target);
        JButton show = new JButton("Show");
        top.add(show);
        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        viewBy.addActionListener(e -> { if (!loading) { loadTargets(); load(); } });
        target.addActionListener(e -> { if (!loading) load(); });
        show.addActionListener(e -> load());
        refresh();
    }

    @Override
    public void refresh() {
        loadTargets();
        load();
    }

    private void loadTargets() {
        loading = true;
        try {
            target.removeAllItems();
            String mode = (String) viewBy.getSelectedItem();
            if (TEACHER.equals(mode)) {
                for (Teacher t : new TeacherDAO().findAll()) target.addItem(new ComboItem(t.getId(), t.toString()));
            } else if (ROOM.equals(mode)) {
                for (Room r : new RoomDAO().findAll()) target.addItem(new ComboItem(r.getId(), r.toString()));
            } else if (STUDENT.equals(mode)) {
                for (Student s : new StudentDAO().findAll()) target.addItem(new ComboItem(s.getId(), s.getName()));
            }
            target.setEnabled(!ALL.equals(mode));
        } catch (DataException ex) {
            Dialogs.handle(this, ex);
        } finally {
            loading = false;
        }
    }

    private void load() {
        model.setRowCount(0);
        try {
            String mode = (String) viewBy.getSelectedItem();
            ComboItem item = (ComboItem) target.getSelectedItem();
            List<ClassSession> list;
            if (ALL.equals(mode)) list = dao.findAll();
            else if (item == null) return;
            else if (TEACHER.equals(mode)) list = dao.findByTeacher(item.getId());
            else if (ROOM.equals(mode)) list = dao.findByRoom(item.getId());
            else list = dao.findByStudent(item.getId());
            for (ClassSession s : list) {
                model.addRow(new Object[]{s.getDay(), s.getStart() + " - " + s.getEnd(), s.getTitle(),
                        s.getTeacherName(), s.getRoomName(), s.getInstrumentName()});
            }
        } catch (DataException ex) {
            Dialogs.handle(this, ex);
        }
    }
}
