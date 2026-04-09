package org.example.gui.ui;

import javax.swing.*;
import java.awt.*;

public class AppFrame extends JFrame {
    public AppFrame() {
        super("智慧校园（GUI）");
        setSize(1100, 700);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("学生", new StudentPanel());
        tabs.addTab("班级", new ClassPanel());
        tabs.addTab("教师", new TeacherPanel());
        tabs.addTab("成绩", new ScorePanel());

        setLayout(new BorderLayout());
        add(tabs, BorderLayout.CENTER);
    }
}

