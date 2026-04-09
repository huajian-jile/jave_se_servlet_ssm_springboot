package org.example.gui.ui;

import org.example.gui.dao.ClassDao;
import org.example.gui.dao.ClassDao.ClassRow;
import org.example.gui.db.Db;

import javax.swing.*;
import javax.swing.table.AbstractTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class ClassPanel extends JPanel {
    private final ClassDao dao = new ClassDao(Db.dataSource());
    private final ClassTableModel model = new ClassTableModel();
    private final JTable table = new JTable(model);

    private final JTextField fId = new JTextField();
    private final JTextField fClassName = new JTextField();
    private final JTextField fGrade = new JTextField();
    private final JTextField fHeadTeacher = new JTextField();
    private final JTextField fRoom = new JTextField();
    private final JTextField fCapacity = new JTextField("50");
    private final JTextField fStatus = new JTextField("在读");

    public ClassPanel() {
        super(new BorderLayout(10, 10));

        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) return;
            ClassRow r = model.selected(table.getSelectedRow());
            if (r == null) return;
            fId.setText(String.valueOf(r.id()));
            fClassName.setText(r.className());
            fGrade.setText(r.grade());
            fHeadTeacher.setText(r.headTeacher() == null ? "" : r.headTeacher());
            fRoom.setText(r.roomLocation() == null ? "" : r.roomLocation());
            fCapacity.setText(String.valueOf(r.capacity()));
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
        form.add(Ui.formRow("班级名", fClassName));
        form.add(Box.createVerticalStrut(8));
        form.add(Ui.formRow("年级", fGrade));
        form.add(Box.createVerticalStrut(8));
        form.add(Ui.formRow("班主任", fHeadTeacher));
        form.add(Box.createVerticalStrut(8));
        form.add(Ui.formRow("位置", fRoom));
        form.add(Box.createVerticalStrut(8));
        form.add(Ui.formRow("容量", fCapacity));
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
        SwingWorker<List<ClassRow>, Void> w = new SwingWorker<>() {
            @Override protected List<ClassRow> doInBackground() throws Exception { return dao.list(); }
            @Override protected void done() {
                try { model.setRows(get()); }
                catch (Exception e) { Ui.error(ClassPanel.this, "加载班级失败", e); }
            }
        };
        w.execute();
    }

    private void insert() {
        try {
            String className = fClassName.getText().trim();
            String grade = fGrade.getText().trim();
            String headTeacher = fHeadTeacher.getText().trim();
            String room = fRoom.getText().trim();
            int cap = Integer.parseInt(fCapacity.getText().trim());
            String status = fStatus.getText().trim();
            if (className.isBlank() || grade.isBlank()) {
                Ui.info(this, "班级名/年级不能为空");
                return;
            }
            dao.insert(className, grade, headTeacher, room, cap, status);
            reload();
            clearForm();
        } catch (Exception e) {
            Ui.error(this, "新增班级失败", e);
        }
    }

    private void update() {
        try {
            if (fId.getText().isBlank()) {
                Ui.info(this, "请先选择一行再保存修改");
                return;
            }
            long id = Long.parseLong(fId.getText().trim());
            String className = fClassName.getText().trim();
            String grade = fGrade.getText().trim();
            String headTeacher = fHeadTeacher.getText().trim();
            String room = fRoom.getText().trim();
            int cap = Integer.parseInt(fCapacity.getText().trim());
            String status = fStatus.getText().trim();
            if (className.isBlank() || grade.isBlank()) {
                Ui.info(this, "班级名/年级不能为空");
                return;
            }
            dao.update(id, className, grade, headTeacher, room, cap, status);
            reload();
        } catch (Exception e) {
            Ui.error(this, "保存修改失败", e);
        }
    }

    private void delete() {
        try {
            if (fId.getText().isBlank()) {
                Ui.info(this, "请先选择要删除的班级");
                return;
            }
            long id = Long.parseLong(fId.getText().trim());
            int ok = JOptionPane.showConfirmDialog(this, "确认删除该班级？", "确认", JOptionPane.OK_CANCEL_OPTION);
            if (ok != JOptionPane.OK_OPTION) return;
            dao.delete(id);
            reload();
            clearForm();
        } catch (Exception e) {
            Ui.error(this, "删除班级失败", e);
        }
    }

    private void clearForm() {
        fId.setText("");
        fClassName.setText("");
        fGrade.setText("");
        fHeadTeacher.setText("");
        fRoom.setText("");
        fCapacity.setText("50");
        fStatus.setText("在读");
        table.clearSelection();
    }

    private static class ClassTableModel extends AbstractTableModel {
        private final String[] cols = {"ID", "班级名", "年级", "班主任", "位置", "容量", "状态"};
        private List<ClassRow> rows = new ArrayList<>();

        public void setRows(List<ClassRow> rows) {
            this.rows = rows == null ? new ArrayList<>() : rows;
            fireTableDataChanged();
        }

        public ClassRow selected(int viewRow) {
            if (viewRow < 0 || viewRow >= rows.size()) return null;
            return rows.get(viewRow);
        }

        @Override public int getRowCount() { return rows.size(); }
        @Override public int getColumnCount() { return cols.length; }
        @Override public String getColumnName(int column) { return cols[column]; }

        @Override
        public Object getValueAt(int rowIndex, int columnIndex) {
            ClassRow r = rows.get(rowIndex);
            return switch (columnIndex) {
                case 0 -> r.id();
                case 1 -> r.className();
                case 2 -> r.grade();
                case 3 -> r.headTeacher();
                case 4 -> r.roomLocation();
                case 5 -> r.capacity();
                case 6 -> r.status();
                default -> "";
            };
        }
    }
}

