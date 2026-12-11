package com.musicschool.ui;

import com.musicschool.dao.InstrumentDAO;
import com.musicschool.exception.ValidationException;
import com.musicschool.model.Instrument;
import com.musicschool.util.Validator;
import com.musicschool.exception.DataException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;

public class InstrumentPanel extends EntityPanel {
    private final InstrumentDAO dao = new InstrumentDAO();
    private final JTextField name = new JTextField();

    public InstrumentPanel() { super(new String[]{"ID", "Instrument"}); init(); }

    @Override protected JPanel buildForm() { return formPanel(new String[]{"Instrument name"}, new JComponent[]{name}); }

    @Override protected List<Object[]> fetch() throws DataException {
        List<Object[]> rows = new ArrayList<>();
        for (Instrument i : dao.findAll()) rows.add(new Object[]{i.getId(), i.getName()});
        return rows;
    }

    @Override protected void populate(Object[] r) { name.setText(r[1].toString()); }
    @Override protected void clearForm() { name.setText(""); }

    private Instrument read(int id) throws ValidationException {
        return new Instrument(id, Validator.text(name.getText(), "Instrument name", 50));
    }

    @Override protected void insert() throws Exception { dao.add(read(0)); }
    @Override protected void update(int id) throws Exception { dao.update(read(id)); }
    @Override protected void delete(int id) throws Exception { dao.delete(id); }
}
