package com.musicschool.ui;

import com.musicschool.dao.InstrumentDAO;
import com.musicschool.dao.TeacherDAO;
import com.musicschool.exception.ValidationException;
import com.musicschool.model.Instrument;
import com.musicschool.model.Teacher;
import com.musicschool.util.Validator;
import com.musicschool.exception.DataException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;

public class TeacherPanel extends EntityPanel {
    private final TeacherDAO dao = new TeacherDAO();
    private final InstrumentDAO instruments = new InstrumentDAO();
    private final JTextField name = new JTextField(), phone = new JTextField(), email = new JTextField();
    private final JComboBox<ComboItem> instrument = new JComboBox<>();

    public TeacherPanel() { super(new String[]{"ID", "Name", "Phone", "Email", "Instrument"}); init(); }

    @Override protected JPanel buildForm() {
        return formPanel(new String[]{"Name", "Phone (10 digits)", "Email", "Instrument"},
                new JComponent[]{name, phone, email, instrument});
    }

    @Override protected void onRefresh() throws DataException {
        instrument.removeAllItems();
        for (Instrument i : instruments.findAll()) instrument.addItem(new ComboItem(i.getId(), i.getName()));
    }

    @Override protected List<Object[]> fetch() throws DataException {
        List<Object[]> rows = new ArrayList<>();
        for (Teacher t : dao.findAll()) {
            rows.add(new Object[]{t.getId(), t.getName(), t.getPhone(), t.getEmail(), t.getInstrumentName()});
        }
        return rows;
    }

    @Override protected void populate(Object[] r) {
        name.setText(r[1].toString());
        phone.setText(r[2].toString());
        email.setText(r[3].toString());
        Dialogs.select(instrument, r[4].toString());
    }

    @Override protected void clearForm() { name.setText(""); phone.setText(""); email.setText(""); }

    private Teacher read(int id) throws ValidationException {
        Teacher t = new Teacher(Validator.text(name.getText(), "Name", 80), Validator.phone(phone.getText()),
                Validator.email(email.getText()), Dialogs.requireItem(instrument, "instrument"));
        t.setId(id);
        return t;
    }

    @Override protected void insert() throws Exception { dao.add(read(0)); }
    @Override protected void update(int id) throws Exception { dao.update(read(id)); }
    @Override protected void delete(int id) throws Exception { dao.delete(id); }
}
