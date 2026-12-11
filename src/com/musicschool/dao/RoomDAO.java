package com.musicschool.dao;

import com.musicschool.exception.DataException;
import com.musicschool.model.Room;
import com.musicschool.util.FileDb;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class RoomDAO implements CrudDao<Room> {
    private static final String T = "room";

    @Override
    public void add(Room r) throws DataException {
        List<String[]> rows = FileDb.read(T);
        checkDuplicate(rows, r.getName(), 0);
        rows.add(new String[]{String.valueOf(FileDb.nextId(rows)), r.getName(), String.valueOf(r.getCapacity())});
        FileDb.write(T, rows);
    }

    @Override
    public void update(Room r) throws DataException {
        List<String[]> rows = FileDb.read(T);
        checkDuplicate(rows, r.getName(), r.getId());
        for (String[] row : rows) {
            if (Integer.parseInt(row[0]) == r.getId()) { row[1] = r.getName(); row[2] = String.valueOf(r.getCapacity()); }
        }
        FileDb.write(T, rows);
    }

    @Override
    public void delete(int id) throws DataException {
        for (String[] r : FileDb.read("class_session"))
            if (Integer.parseInt(r[3]) == id) throw new DataException("This room is used by a class, so it cannot be deleted.");
        List<String[]> rows = FileDb.read(T);
        rows.removeIf(r -> Integer.parseInt(r[0]) == id);
        FileDb.write(T, rows);
    }

    @Override
    public List<Room> findAll() throws DataException {
        List<Room> list = new ArrayList<>();
        for (String[] r : FileDb.read(T)) list.add(new Room(Integer.parseInt(r[0]), r[1], Integer.parseInt(r[2])));
        list.sort(Comparator.comparing(Room::getName, String.CASE_INSENSITIVE_ORDER));
        return list;
    }

    private static void checkDuplicate(List<String[]> rows, String name, int selfId) throws DataException {
        for (String[] r : rows)
            if (r[1].equalsIgnoreCase(name) && Integer.parseInt(r[0]) != selfId)
                throw new DataException("A room named '" + name + "' already exists.");
    }
}
