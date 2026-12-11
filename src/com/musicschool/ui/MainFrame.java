package com.musicschool.ui;

import javax.swing.*;

/** Main application window with one tab per module. */
public class MainFrame extends JFrame {
    public MainFrame() {
        super("Music School Class Scheduling System");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(980, 620);
        setLocationRelativeTo(null);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Timetable", new TimetablePanel());
        tabs.addTab("Classes", new SessionPanel());
        tabs.addTab("Enrollment", new EnrollmentPanel());
        tabs.addTab("Students", new StudentPanel());
        tabs.addTab("Teachers", new TeacherPanel());
        tabs.addTab("Rooms", new RoomPanel());
        tabs.addTab("Instruments", new InstrumentPanel());
        tabs.addChangeListener(e -> {
            java.awt.Component c = tabs.getSelectedComponent();
            if (c instanceof Refreshable) ((Refreshable) c).refresh();
        });
        add(tabs);
    }
}
