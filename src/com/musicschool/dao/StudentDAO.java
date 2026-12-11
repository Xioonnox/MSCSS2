package com.musicschool.dao;

import com.musicschool.exception.DataException;
import com.musicschool.model.Student;
import com.musicschool.util.FileDb;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class StudentDAO implements CrudDao<Student> {
    private static final String T = "student";

    @Override
    public void add(Student s) throws DataException {
        List<String[]> rows = FileDb.read(T);
        checkEmail(rows, s.getEmail(), 0);
        rows.add(new String[]{String.valueOf(FileDb.nextId(rows)), s.getName(), s.getPhone(), s.getEmail()});
        FileDb.write(T, rows);
    }

    @Override
    public void update(Student s) throws DataException {
        List<String[]> rows = FileDb.read(T);
        checkEmail(rows, s.getEmail(), s.getId());
        for (String[] r : rows) {
            if (Integer.parseInt(r[0]) == s.getId()) { r[1] = s.getName(); r[2] = s.getPhone(); r[3] = s.getEmail(); }
        }
        FileDb.write(T, rows);
    }

    /** Deleting a student also removes that student's enrolments. */
    @Override
    public void delete(int id) throws DataException {
        List<String[]> rows = FileDb.read(T);
        rows.removeIf(r -> Integer.parseInt(r[0]) == id);
        FileDb.write(T, rows);
        List<String[]> enr = FileDb.read("enrollment");
        enr.removeIf(r -> Integer.parseInt(r[0]) == id);
        FileDb.write("enrollment", enr);
    }

    @Override
    public List<Student> findAll() throws DataException {
        List<Student> list = new ArrayList<>();
        for (String[] r : FileDb.read(T)) list.add(map(r));
        list.sort(Comparator.comparing(Student::getName, String.CASE_INSENSITIVE_ORDER));
        return list;
    }

    static Student map(String[] r) {
        return new Student(Integer.parseInt(r[0]), r[1], r[2], r[3]);
    }

    private static void checkEmail(List<String[]> rows, String email, int selfId) throws DataException {
        for (String[] r : rows)
            if (r[3].equalsIgnoreCase(email) && Integer.parseInt(r[0]) != selfId)
                throw new DataException("A student with this email already exists.");
    }
}
