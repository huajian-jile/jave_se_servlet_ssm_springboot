package org.example.gui.ui;

import org.example.gui.dao.TeacherDao;
import org.example.gui.dao.TeacherDao.TeacherRow;
import org.example.gui.db.Db;

import javax.swing.*;
import javax.swing.table.AbstractTableModel;
import java.awt.*;
import java.sql.Date;
import java.util.ArrayList;
import java.util.List;

public class TeacherPanel extends JPanel {
    private final TeacherDao dao = new TeacherDao(Db.dataSource());
    private final TeacherTableModel model = new TeacherTableModel();
    private final JTable table = new JTable(model);

    private final JTextField fId = new JTextField();
    private final JTextField fTeacherNo = new JTextField();
    private final JTextField fName = new JTextField();
    private final JTextField fGender = new JTextField("男");
    private final JTextField fDept = new JTextField();
    private final JTextField fTitle = new JTextField();
    private final JTextField fHireDate = new JTextField(); // yyyy-MM-dd
    private final JTextField fPhone = new JTextField();
    private final JTextField fStatus = new JTextField("在职");

    public TeacherPanel() {
        super(new BorderLayout(10, 10));

        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) return;
            TeacherRow r = model.selected(table.getSelectedRow());
            if (r == null) return;
            fId.setText(String.valueOf(r.id()));
            fTeacherNo.setText(r.teacherNo());
            fName.setText(r.name());
            fGender.setText(r.gender());
            fDept.setText(r.deptGroup() == null ? "" : r.deptGroup());
            fTitle.setText(r.title() == null ? "" : r.title());
            fHireDate.setText(r.hireDate() == null ? "" : r.hireDate().toString());
            fPhone.setText(r.phone() == null ? "" : r.phone());
            fStatus.setText(r.status());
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
        form.add(Ui.formRow("工号", fTeacherNo));
        form.add(Box.createVerticalStrut(8));
        form.add(Ui.formRow("姓名", fName));
        form.add(Box.createVerticalStrut(8));
        form.add(Ui.formRow("性别", fGender));
        form.add(Box.createVerticalStrut(8));
        form.add(Ui.formRow("教研组", fDept));
        form.add(Box.createVerticalStrut(8));
        form.add(Ui.formRow("职称", fTitle));
        form.add(Box.createVerticalStrut(8));
        form.add(Ui.formRow("入职日", fHireDate));
        form.add(Box.createVerticalStrut(8));
        form.add(Ui.formRow("电话", fPhone));
        form.add(Box.createVerticalStrut(8));
        form.add(Ui.formRow("状态", fStatus));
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
        SwingWorker<List<TeacherRow>, Void> w = new SwingWorker<>() {
            @Override protected List<TeacherRow> doInBackground() throws Exception { return dao.list(); }
            @Override protected void done() {
                try { model.setRows(get()); }
                catch (Exception e) { Ui.error(TeacherPanel.this, "加载教师失败（先执行 sql/upgrade_add_teacher_module.sql）", e); }
            }
        };
        w.execute();
    }

    private void insert() {
        try {
            String teacherNo = fTeacherNo.getText().trim();
            String name = fName.getText().trim();
            if (teacherNo.isBlank() || name.isBlank()) {
                Ui.info(this, "工号/姓名不能为空");
                return;
            }
            dao.insert(
                    teacherNo,
                    name,
                    fGender.getText().trim(),
                    fDept.getText().trim(),
                    fTitle.getText().trim(),
                    parseDateOrNull(fHireDate.getText()),
                    fPhone.getText().trim(),
                    fStatus.getText().trim()
            );
            reload();
            clearForm();
        } catch (Exception e) {
            Ui.error(this, "新增教师失败", e);
        }
    }

    private void update() {
        try {
            if (fId.getText().isBlank()) {
                Ui.info(this, "请先选择一行再保存修改");
                return;
            }
            long id = Long.parseLong(fId.getText().trim());
            String teacherNo = fTeacherNo.getText().trim();
            String name = fName.getText().trim();
            if (teacherNo.isBlank() || name.isBlank()) {
                Ui.info(this, "工号/姓名不能为空");
                return;
            }
            dao.update(
                    id,
                    teacherNo,
                    name,
                    fGender.getText().trim(),
                    fDept.getText().trim(),
                    fTitle.getText().trim(),
                    parseDateOrNull(fHireDate.getText()),
                    fPhone.getText().trim(),
                    fStatus.getText().trim()
            );
            reload();
        } catch (Exception e) {
            Ui.error(this, "保存修改失败", e);
        }
    }

    private void delete() {
        try {
            if (fId.getText().isBlank()) {
                Ui.info(this, "请先选择要删除的教师");
                return;
            }
            long id = Long.parseLong(fId.getText().trim());
            int ok = JOptionPane.showConfirmDialog(this, "确认删除该教师？", "确认", JOptionPane.OK_CANCEL_OPTION);
            if (ok != JOptionPane.OK_OPTION) return;
            dao.delete(id);
            reload();
            clearForm();
        } catch (Exception e) {
            Ui.error(this, "删除教师失败", e);
        }
    }

    private void clearForm() {
        fId.setText("");
        fTeacherNo.setText("");
        fName.setText("");
        fGender.setText("男");
        fDept.setText("");
        fTitle.setText("");
        fHireDate.setText("");
        fPhone.setText("");
        fStatus.setText("在职");
        table.clearSelection();
    }

    private static Date parseDateOrNull(String s) {
        String x = (s == null) ? "" : s.trim();
        if (x.isBlank()) return null;
        return Date.valueOf(x); // yyyy-MM-dd
    }

    private static class TeacherTableModel extends AbstractTableModel {
        private final String[] cols = {"ID", "工号", "姓名", "性别", "教研组", "职称", "入职日", "电话", "状态"};
        private List<TeacherRow> rows = new ArrayList<>();

        public void setRows(List<TeacherRow> rows) {
            this.rows = rows == null ? new ArrayList<>() : rows;
            fireTableDataChanged();
        }

        public TeacherRow selected(int viewRow) {
            if (viewRow < 0 || viewRow >= rows.size()) return null;
            return rows.get(viewRow);
        }

        @Override public int getRowCount() { return rows.size(); }
        @Override public int getColumnCount() { return cols.length; }
        @Override public String getColumnName(int column) { return cols[column]; }

        @Override
        public Object getValueAt(int rowIndex, int columnIndex) {
            TeacherRow r = rows.get(rowIndex);
            return switch (columnIndex) {
                case 0 -> r.id();
                case 1 -> r.teacherNo();
                case 2 -> r.name();
                case 3 -> r.gender();
                case 4 -> r.deptGroup();
                case 5 -> r.title();
                case 6 -> r.hireDate();
                case 7 -> r.phone();
                case 8 -> r.status();
                default -> "";
            };
        }
    }
}

