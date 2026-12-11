package com.musicschool.ui;

import com.musicschool.dao.ClassSessionDAO;
import com.musicschool.dao.InstrumentDAO;
import com.musicschool.dao.RoomDAO;
import com.musicschool.dao.TeacherDAO;
import com.musicschool.exception.ValidationException;
import com.musicschool.model.ClassSession;
import com.musicschool.model.Instrument;
import com.musicschool.model.Room;
import com.musicschool.model.Teacher;
import com.musicschool.service.SchedulingService;
import com.musicschool.util.Validator;
import com.musicschool.exception.DataException;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;

public class SessionPanel extends EntityPanel {
    private final ClassSessionDAO dao = new ClassSessionDAO();
    private final SchedulingService service = new SchedulingService();
    private final JTextField title = new JTextField(), start = new JTextField("16:00"), end = new JTextField("17:00");
    private final JComboBox<ComboItem> teacher = new JComboBox<>(), room = new JComboBox<>(),
            instrument = new JComboBox<>();
    private final JComboBox<DayOfWeek> day = new JComboBox<>(DayOfWeek.values());
    private final JSpinner max = new JSpinner(new SpinnerNumberModel(4, 1, 50, 1));

    public SessionPanel() {
        super(new String[]{"ID", "Title", "Teacher", "Room", "Instrument", "Day", "Start", "End", "Max"});
        init();
    }

    @Override protected JPanel buildForm() {
        return formPanel(
                new String[]{"Title", "Teacher", "Room", "Instrument", "Day", "Max students",
                        "Start (HH:mm)", "End (HH:mm)"},
                new JComponent[]{title, teacher, room, instrument, day, max, start, end});
    }

    @Override protected void onRefresh() throws DataException {
        teacher.removeAllItems();
        room.removeAllItems();
        instrument.removeAllItems();
        for (Teacher t : new TeacherDAO().findAll()) teacher.addItem(new ComboItem(t.getId(), t.toString()));
        for (Room r : new RoomDAO().findAll()) room.addItem(new ComboItem(r.getId(), r.toString()));
        for (Instrument i : new InstrumentDAO().findAll()) instrument.addItem(new ComboItem(i.getId(), i.getName()));
    }

    @Override protected List<Object[]> fetch() throws DataException {
        List<Object[]> rows = new ArrayList<>();
        for (ClassSession s : dao.findAll()) {
            rows.add(new Object[]{s.getId(), s.getTitle(), s.getTeacherName(), s.getRoomName(),
                    s.getInstrumentName(), s.getDay().toString(), s.getStart().toString(),
                    s.getEnd().toString(), s.getMaxStudents()});
        }
        return rows;
    }

    @Override protected void populate(Object[] r) {
        title.setText(r[1].toString());
        selectStartingWith(teacher, r[2].toString());
        selectStartingWith(room, r[3].toString());
        Dialogs.select(instrument, r[4].toString());
        day.setSelectedItem(DayOfWeek.valueOf(r[5].toString()));
        start.setText(r[6].toString());
        end.setText(r[7].toString());
        max.setValue(r[8]);
    }

    /** Teacher/room labels carry extra text, so match on the name prefix. */
    private static void selectStartingWith(JComboBox<ComboItem> box, String prefix) {
        for (int i = 0; i < box.getItemCount(); i++) {
            if (box.getItemAt(i).getLabel().startsWith(prefix)) { box.setSelectedIndex(i); return; }
        }
    }

    @Override protected void clearForm() { title.setText(""); start.setText("16:00"); end.setText("17:00"); }

    private ClassSession read(int id) throws ValidationException {
        ClassSession s = new ClassSession();
        s.setId(id);
        s.setTitle(Validator.text(title.getText(), "Title", 60));
        s.setTeacherId(Dialogs.requireItem(teacher, "teacher"));
        s.setRoomId(Dialogs.requireItem(room, "room"));
        s.setInstrumentId(Dialogs.requireItem(instrument, "instrument"));
        LocalTime st = Validator.time(start.getText(), "Start time");
        LocalTime en = Validator.time(end.getText(), "End time");
        Validator.timeRange(st, en);
        s.setDay((DayOfWeek) day.getSelectedItem());
        s.setStart(st);
        s.setEnd(en);
        s.setMaxStudents((Integer) max.getValue());
        return s;
    }

    @Override protected void insert() throws Exception { service.saveSession(read(0)); }
    @Override protected void update(int id) throws Exception { service.saveSession(read(id)); }
    @Override protected void delete(int id) throws Exception { dao.delete(id); }
}
