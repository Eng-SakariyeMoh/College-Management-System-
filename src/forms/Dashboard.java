package forms;

import javax.swing.*;
import java.awt.*;

public class Dashboard extends JFrame {

    public Dashboard(String fullname, String role) {
        setTitle("College Management System - Dashboard");
        setSize(950, 620);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Top Panel
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(new Color(20, 50, 90));
        topPanel.setPreferredSize(new Dimension(950, 70));

        JLabel lblWelcome = new JLabel("  Welcome, " + fullname + " (" + role + ")");
        lblWelcome.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblWelcome.setForeground(Color.WHITE);
        topPanel.add(lblWelcome, BorderLayout.WEST);

        JButton btnLogout = new JButton("Logout");
        btnLogout.setBackground(new Color(220, 53, 69));
        btnLogout.setForeground(Color.WHITE);
        btnLogout.setFocusPainted(false);
        btnLogout.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to logout?", "Logout", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                dispose();
                new LoginForm().setVisible(true);
            }
        });
        topPanel.add(btnLogout, BorderLayout.EAST);
        add(topPanel, BorderLayout.NORTH);

        // Center Buttons
        JPanel centerPanel = new JPanel(new GridLayout(2, 2, 30, 30));
        centerPanel.setBorder(BorderFactory.createEmptyBorder(50, 80, 50, 80));
        centerPanel.setBackground(new Color(245, 247, 250));

        JButton btnStudents = createMenuButton("STUDENTS", new Color(0, 123, 255));
        JButton btnLecturers = createMenuButton("LECTURERS", new Color(40, 167, 69));
        JButton btnCourses = createMenuButton("COURSES", new Color(255, 193, 7));
        JButton btnFees = createMenuButton("FEES / PAYMENTS", new Color(111, 66, 193));

        btnStudents.addActionListener(e -> new StudentsForm().setVisible(true));
        btnLecturers.addActionListener(e -> new LecturersForm().setVisible(true));
        btnCourses.addActionListener(e -> new CoursesForm().setVisible(true));
        btnFees.addActionListener(e -> new FeeForm().setVisible(true));

        centerPanel.add(btnStudents);
        centerPanel.add(btnLecturers);
        centerPanel.add(btnCourses);
        centerPanel.add(btnFees);

        add(centerPanel, BorderLayout.CENTER);
    }

    private JButton createMenuButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 20));
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }
}