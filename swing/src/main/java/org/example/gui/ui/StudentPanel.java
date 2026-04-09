package org.example.gui.ui;

import org.example.gui.dao.StudentDao;
import org.example.gui.dao.StudentDao.StudentRow;
import org.example.gui.db.Db;

import javax.swing.*;
import javax.swing.table.AbstractTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class StudentPanel extends JPanel {
    private final StudentDao dao = new StudentDao(Db.dataSource());
    private final StudentTableModel model = new StudentTableModel();
    private final JTable table = new JTable(model);

    private final JTextField fId = new JTextField();
    private final JTextField fStudentNo = new JTextField();
    private final JTextField fName = new JTextField();
    private final JTextField fGender = new JTextField("男");
    private final JTextField fEnrollYear = new JTextField("2024");
    private final JTextField fClassId = new JTextField();

    public StudentPanel() {
        super(new BorderLayout(10, 10));

        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) return;
            StudentRow r = model.selected(table.getSelectedRow());
            if (r == null) return;
            fId.setText(String.valueOf(r.id()));
            fStudentNo.setText(r.studentNo());
            fName.setText(r.name());
            fGender.setText(r.gender());
            fEnrollYear.setText(String.valueOf(r.enrollYear()));
            fClassId.setText(r.classId() == null ? "" : String.valueOf(r.classId()));
        });

        add(new JScrollPane(table), BorderLayout.CENTER);
        add(buildRightForm(), BorderLayout.EAST);

        reload();
    }

    private JComponent buildRightForm() {
        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setPreferredSize(new Dimension(360, 10));

        fId.setEnabled(false);

        form.add(Ui.formRow("ID", fId));
        form.add(Box.createVerticalStrut(8));
        form.add(Ui.formRow("学号", fStudentNo));
        form.add(Box.createVerticalStrut(8));
        form.add(Ui.formRow("姓名", fName));
        form.add(Box.createVerticalStrut(8));
        form.add(Ui.formRow("性别", fGender));
        form.add(Box.createVerticalStrut(8));
        form.add(Ui.formRow("入学年", fEnrollYear));
        form.add(Box.createVerticalStrut(8));
        form.add(Ui.formRow("班级ID", fClassId));
        form.add(Box.createVerticalStrut(12));

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton bReload = new JButton("刷新");
        JButton bNew = new JButton("新增");
        JButton bSave = new JButton("保存修改");
        JButton bDel = new JButton("删除");
        JButton bClear = new JButton("清空");

        bReload.addActionListener(e -> reload());
        bNew.addActionListener(e -> insert());
        bSave.addActionListener(e -> update());
        bDel.addActionListener(e -> delete());
        bClear.addActionListener(e -> clearForm());

        btns.add(bReload);
        btns.add(bNew);
        btns.add(bSave);
        btns.add(bDel);
        btns.add(bClear);
        form.add(btns);

        form.add(Box.createVerticalGlue());
        return form;
    }

    private void reload() {
        SwingWorker<List<StudentRow>, Void> w = new SwingWorker<>() {
            @Override protected List<StudentRow> doInBackground() throws Exception { return dao.list(); }
            @Override protected void done() {
                try {
                    model.setRows(get());
                } catch (Exception e) {
                    Ui.error(StudentPanel.this, "加载学生列表失败", e);
                }
            }
        };
        w.execute();
    }

    private void insert() {
        try {
            String studentNo = fStudentNo.getText().trim();
            String name = fName.getText().trim();
            String gender = fGender.getText().trim();
            int enrollYear = Integer.parseInt(fEnrollYear.getText().trim());
            Long classId = parseLongOrNull(fClassId.getText());
            if (studentNo.isBlank() || name.isBlank()) {
                Ui.info(this, "学号/姓名不能为空");
                return;
            }
            if (gender.isBlank()) gender = "男";
            dao.insert(studentNo, name, gender, enrollYear, classId);
            reload();
            clearForm();
        } catch (Exception e) {
            Ui.error(this, "新增学生失败", e);
        }
    }

    private void update() {
        try {
            if (fId.getText().isBlank()) {
                Ui.info(this, "请先在表格中选择一行再保存修改");
                return;
            }
            long id = Long.parseLong(fId.getText().trim());
            String studentNo = fStudentNo.getText().trim();
            String name = fName.getText().trim();
            String gender = fGender.getText().trim();
            int enrollYear = Integer.parseInt(fEnrollYear.getText().trim());
            Long classId = parseLongOrNull(fClassId.getText());
            if (studentNo.isBlank() || name.isBlank()) {
                Ui.info(this, "学号/姓名不能为空");
                return;
            }
            if (gender.isBlank()) gender = "男";
            dao.update(id, studentNo, name, gender, enrollYear, classId);
            reload();
        } catch (Exception e) {
            Ui.error(this, "保存修改失败", e);
        }
    }

    private void delete() {
        try {
            if (fId.getText().isBlank()) {
                Ui.info(this, "请先选择要删除的学生");
                return;
            }
            long id = Long.parseLong(fId.getText().trim());
            int ok = JOptionPane.showConfirmDialog(this, "确认删除该学生？", "确认", JOptionPane.OK_CANCEL_OPTION);
            if (ok != JOptionPane.OK_OPTION) return;
            dao.delete(id);
            reload();
            clearForm();
        } catch (Exception e) {
            Ui.error(this, "删除学生失败", e);
        }
    }

    private void clearForm() {
        fId.setText("");
        fStudentNo.setText("");
        fName.setText("");
        fGender.setText("男");
        fEnrollYear.setText("2024");
        fClassId.setText("");
        table.clearSelection();
    }

    private static Long parseLongOrNull(String s) {
        String x = (s == null) ? "" : s.trim();
        if (x.isBlank()) return null;
        return Long.parseLong(x);
    }

    private static class StudentTableModel extends AbstractTableModel {
        private final String[] cols = {"ID", "学号", "姓名", "性别", "入学年", "班级ID", "班级"};
        private List<StudentRow> rows = new ArrayList<>();

        public void setRows(List<StudentRow> rows) {
            this.rows = rows == null ? new ArrayList<>() : rows;
            fireTableDataChanged();
        }

        public StudentRow selected(int viewRow) {
            if (viewRow < 0 || viewRow >= rows.size()) return null;
            return rows.get(viewRow);
        }

        @Override public int getRowCount() { return rows.size(); }
        @Override public int getColumnCount() { return cols.length; }
        @Override public String getColumnName(int column) { return cols[column]; }

        @Override
        public Object getValueAt(int rowIndex, int columnIndex) {
            StudentRow r = rows.get(rowIndex);
            return switch (columnIndex) {
                case 0 -> r.id();
                case 1 -> r.studentNo();
                case 2 -> r.name();
                case 3 -> r.gender();
                case 4 -> r.enrollYear();
                case 5 -> r.classId();
                case 6 -> r.className();
                default -> "";
            };
        }
    }
}

