package com.musicschool.dao;

import com.musicschool.exception.DataException;
import com.musicschool.model.ClassSession;
import com.musicschool.model.Instrument;
import com.musicschool.model.Room;
import com.musicschool.model.Teacher;
import com.musicschool.util.FileDb;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

/** Row layout: id, title, teacherId, roomId, instrumentId, day(1-7), start, end, maxStudents */
public class ClassSessionDAO implements CrudDao<ClassSession> {
    private static final String T = "class_session";

    @Override
    public void add(ClassSession s) throws DataException {
        List<String[]> rows = FileDb.read(T);
        s.setId(FileDb.nextId(rows));
        rows.add(toRow(s));
        FileDb.write(T, rows);
    }

    @Override
    public void update(ClassSession s) throws DataException {
        List<String[]> rows = FileDb.read(T);
        for (int i = 0; i < rows.size(); i++) {
            if (Integer.parseInt(rows.get(i)[0]) == s.getId()) rows.set(i, toRow(s));
        }
        FileDb.write(T, rows);
    }

    /** Cancelling a class also removes its enrolments. */
    @Override
    public void delete(int id) throws DataException {
        List<String[]> rows = FileDb.read(T);
        rows.removeIf(r -> Integer.parseInt(r[0]) == id);
        FileDb.write(T, rows);
        List<String[]> enr = FileDb.read("enrollment");
        enr.removeIf(r -> Integer.parseInt(r[1]) == id);
        FileDb.write("enrollment", enr);
    }

    @Override
    public List<ClassSession> findAll() throws DataException { return query(s -> true); }

    public List<ClassSession> findByTeacher(int teacherId) throws DataException {
        return query(s -> s.getTeacherId() == teacherId);
    }

    public List<ClassSession> findByRoom(int roomId) throws DataException {
        return query(s -> s.getRoomId() == roomId);
    }

    public List<ClassSession> findByStudent(int studentId) throws DataException {
        List<Integer> ids = new ArrayList<>();
        for (String[] r : FileDb.read("enrollment"))
            if (Integer.parseInt(r[0]) == studentId) ids.add(Integer.parseInt(r[1]));
        return query(s -> ids.contains(s.getId()));
    }

    private List<ClassSession> query(Predicate<ClassSession> filter) throws DataException {
        Map<Integer, String> teachers = new HashMap<>(), rooms = new HashMap<>(), instruments = new HashMap<>();
        for (Teacher t : new TeacherDAO().findAll()) teachers.put(t.getId(), t.getName());
        for (Room r : new RoomDAO().findAll()) rooms.put(r.getId(), r.getName());
        for (Instrument i : new InstrumentDAO().findAll()) instruments.put(i.getId(), i.getName());
        List<ClassSession> list = new ArrayList<>();
        for (String[] r : FileDb.read(T)) {
            ClassSession s = new ClassSession();
            s.setId(Integer.parseInt(r[0]));
            s.setTitle(r[1]);
            s.setTeacherId(Integer.parseInt(r[2]));
            s.setRoomId(Integer.parseInt(r[3]));
            s.setInstrumentId(Integer.parseInt(r[4]));
            s.setDay(DayOfWeek.of(Integer.parseInt(r[5])));
            s.setStart(LocalTime.parse(r[6]));
            s.setEnd(LocalTime.parse(r[7]));
            s.setMaxStudents(Integer.parseInt(r[8]));
            s.setTeacherName(teachers.getOrDefault(s.getTeacherId(), "?"));
            s.setRoomName(rooms.getOrDefault(s.getRoomId(), "?"));
            s.setInstrumentName(instruments.getOrDefault(s.getInstrumentId(), "?"));
            if (filter.test(s)) list.add(s);
        }
        list.sort(Comparator.comparing(ClassSession::getDay).thenComparing(ClassSession::getStart));
        return list;
    }

    private static String[] toRow(ClassSession s) {
        return new String[]{String.valueOf(s.getId()), s.getTitle(), String.valueOf(s.getTeacherId()),
                String.valueOf(s.getRoomId()), String.valueOf(s.getInstrumentId()),
                String.valueOf(s.getDay().getValue()), s.getStart().toString(), s.getEnd().toString(),
                String.valueOf(s.getMaxStudents())};
    }
}
