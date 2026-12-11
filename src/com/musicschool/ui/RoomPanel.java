package com.musicschool.ui;

import com.musicschool.dao.RoomDAO;
import com.musicschool.exception.ValidationException;
import com.musicschool.model.Room;
import com.musicschool.util.Validator;
import com.musicschool.exception.DataException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;

public class RoomPanel extends EntityPanel {
    private final RoomDAO dao = new RoomDAO();
    private final JTextField name = new JTextField(), capacity = new JTextField();

    public RoomPanel() { super(new String[]{"ID", "Room", "Capacity"}); init(); }

    @Override protected JPanel buildForm() {
        return formPanel(new String[]{"Room name", "Capacity"}, new JComponent[]{name, capacity});
    }

    @Override protected List<Object[]> fetch() throws DataException {
        List<Object[]> rows = new ArrayList<>();
        for (Room r : dao.findAll()) rows.add(new Object[]{r.getId(), r.getName(), r.getCapacity()});
        return rows;
    }

    @Override protected void populate(Object[] r) {
        name.setText(r[1].toString());
        capacity.setText(r[2].toString());
    }

    @Override protected void clearForm() { name.setText(""); capacity.setText(""); }

    private Room read(int id) throws ValidationException {
        return new Room(id, Validator.text(name.getText(), "Room name", 50),
                Validator.positiveInt(capacity.getText(), "Capacity"));
    }

    @Override protected void insert() throws Exception { dao.add(read(0)); }
    @Override protected void update(int id) throws Exception { dao.update(read(id)); }
    @Override protected void delete(int id) throws Exception { dao.delete(id); }
}
