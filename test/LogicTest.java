import com.musicschool.dao.*;
import com.musicschool.exception.*;
import com.musicschool.model.*;
import com.musicschool.service.SchedulingService;
import com.musicschool.util.FileDb;
import com.musicschool.util.Validator;
import java.time.DayOfWeek;
import java.time.LocalTime;

public class LogicTest {
    static int pass = 0, fail = 0;
    static void check(String name, boolean ok) { System.out.println((ok ? "PASS  " : "FAIL  ") + name); if (ok) pass++; else fail++; }
    interface Act { void run() throws Exception; }
    static boolean throwsType(Class<? extends Exception> c, Act a) {
        try { a.run(); return false; } catch (Exception e) { return c.isInstance(e); }
    }
    static ClassSession cs(String title, int t, int r, int ins, DayOfWeek d, String s, String e, int max) {
        ClassSession x = new ClassSession(); x.setTitle(title); x.setTeacherId(t); x.setRoomId(r); x.setInstrumentId(ins);
        x.setDay(d); x.setStart(LocalTime.parse(s)); x.setEnd(LocalTime.parse(e)); x.setMaxStudents(max); return x;
    }

    public static void main(String[] a) throws Exception {
        FileDb.seedIfNew();
        InstrumentDAO insDao = new InstrumentDAO(); RoomDAO roomDao = new RoomDAO(); StudentDAO stuDao = new StudentDAO();
        TeacherDAO teaDao = new TeacherDAO(); ClassSessionDAO sesDao = new ClassSessionDAO(); EnrollmentDAO enrDao = new EnrollmentDAO();
        SchedulingService svc = new SchedulingService();

        check("seed data: 5 instruments, 3 rooms", insDao.findAll().size() == 5 && roomDao.findAll().size() == 3);
        teaDao.add(new Teacher("Anil Das", "9876543210", "anil@mail.com", 1));
        teaDao.add(new Teacher("Mita Roy", "9876543211", "mita@mail.com", 2));
        check("teachers saved with instrument name joined", teaDao.findAll().size() == 2 && teaDao.findAll().get(0).getInstrumentName() != null);
        check("duplicate teacher email rejected", throwsType(DataException.class, () -> teaDao.add(new Teacher("X", "9876543212", "ANIL@mail.com", 1))));
        stuDao.add(new Student("Riya Sen", "9000000001", "riya@mail.com"));
        stuDao.add(new Student("Tom Das", "9000000002", "tom@mail.com"));
        int t1 = teaDao.findAll().get(0).getId(), t2 = teaDao.findAll().get(1).getId();
        int roomA = roomDao.findAll().stream().filter(r -> r.getName().equals("Room A")).findFirst().get().getId();
        int roomB = roomDao.findAll().stream().filter(r -> r.getName().equals("Room B")).findFirst().get().getId();
        int riya = stuDao.findAll().stream().filter(s -> s.getName().equals("Riya Sen")).findFirst().get().getId();
        int tom = stuDao.findAll().stream().filter(s -> s.getName().equals("Tom Das")).findFirst().get().getId();

        svc.saveSession(cs("Piano Basics", t1, roomA, 1, DayOfWeek.MONDAY, "16:00", "17:00", 2));
        check("valid class saved", sesDao.findAll().size() == 1);
        check("teacher clash blocked", throwsType(ScheduleConflictException.class, () -> svc.saveSession(cs("X", t1, roomB, 1, DayOfWeek.MONDAY, "16:30", "17:30", 2))));
        check("room clash blocked", throwsType(ScheduleConflictException.class, () -> svc.saveSession(cs("Y", t2, roomA, 2, DayOfWeek.MONDAY, "16:30", "17:30", 2))));
        check("capacity above room blocked (Room A = 4)", throwsType(ScheduleConflictException.class, () -> svc.saveSession(cs("Z", t2, roomA, 2, DayOfWeek.TUESDAY, "10:00", "11:00", 10))));
        svc.saveSession(cs("Back-to-back ok", t1, roomA, 1, DayOfWeek.MONDAY, "17:00", "18:00", 2));
        check("back-to-back classes allowed", sesDao.findAll().size() == 2);
        svc.saveSession(cs("Guitar", t2, roomB, 2, DayOfWeek.MONDAY, "16:30", "17:30", 2));
        check("different teacher+room same time allowed", sesDao.findAll().size() == 3);
        ClassSession piano = sesDao.findAll().stream().filter(s -> s.getTitle().equals("Piano Basics")).findFirst().get();
        ClassSession guitar = sesDao.findAll().stream().filter(s -> s.getTitle().equals("Guitar")).findFirst().get();
        ClassSession later = sesDao.findAll().stream().filter(s -> s.getTitle().equals("Back-to-back ok")).findFirst().get();
        piano.setTitle("Piano Basics 2"); svc.saveSession(piano);
        check("editing a class does not clash with itself", sesDao.findAll().stream().anyMatch(s -> s.getTitle().equals("Piano Basics 2")));

        svc.enroll(riya, piano);
        check("enrol student", enrDao.isEnrolled(riya, piano.getId()) && enrDao.count(piano.getId()) == 1);
        check("duplicate enrolment blocked", throwsType(ScheduleConflictException.class, () -> svc.enroll(riya, piano)));
        check("overlapping class for same student blocked", throwsType(ScheduleConflictException.class, () -> svc.enroll(riya, guitar)));
        svc.enroll(riya, later);
        check("back-to-back enrolment allowed", sesDao.findByStudent(riya).size() == 2);
        svc.enroll(tom, piano); svc.enroll(stuDao.findAll().size() > 0 ? tom : tom, later);
        check("timetable filter by student", sesDao.findByStudent(tom).size() == 2);
        check("timetable filter by teacher/room", sesDao.findByTeacher(t1).size() == 2 && sesDao.findByRoom(roomA).size() == 2);
        // full class: max 2 -> add third student
        stuDao.add(new Student("Zed Roy", "9000000003", "zed@mail.com"));
        int zed = stuDao.findAll().stream().filter(s -> s.getName().equals("Zed Roy")).findFirst().get().getId();
        check("full class blocked", throwsType(ScheduleConflictException.class, () -> svc.enroll(zed, piano)));
        enrDao.unenroll(tom, piano.getId());
        check("unenrol frees a seat", enrDao.count(piano.getId()) == 1);

        check("delete teacher with classes blocked", throwsType(DataException.class, () -> teaDao.delete(t1)));
        check("delete room in use blocked", throwsType(DataException.class, () -> roomDao.delete(roomA)));
        sesDao.delete(later.getId());
        check("cancelling class removes its enrolments", enrDao.count(later.getId()) == 0 && sesDao.findByStudent(riya).size() == 1);
        stuDao.delete(riya);
        check("deleting student removes enrolments", enrDao.count(piano.getId()) == 0);

        check("validator: bad email", throwsType(ValidationException.class, () -> Validator.email("riya.mail")));
        check("validator: 9-digit phone", throwsType(ValidationException.class, () -> Validator.phone("987654321")));
        check("validator: bad time format", throwsType(ValidationException.class, () -> Validator.time("4pm", "Start")));
        check("validator: end before start", throwsType(ValidationException.class, () -> Validator.timeRange(LocalTime.of(17, 0), LocalTime.of(16, 0))));
        check("validator: non-numeric capacity", throwsType(ValidationException.class, () -> Validator.positiveInt("abc", "Capacity")));
        check("validator: empty name", throwsType(ValidationException.class, () -> Validator.text("  ", "Name")));
        System.out.println("\n" + pass + " passed, " + fail + " failed");
        System.exit(fail == 0 ? 0 : 1);
    }
}
