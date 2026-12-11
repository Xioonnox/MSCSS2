package com.musicschool.dao;

import com.musicschool.exception.DataException;
import com.musicschool.model.Instrument;
import com.musicschool.util.FileDb;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class InstrumentDAO implements CrudDao<Instrument> {
    private static final String T = "instrument";

    @Override
    public void add(Instrument i) throws DataException {
        List<String[]> rows = FileDb.read(T);
        checkDuplicate(rows, i.getName(), 0);
        rows.add(new String[]{String.valueOf(FileDb.nextId(rows)), i.getName()});
        FileDb.write(T, rows);
    }

    @Override
    public void update(Instrument i) throws DataException {
        List<String[]> rows = FileDb.read(T);
        checkDuplicate(rows, i.getName(), i.getId());
        for (String[] r : rows) if (Integer.parseInt(r[0]) == i.getId()) r[1] = i.getName();
        FileDb.write(T, rows);
    }

    @Override
    public void delete(int id) throws DataException {
        for (String[] r : FileDb.read("teacher"))
            if (Integer.parseInt(r[4]) == id) throw new DataException("This instrument is used by a teacher, so it cannot be deleted.");
        for (String[] r : FileDb.read("class_session"))
            if (Integer.parseInt(r[4]) == id) throw new DataException("This instrument is used by a class, so it cannot be deleted.");
        List<String[]> rows = FileDb.read(T);
        rows.removeIf(r -> Integer.parseInt(r[0]) == id);
        FileDb.write(T, rows);
    }

    @Override
    public List<Instrument> findAll() throws DataException {
        List<Instrument> list = new ArrayList<>();
        for (String[] r : FileDb.read(T)) list.add(new Instrument(Integer.parseInt(r[0]), r[1]));
        list.sort(Comparator.comparing(Instrument::getName, String.CASE_INSENSITIVE_ORDER));
        return list;
    }

    private static void checkDuplicate(List<String[]> rows, String name, int selfId) throws DataException {
        for (String[] r : rows)
            if (r[1].equalsIgnoreCase(name) && Integer.parseInt(r[0]) != selfId)
                throw new DataException("An instrument named '" + name + "' already exists.");
    }
}
