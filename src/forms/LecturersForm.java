package forms;

import database.DBConnection;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class LecturersForm extends JFrame {
    private JTextField txtId, txtLecturerId, txtName, txtPhone, txtEmail, txtDepartment, txtSpecialization;
    private JComboBox<String> cmbGender;
    private JTable table;
    private DefaultTableModel model;

    public LecturersForm() {
        setTitle("Lecturers Management");
        setSize(1000, 620);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        JPanel formPanel = new JPanel(new GridLayout(8, 2, 10, 8));
        formPanel.setBorder(BorderFactory.createTitledBorder("Lecturer Information"));
        formPanel.setPreferredSize(new Dimension(1000, 270));

        formPanel.add(new JLabel("ID:"));
        txtId = new JTextField();
        txtId.setEditable(false);
        formPanel.add(txtId);

        formPanel.add(new JLabel("Lecturer ID:"));
        txtLecturerId = new JTextField();
        formPanel.add(txtLecturerId);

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

        formPanel.add(new JLabel("Specialization:"));
        txtSpecialization = new JTextField();
        formPanel.add(txtSpecialization);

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

        model = new DefaultTableModel(new String[]{"ID", "Lecturer ID", "Name", "Gender", "Phone", "Email", "Department", "Specialization"}, 0);
        table = new JTable(model);
        add(new JScrollPane(table), BorderLayout.CENTER);

        btnAdd.addActionListener(e -> addLecturer());
        btnUpdate.addActionListener(e -> updateLecturer());
        btnDelete.addActionListener(e -> deleteLecturer());
        btnClear.addActionListener(e -> clearFields());
        btnRefresh.addActionListener(e -> loadLecturers());

        table.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                int row = table.getSelectedRow();
                txtId.setText(model.getValueAt(row, 0).toString());
                txtLecturerId.setText(model.getValueAt(row, 1).toString());
                txtName.setText(model.getValueAt(row, 2).toString());
                cmbGender.setSelectedItem(model.getValueAt(row, 3).toString());
                txtPhone.setText(model.getValueAt(row, 4).toString());
                txtEmail.setText(model.getValueAt(row, 5).toString());
                txtDepartment.setText(model.getValueAt(row, 6).toString());
                txtSpecialization.setText(model.getValueAt(row, 7).toString());
            }
        });

        loadLecturers();
    }

    private void loadLecturers() {
        model.setRowCount(0);
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM lecturers")) {
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("id"),
                    rs.getString("lecturer_id"),
                    rs.getString("full_name"),
                    rs.getString("gender"),
                    rs.getString("phone"),
                    rs.getString("email"),
                    rs.getString("department"),
                    rs.getString("specialization")
                });
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private void addLecturer() {
        try (Connection con = DBConnection.getConnection()) {
            String sql = "INSERT INTO lecturers (lecturer_id, full_name, gender, phone, email, department, specialization) VALUES (?,?,?,?,?,?,?)";
            PreparedStatement pst = con.prepareStatement(sql);
            pst.setString(1, txtLecturerId.getText());
            pst.setString(2, txtName.getText());
            pst.setString(3, cmbGender.getSelectedItem().toString());
            pst.setString(4, txtPhone.getText());
            pst.setString(5, txtEmail.getText());
            pst.setString(6, txtDepartment.getText());
            pst.setString(7, txtSpecialization.getText());
            pst.executeUpdate();
            JOptionPane.showMessageDialog(this, "Lecturer Added Successfully");
            loadLecturers();
            clearFields();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }

    private void updateLecturer() {
        try (Connection con = DBConnection.getConnection()) {
            String sql = "UPDATE lecturers SET lecturer_id=?, full_name=?, gender=?, phone=?, email=?, department=?, specialization=? WHERE id=?";
            PreparedStatement pst = con.prepareStatement(sql);
            pst.setString(1, txtLecturerId.getText());
            pst.setString(2, txtName.getText());
            pst.setString(3, cmbGender.getSelectedItem().toString());
            pst.setString(4, txtPhone.getText());
            pst.setString(5, txtEmail.getText());
            pst.setString(6, txtDepartment.getText());
            pst.setString(7, txtSpecialization.getText());
            pst.setInt(8, Integer.parseInt(txtId.getText()));
            pst.executeUpdate();
            JOptionPane.showMessageDialog(this, "Lecturer Updated");
            loadLecturers();
            clearFields();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private void deleteLecturer() {
        if (JOptionPane.showConfirmDialog(this, "Delete this lecturer?") == JOptionPane.YES_OPTION) {
            try (Connection con = DBConnection.getConnection()) {
                PreparedStatement pst = con.prepareStatement("DELETE FROM lecturers WHERE id=?");
                pst.setInt(1, Integer.parseInt(txtId.getText()));
                pst.executeUpdate();
                JOptionPane.showMessageDialog(this, "Lecturer Deleted");
                loadLecturers();
                clearFields();
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, e.getMessage());
            }
        }
    }

    private void clearFields() {
        txtId.setText("");
        txtLecturerId.setText("");
        txtName.setText("");
        txtPhone.setText("");
        txtEmail.setText("");
        txtDepartment.setText("");
        txtSpecialization.setText("");
        cmbGender.setSelectedIndex(0);
    }
}