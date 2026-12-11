package com.musicschool.ui;

import com.musicschool.dao.StudentDAO;
import com.musicschool.exception.ValidationException;
import com.musicschool.model.Student;
import com.musicschool.util.Validator;
import com.musicschool.exception.DataException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;

public class StudentPanel extends EntityPanel {
    private final StudentDAO dao = new StudentDAO();
    private final JTextField name = new JTextField(), phone = new JTextField(), email = new JTextField();

    public StudentPanel() { super(new String[]{"ID", "Name", "Phone", "Email"}); init(); }

    @Override protected JPanel buildForm() {
        return formPanel(new String[]{"Name", "Phone (10 digits)", "Email"}, new JComponent[]{name, phone, email});
    }

    @Override protected List<Object[]> fetch() throws DataException {
        List<Object[]> rows = new ArrayList<>();
        for (Student s : dao.findAll()) rows.add(new Object[]{s.getId(), s.getName(), s.getPhone(), s.getEmail()});
        return rows;
    }

    @Override protected void populate(Object[] r) {
        name.setText(r[1].toString());
        phone.setText(r[2].toString());
        email.setText(r[3].toString());
    }

    @Override protected void clearForm() { name.setText(""); phone.setText(""); email.setText(""); }

    private Student read(int id) throws ValidationException {
        return new Student(id, Validator.text(name.getText(), "Name", 80),
                Validator.phone(phone.getText()), Validator.email(email.getText()));
    }

    @Override protected void insert() throws Exception { dao.add(read(0)); }
    @Override protected void update(int id) throws Exception { dao.update(read(id)); }
    @Override protected void delete(int id) throws Exception { dao.delete(id); }
}
