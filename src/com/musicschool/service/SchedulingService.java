package com.musicschool.service;

import com.musicschool.dao.ClassSessionDAO;
import com.musicschool.dao.EnrollmentDAO;
import com.musicschool.dao.RoomDAO;
import com.musicschool.exception.ScheduleConflictException;
import com.musicschool.model.ClassSession;
import com.musicschool.model.Room;
import com.musicschool.exception.DataException;
import java.util.List;

/** Business rules: clash detection, room capacity and enrolment limits. */
public class SchedulingService {
    private final ClassSessionDAO sessions = new ClassSessionDAO();
    private final EnrollmentDAO enrollments = new EnrollmentDAO();
    private final RoomDAO rooms = new RoomDAO();

    public void saveSession(ClassSession s) throws DataException, ScheduleConflictException {
        for (Room r : rooms.findAll()) {
            if (r.getId() == s.getRoomId() && s.getMaxStudents() > r.getCapacity()) {
                throw new ScheduleConflictException(
                        "Max students (" + s.getMaxStudents() + ") exceeds capacity of " + r.getName()
                        + " (" + r.getCapacity() + ").");
            }
        }
        List<ClassSession> all = sessions.findAll();
        for (ClassSession other : all) {
            if (other.getId() == s.getId() || !s.overlaps(other)) continue;
            if (other.getTeacherId() == s.getTeacherId()) {
                throw new ScheduleConflictException("Teacher is already teaching '" + other.getTitle()
                        + "' (" + other.getStart() + "-" + other.getEnd() + ") at that time.");
            }
            if (other.getRoomId() == s.getRoomId()) {
                throw new ScheduleConflictException("Room is already booked for '" + other.getTitle()
                        + "' (" + other.getStart() + "-" + other.getEnd() + ").");
            }
        }
        if (s.getId() == 0) sessions.add(s); else sessions.update(s);
    }

    public void enroll(int studentId, ClassSession s) throws DataException, ScheduleConflictException {
        if (enrollments.isEnrolled(studentId, s.getId())) {
            throw new ScheduleConflictException("Student is already enrolled in this class.");
        }
        if (enrollments.count(s.getId()) >= s.getMaxStudents()) {
            throw new ScheduleConflictException("This class is full (" + s.getMaxStudents() + " students).");
        }
        for (ClassSession other : sessions.findByStudent(studentId)) {
            if (s.overlaps(other)) {
                throw new ScheduleConflictException("Student already attends '" + other.getTitle()
                        + "' at an overlapping time.");
            }
        }
        enrollments.enroll(studentId, s.getId());
    }
}
