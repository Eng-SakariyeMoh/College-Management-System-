package forms;

import database.DBConnection;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class CoursesForm extends JFrame {
    private JTextField txtId, txtCode, txtName, txtDepartment, txtCredits, txtSemester;
    private JComboBox<String> cmbLecturer;
    private JTable table;
    private DefaultTableModel model;

    public CoursesForm() {
        setTitle("Courses Management");
        setSize(1000, 620);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        JPanel formPanel = new JPanel(new GridLayout(7, 2, 10, 8));
        formPanel.setBorder(BorderFactory.createTitledBorder("Course Information"));
        formPanel.setPreferredSize(new Dimension(1000, 250));

        formPanel.add(new JLabel("ID:"));
        txtId = new JTextField();
        txtId.setEditable(false);
        formPanel.add(txtId);

        formPanel.add(new JLabel("Course Code:"));
        txtCode = new JTextField();
        formPanel.add(txtCode);

        formPanel.add(new JLabel("Course Name:"));
        txtName = new JTextField();
        formPanel.add(txtName);

        formPanel.add(new JLabel("Department:"));
        txtDepartment = new JTextField();
        formPanel.add(txtDepartment);

        formPanel.add(new JLabel("Credit Hours:"));
        txtCredits = new JTextField();
        formPanel.add(txtCredits);

        formPanel.add(new JLabel("Semester:"));
        txtSemester = new JTextField();
        formPanel.add(txtSemester);

        formPanel.add(new JLabel("Lecturer:"));
        cmbLecturer = new JComboBox<>();
        formPanel.add(cmbLecturer);

        add(formPanel, BorderLayout.NORTH);

        JPanel btnPanel = new JPanel();
        JButton btnAdd = new JButton("Add");
        JButton btnUpdate = new JButton("Update");
        JButton btnDelete = new JButton("Delete");
        JButton btnClear = new JButton("Clear");
        JButton btnRefresh = new JButton("Refresh");

        btnPanel.add(btnAdd);
        btnPanel.add(btnUpdate);
        btnPanel.add(btnDelete);
        btnPanel.add(btnClear);
        btnPanel.add(btnRefresh);
        add(btnPanel, BorderLayout.SOUTH);

        model = new DefaultTableModel(new String[]{"ID", "Code", "Name", "Department", "Credits", "Semester", "Lecturer"}, 0);
        table = new JTable(model);
        add(new JScrollPane(table), BorderLayout.CENTER);

        btnAdd.addActionListener(e -> addCourse());
        btnUpdate.addActionListener(e -> updateCourse());
        btnDelete.addActionListener(e -> deleteCourse());
        btnClear.addActionListener(e -> clearFields());
        btnRefresh.addActionListener(e -> {
            loadLecturers();
            loadCourses();
        });

        table.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                int row = table.getSelectedRow();
                txtId.setText(model.getValueAt(row, 0).toString());
                txtCode.setText(model.getValueAt(row, 1).toString());
                txtName.setText(model.getValueAt(row, 2).toString());
                txtDepartment.setText(model.getValueAt(row, 3).toString());
                txtCredits.setText(model.getValueAt(row, 4).toString());
                txtSemester.setText(model.getValueAt(row, 5).toString());
                cmbLecturer.setSelectedItem(model.getValueAt(row, 6).toString());
            }
        });

        loadLecturers();
        loadCourses();
    }

    private void loadLecturers() {
        cmbLecturer.removeAllItems();
        cmbLecturer.addItem("None");
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT id, full_name FROM lecturers")) {
            while (rs.next()) {
                cmbLecturer.addItem(rs.getInt("id") + " - " + rs.getString("full_name"));
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private void loadCourses() {
        model.setRowCount(0);
        try (Connection con = DBConnection.getConnection()) {
            String sql = "SELECT c.id, c.course_code, c.course_name, c.department, c.credit_hours, c.semester, " +
                         "CONCAT(l.id, ' - ', l.full_name) AS lecturer " +
                         "FROM courses c LEFT JOIN lecturers l ON c.lecturer_id = l.id";
            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery(sql);
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("id"),
                    rs.getString("course_code"),
                    rs.getString("course_name"),
                    rs.getString("department"),
                    rs.getInt("credit_hours"),
                    rs.getString("semester"),
                    rs.getString("lecturer") != null ? rs.getString("lecturer") : "None"
                });
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private void addCourse() {
        try (Connection con = DBConnection.getConnection()) {
            String sql = "INSERT INTO courses (course_code, course_name, department, credit_hours, semester, lecturer_id) VALUES (?,?,?,?,?,?)";
            PreparedStatement pst = con.prepareStatement(sql);
            pst.setString(1, txtCode.getText());
            pst.setString(2, txtName.getText());
            pst.setString(3, txtDepartment.getText());
            pst.setInt(4, Integer.parseInt(txtCredits.getText()));
            pst.setString(5, txtSemester.getText());

            if (cmbLecturer.getSelectedItem().toString().equals("None")) {
                pst.setNull(6, Types.INTEGER);
            } else {
                int lecturerId = Integer.parseInt(cmbLecturer.getSelectedItem().toString().split(" - ")[0]);
                pst.setInt(6, lecturerId);
            }
            pst.executeUpdate();
            JOptionPane.showMessageDialog(this, "Course Added Successfully");
            loadCourses();
            clearFields();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }

    private void updateCourse() {
        try (Connection con = DBConnection.getConnection()) {
            String sql = "UPDATE courses SET course_code=?, course_name=?, department=?, credit_hours=?, semester=?, lecturer_id=? WHERE id=?";
            PreparedStatement pst = con.prepareStatement(sql);
            pst.setString(1, txtCode.getText());
            pst.setString(2, txtName.getText());
            pst.setString(3, txtDepartment.getText());
            pst.setInt(4, Integer.parseInt(txtCredits.getText()));
            pst.setString(5, txtSemester.getText());

            if (cmbLecturer.getSelectedItem().toString().equals("None")) {
                pst.setNull(6, Types.INTEGER);
            } else {
                int lecturerId = Integer.parseInt(cmbLecturer.getSelectedItem().toString().split(" - ")[0]);
                pst.setInt(6, lecturerId);
            }
            pst.setInt(7, Integer.parseInt(txtId.getText()));
            pst.executeUpdate();
            JOptionPane.showMessageDialog(this, "Course Updated");
            loadCourses();
            clearFields();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private void deleteCourse() {
        if (JOptionPane.showConfirmDialog(this, "Delete this course?") == JOptionPane.YES_OPTION) {
            try (Connection con = DBConnection.getConnection()) {
                PreparedStatement pst = con.prepareStatement("DELETE FROM courses WHERE id=?");
                pst.setInt(1, Integer.parseInt(txtId.getText()));
                pst.executeUpdate();
                JOptionPane.showMessageDialog(this, "Course Deleted");
                loadCourses();
                clearFields();
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, e.getMessage());
            }
        }
    }

    private void clearFields() {
        txtId.setText("");
        txtCode.setText("");
        txtName.setText("");
        txtDepartment.setText("");
        txtCredits.setText("");
        txtSemester.setText("");
        cmbLecturer.setSelectedIndex(0);
    }
}