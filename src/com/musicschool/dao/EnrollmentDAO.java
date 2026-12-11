package com.musicschool.dao;

import com.musicschool.exception.DataException;
import com.musicschool.model.Student;
import com.musicschool.util.FileDb;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Row layout: studentId, sessionId */
public class EnrollmentDAO {
    private static final String T = "enrollment";

    public void enroll(int studentId, int sessionId) throws DataException {
        List<String[]> rows = FileDb.read(T);
        rows.add(new String[]{String.valueOf(studentId), String.valueOf(sessionId)});
        FileDb.write(T, rows);
    }

    public void unenroll(int studentId, int sessionId) throws DataException {
        List<String[]> rows = FileDb.read(T);
        rows.removeIf(r -> Integer.parseInt(r[0]) == studentId && Integer.parseInt(r[1]) == sessionId);
        FileDb.write(T, rows);
    }

    public boolean isEnrolled(int studentId, int sessionId) throws DataException {
        for (String[] r : FileDb.read(T))
            if (Integer.parseInt(r[0]) == studentId && Integer.parseInt(r[1]) == sessionId) return true;
        return false;
    }

    public int count(int sessionId) throws DataException {
        int n = 0;
        for (String[] r : FileDb.read(T)) if (Integer.parseInt(r[1]) == sessionId) n++;
        return n;
    }

    public List<Student> studentsIn(int sessionId) throws DataException {
        List<Integer> ids = new ArrayList<>();
        for (String[] r : FileDb.read(T)) if (Integer.parseInt(r[1]) == sessionId) ids.add(Integer.parseInt(r[0]));
        List<Student> list = new ArrayList<>();
        for (Student s : new StudentDAO().findAll()) if (ids.contains(s.getId())) list.add(s);
        list.sort(Comparator.comparing(Student::getName, String.CASE_INSENSITIVE_ORDER));
        return list;
    }
}
