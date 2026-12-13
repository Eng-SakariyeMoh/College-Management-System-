package forms;

import database.DBConnection;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class StudentsForm extends JFrame {
    private JTextField txtId, txtStudentId, txtName, txtPhone, txtEmail, txtDepartment, txtYear, txtAddress;
    private JComboBox<String> cmbGender;
    private JTable table;
    private DefaultTableModel model;

    public StudentsForm() {
        setTitle("Students Management");
        setSize(1000, 650);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        JPanel formPanel = new JPanel(new GridLayout(9, 2, 10, 8));
        formPanel.setBorder(BorderFactory.createTitledBorder("Student Information"));
        formPanel.setPreferredSize(new Dimension(1000, 300));

        formPanel.add(new JLabel("ID:"));
        txtId = new JTextField();
        txtId.setEditable(false);
        formPanel.add(txtId);

        formPanel.add(new JLabel("Student ID:"));
        txtStudentId = new JTextField();
        formPanel.add(txtStudentId);

        formPanel.add(new JLabel("Full Name:"));
        txtName = new JTextField();
        formPanel.add(txtName);

        formPanel.add(new JLabel("Gender:"));
        cmbGender = new JComboBox<>(new String[]{"Male", "Female"});
        formPanel.add(cmbGender);

        formPanel.add(new JLabel("Phone:"));
        txtPhone = new JTextField();
        formPanel.add(txtPhone);

        formPanel.add(new JLabel("Email:"));
        txtEmail = new JTextField();
        formPanel.add(txtEmail);

        formPanel.add(new JLabel("Department:"));
        txtDepartment = new JTextField();
        formPanel.add(txtDepartment);

        formPanel.add(new JLabel("Year of Study:"));
        txtYear = new JTextField();
        formPanel.add(txtYear);

        formPanel.add(new JLabel("Address:"));
        txtAddress = new JTextField();
        formPanel.add(txtAddress);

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

        model = new DefaultTableModel(new String[]{"ID", "Student ID", "Name", "Gender", "Phone", "Email", "Department", "Year", "Address"}, 0);
        table = new JTable(model);
        add(new JScrollPane(table), BorderLayout.CENTER);

        btnAdd.addActionListener(e -> addStudent());
        btnUpdate.addActionListener(e -> updateStudent());
        btnDelete.addActionListener(e -> deleteStudent());
        btnClear.addActionListener(e -> clearFields());
        btnRefresh.addActionListener(e -> loadStudents());

        table.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                int row = table.getSelectedRow();
                txtId.setText(model.getValueAt(row, 0).toString());
                txtStudentId.setText(model.getValueAt(row, 1).toString());
                txtName.setText(model.getValueAt(row, 2).toString());
                cmbGender.setSelectedItem(model.getValueAt(row, 3).toString());
                txtPhone.setText(model.getValueAt(row, 4).toString());
                txtEmail.setText(model.getValueAt(row, 5).toString());
                txtDepartment.setText(model.getValueAt(row, 6).toString());
                txtYear.setText(model.getValueAt(row, 7).toString());
                txtAddress.setText(model.getValueAt(row, 8).toString());
            }
        });

        loadStudents();
    }

    private void loadStudents() {
        model.setRowCount(0);
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM students")) {
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("id"),
                    rs.getString("student_id"),
                    rs.getString("full_name"),
                    rs.getString("gender"),
                    rs.getString("phone"),
                    rs.getString("email"),
                    rs.getString("department"),
                    rs.getInt("year_of_study"),
                    rs.getString("address")
                });
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private void addStudent() {
        try (Connection con = DBConnection.getConnection()) {
            String sql = "INSERT INTO students (student_id, full_name, gender, phone, email, department, year_of_study, address) VALUES (?,?,?,?,?,?,?,?)";
            PreparedStatement pst = con.prepareStatement(sql);
            pst.setString(1, txtStudentId.getText());
            pst.setString(2, txtName.getText());
            pst.setString(3, cmbGender.getSelectedItem().toString());
            pst.setString(4, txtPhone.getText());
            pst.setString(5, txtEmail.getText());
            pst.setString(6, txtDepartment.getText());
            pst.setInt(7, Integer.parseInt(txtYear.getText()));
            pst.setString(8, txtAddress.getText());
            pst.executeUpdate();
            JOptionPane.showMessageDialog(this, "Student Added Successfully");
            loadStudents();
            clearFields();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }

    private void updateStudent() {
        try (Connection con = DBConnection.getConnection()) {
            String sql = "UPDATE students SET student_id=?, full_name=?, gender=?, phone=?, email=?, department=?, year_of_study=?, address=? WHERE id=?";
            PreparedStatement pst = con.prepareStatement(sql);
            pst.setString(1, txtStudentId.getText());
            pst.setString(2, txtName.getText());
            pst.setString(3, cmbGender.getSelectedItem().toString());
            pst.setString(4, txtPhone.getText());
            pst.setString(5, txtEmail.getText());
            pst.setString(6, txtDepartment.getText());
            pst.setInt(7, Integer.parseInt(txtYear.getText()));
            pst.setString(8, txtAddress.getText());
            pst.setInt(9, Integer.parseInt(txtId.getText()));
            pst.executeUpdate();
            JOptionPane.showMessageDialog(this, "Student Updated");
            loadStudents();
            clearFields();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private void deleteStudent() {
        if (JOptionPane.showConfirmDialog(this, "Delete this student?") == JOptionPane.YES_OPTION) {
            try (Connection con = DBConnection.getConnection()) {
                PreparedStatement pst = con.prepareStatement("DELETE FROM students WHERE id=?");
                pst.setInt(1, Integer.parseInt(txtId.getText()));
                pst.executeUpdate();
                JOptionPane.showMessageDialog(this, "Student Deleted");
                loadStudents();
                clearFields();
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, e.getMessage());
            }
        }
    }

    private void clearFields() {
        txtId.setText("");
        txtStudentId.setText("");
        txtName.setText("");
        txtPhone.setText("");
        txtEmail.setText("");
        txtDepartment.setText("");
        txtYear.setText("");
        txtAddress.setText("");
        cmbGender.setSelectedIndex(0);
    }
}