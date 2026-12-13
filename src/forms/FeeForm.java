package forms;

import database.DBConnection;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class FeeForm extends JFrame {
    private JTextField txtId, txtAmount, txtAcademicYear, txtSemester;
    private JComboBox<String> cmbStudent, cmbMethod, cmbStatus;
    private JTable table;
    private DefaultTableModel model;

    public FeeForm() {
        setTitle("Fees / Payments Management");
        setSize(1050, 620);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        JPanel formPanel = new JPanel(new GridLayout(7, 2, 10, 8));
        formPanel.setBorder(BorderFactory.createTitledBorder("Fee Payment Details"));
        formPanel.setPreferredSize(new Dimension(1050, 250));

        formPanel.add(new JLabel("ID:"));
        txtId = new JTextField();
        txtId.setEditable(false);
        formPanel.add(txtId);

        formPanel.add(new JLabel("Student:"));
        cmbStudent = new JComboBox<>();
        formPanel.add(cmbStudent);

        formPanel.add(new JLabel("Amount:"));
        txtAmount = new JTextField();
        formPanel.add(txtAmount);

        formPanel.add(new JLabel("Payment Method:"));
        cmbMethod = new JComboBox<>(new String[]{"Cash", "Card", "Mobile Money", "Bank Transfer"});
        formPanel.add(cmbMethod);

        formPanel.add(new JLabel("Academic Year:"));
        txtAcademicYear = new JTextField();
        formPanel.add(txtAcademicYear);

        formPanel.add(new JLabel("Semester:"));
        txtSemester = new JTextField();
        formPanel.add(txtSemester);

        formPanel.add(new JLabel("Status:"));
        cmbStatus = new JComboBox<>(new String[]{"Paid", "Partial", "Unpaid"});
        formPanel.add(cmbStatus);

        add(formPanel, BorderLayout.NORTH);

        JPanel btnPanel = new JPanel();
        JButton btnAdd = new JButton("Add Payment");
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

        model = new DefaultTableModel(new String[]{"ID", "Student", "Amount", "Method", "Academic Year", "Semester", "Status", "Payment Date"}, 0);
        table = new JTable(model);
        add(new JScrollPane(table), BorderLayout.CENTER);

        btnAdd.addActionListener(e -> addFee());
        btnUpdate.addActionListener(e -> updateFee());
        btnDelete.addActionListener(e -> deleteFee());
        btnClear.addActionListener(e -> clearFields());
        btnRefresh.addActionListener(e -> {
            loadStudents();
            loadFees();
        });

        table.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                int row = table.getSelectedRow();
                txtId.setText(model.getValueAt(row, 0).toString());
                cmbStudent.setSelectedItem(model.getValueAt(row, 1).toString());
                txtAmount.setText(model.getValueAt(row, 2).toString());
                cmbMethod.setSelectedItem(model.getValueAt(row, 3).toString());
                txtAcademicYear.setText(model.getValueAt(row, 4).toString());
                txtSemester.setText(model.getValueAt(row, 5).toString());
                cmbStatus.setSelectedItem(model.getValueAt(row, 6).toString());
            }
        });

        loadStudents();
        loadFees();
    }

    private void loadStudents() {
        cmbStudent.removeAllItems();
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT id, student_id, full_name FROM students")) {
            while (rs.next()) {
                cmbStudent.addItem(rs.getInt("id") + " - " + rs.getString("student_id") + " | " + rs.getString("full_name"));
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private void loadFees() {
        model.setRowCount(0);
        try (Connection con = DBConnection.getConnection()) {
            String sql = "SELECT f.id, CONCAT(s.student_id, ' - ', s.full_name) AS student, f.amount, f.payment_method, " +
                         "f.academic_year, f.semester, f.status, f.payment_date " +
                         "FROM fees f LEFT JOIN students s ON f.student_id = s.id";
            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery(sql);
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("id"),
                    rs.getString("student"),
                    rs.getDouble("amount"),
                    rs.getString("payment_method"),
                    rs.getString("academic_year"),
                    rs.getString("semester"),
                    rs.getString("status"),
                    rs.getTimestamp("payment_date")
                });
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private void addFee() {
        try (Connection con = DBConnection.getConnection()) {
            String sql = "INSERT INTO fees (student_id, amount, payment_method, academic_year, semester, status) VALUES (?,?,?,?,?,?)";
            PreparedStatement pst = con.prepareStatement(sql);
            int studentId = Integer.parseInt(cmbStudent.getSelectedItem().toString().split(" - ")[0]);
            pst.setInt(1, studentId);
            pst.setDouble(2, Double.parseDouble(txtAmount.getText()));
            pst.setString(3, cmbMethod.getSelectedItem().toString());
            pst.setString(4, txtAcademicYear.getText());
            pst.setString(5, txtSemester.getText());
            pst.setString(6, cmbStatus.getSelectedItem().toString());
            pst.executeUpdate();
            JOptionPane.showMessageDialog(this, "Payment Added Successfully");
            loadFees();
            clearFields();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }

    private void updateFee() {
        try (Connection con = DBConnection.getConnection()) {
            String sql = "UPDATE fees SET student_id=?, amount=?, payment_method=?, academic_year=?, semester=?, status=? WHERE id=?";
            PreparedStatement pst = con.prepareStatement(sql);
            int studentId = Integer.parseInt(cmbStudent.getSelectedItem().toString().split(" - ")[0]);
            pst.setInt(1, studentId);
            pst.setDouble(2, Double.parseDouble(txtAmount.getText()));
            pst.setString(3, cmbMethod.getSelectedItem().toString());
            pst.setString(4, txtAcademicYear.getText());
            pst.setString(5, txtSemester.getText());
            pst.setString(6, cmbStatus.getSelectedItem().toString());
            pst.setInt(7, Integer.parseInt(txtId.getText()));
            pst.executeUpdate();
            JOptionPane.showMessageDialog(this, "Payment Updated");
            loadFees();
            clearFields();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private void deleteFee() {
        if (JOptionPane.showConfirmDialog(this, "Delete this payment?") == JOptionPane.YES_OPTION) {
            try (Connection con = DBConnection.getConnection()) {
                PreparedStatement pst = con.prepareStatement("DELETE FROM fees WHERE id=?");
                pst.setInt(1, Integer.parseInt(txtId.getText()));
                pst.executeUpdate();
                JOptionPane.showMessageDialog(this, "Payment Deleted");
                loadFees();
                clearFields();
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, e.getMessage());
            }
        }
    }

    private void clearFields() {
        txtId.setText("");
        txtAmount.setText("");
        txtAcademicYear.setText("");
        txtSemester.setText("");
        cmbMethod.setSelectedIndex(0);
        cmbStatus.setSelectedIndex(0);
        if (cmbStudent.getItemCount() > 0) cmbStudent.setSelectedIndex(0);
    }
}