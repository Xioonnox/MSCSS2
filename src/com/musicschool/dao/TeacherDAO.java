package com.musicschool.dao;

import com.musicschool.exception.DataException;
import com.musicschool.model.Instrument;
import com.musicschool.model.Teacher;
import com.musicschool.util.FileDb;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TeacherDAO implements CrudDao<Teacher> {
    private static final String T = "teacher";

    @Override
    public void add(Teacher t) throws DataException {
        List<String[]> rows = FileDb.read(T);
        checkEmail(rows, t.getEmail(), 0);
        rows.add(new String[]{String.valueOf(FileDb.nextId(rows)), t.getName(), t.getPhone(), t.getEmail(),
                String.valueOf(t.getInstrumentId())});
        FileDb.write(T, rows);
    }

    @Override
    public void update(Teacher t) throws DataException {
        List<String[]> rows = FileDb.read(T);
        checkEmail(rows, t.getEmail(), t.getId());
        for (String[] r : rows) {
            if (Integer.parseInt(r[0]) == t.getId()) {
                r[1] = t.getName(); r[2] = t.getPhone(); r[3] = t.getEmail(); r[4] = String.valueOf(t.getInstrumentId());
            }
        }
        FileDb.write(T, rows);
    }

    @Override
    public void delete(int id) throws DataException {
        for (String[] r : FileDb.read("class_session"))
            if (Integer.parseInt(r[2]) == id) throw new DataException("This teacher has classes, so cannot be deleted. Cancel those classes first.");
        List<String[]> rows = FileDb.read(T);
        rows.removeIf(r -> Integer.parseInt(r[0]) == id);
        FileDb.write(T, rows);
    }

    @Override
    public List<Teacher> findAll() throws DataException {
        Map<Integer, String> instruments = new HashMap<>();
        for (Instrument i : new InstrumentDAO().findAll()) instruments.put(i.getId(), i.getName());
        List<Teacher> list = new ArrayList<>();
        for (String[] r : FileDb.read(T)) {
            int insId = Integer.parseInt(r[4]);
            list.add(new Teacher(Integer.parseInt(r[0]), r[1], r[2], r[3], insId, instruments.getOrDefault(insId, "?")));
        }
        list.sort(Comparator.comparing(Teacher::getName, String.CASE_INSENSITIVE_ORDER));
        return list;
    }

    private static void checkEmail(List<String[]> rows, String email, int selfId) throws DataException {
        for (String[] r : rows)
            if (r[3].equalsIgnoreCase(email) && Integer.parseInt(r[0]) != selfId)
                throw new DataException("A teacher with this email already exists.");
    }
}
