package org.example.gui.ui;

import org.example.gui.dao.ScoreDao;
import org.example.gui.dao.ScoreDao.ExamRow;
import org.example.gui.dao.ScoreDao.ScoreRow;
import org.example.gui.dao.ScoreDao.SubjectRow;
import org.example.gui.db.Db;

import javax.swing.*;
import javax.swing.table.AbstractTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class ScorePanel extends JPanel {
    private final ScoreDao dao = new ScoreDao(Db.dataSource());

    private final JComboBox<ExamRow> exams = new JComboBox<>();
    private final JComboBox<SubjectRow> subjects = new JComboBox<>();

    private final ScoreTableModel model = new ScoreTableModel();
    private final JTable table = new JTable(model);

    private final JTextField fStudentId = new JTextField();
    private final JTextField fStudentNo = new JTextField();
    private final JTextField fStudentName = new JTextField();
    private final JTextField fScore = new JTextField();

    private Long currentExamSubjectId;

    public ScorePanel() {
        super(new BorderLayout(10, 10));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton bLoadExams = new JButton("加载考试");
        JButton bLoad = new JButton("加载成绩");
        top.add(new JLabel("考试"));
        top.add(exams);
        top.add(new JLabel("科目"));
        top.add(subjects);
        top.add(bLoadExams);
        top.add(bLoad);
        add(top, BorderLayout.NORTH);

        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) return;
            ScoreRow r = model.selected(table.getSelectedRow());
            if (r == null) return;
            fStudentId.setText(String.valueOf(r.studentId()));
            fStudentNo.setText(r.studentNo());
            fStudentName.setText(r.studentName());
            fScore.setText(r.scoreValue() == null ? "" : r.scoreValue().toString());
        });
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(buildRightForm(), BorderLayout.EAST);

        bLoadExams.addActionListener(e -> loadExams());
        bLoad.addActionListener(e -> reloadScores());

        exams.addActionListener(e -> loadSubjects());
        subjects.addActionListener(e -> {
            SubjectRow s = (SubjectRow) subjects.getSelectedItem();
            currentExamSubjectId = (s == null) ? null : s.id();
        });

        loadExams();
    }

    private JComponent buildRightForm() {
        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setPreferredSize(new Dimension(360, 10));

        fStudentId.setEnabled(false);
        fStudentNo.setEnabled(false);
        fStudentName.setEnabled(false);

        form.add(Ui.formRow("学生ID", fStudentId));
        form.add(Box.createVerticalStrut(8));
        form.add(Ui.formRow("学号", fStudentNo));
        form.add(Box.createVerticalStrut(8));
        form.add(Ui.formRow("姓名", fStudentName));
        form.add(Box.createVerticalStrut(8));
        form.add(Ui.formRow("分数", fScore));
        form.add(Box.createVerticalStrut(12));

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton bRefresh = new JButton("刷新");
        JButton bSave = new JButton("保存/录入");
        JButton bDelete = new JButton("删除成绩");
        JButton bClear = new JButton("清空");

        bRefresh.addActionListener(e -> reloadScores());
        bSave.addActionListener(e -> upsert());
        bDelete.addActionListener(e -> delete());
        bClear.addActionListener(e -> clearForm());

        btns.add(bRefresh);
        btns.add(bSave);
        btns.add(bDelete);
        btns.add(bClear);
        form.add(btns);

        form.add(Box.createVerticalGlue());
        return form;
    }

    private void loadExams() {
        SwingWorker<List<ExamRow>, Void> w = new SwingWorker<>() {
            @Override protected List<ExamRow> doInBackground() throws Exception { return dao.listExams(); }
            @Override protected void done() {
                try {
                    exams.removeAllItems();
                    for (ExamRow e : get()) exams.addItem(e);
                    loadSubjects();
                } catch (Exception e) {
                    Ui.error(ScorePanel.this, "加载考试失败", e);
                }
            }
        };
        w.execute();
    }

    private void loadSubjects() {
        ExamRow ex = (ExamRow) exams.getSelectedItem();
        if (ex == null) return;
        SwingWorker<List<SubjectRow>, Void> w = new SwingWorker<>() {
            @Override protected List<SubjectRow> doInBackground() throws Exception { return dao.listSubjects(ex.id()); }
            @Override protected void done() {
                try {
                    subjects.removeAllItems();
                    for (SubjectRow s : get()) subjects.addItem(s);
                    SubjectRow s = (SubjectRow) subjects.getSelectedItem();
                    currentExamSubjectId = (s == null) ? null : s.id();
                    reloadScores();
                } catch (Exception e) {
                    Ui.error(ScorePanel.this, "加载科目失败", e);
                }
            }
        };
        w.execute();
    }

    private void reloadScores() {
        if (currentExamSubjectId == null) return;
        long examSubjectId = currentExamSubjectId;
        SwingWorker<List<ScoreRow>, Void> w = new SwingWorker<>() {
            @Override protected List<ScoreRow> doInBackground() throws Exception { return dao.listScores(examSubjectId); }
            @Override protected void done() {
                try { model.setRows(get()); }
                catch (Exception e) { Ui.error(ScorePanel.this, "加载成绩失败", e); }
            }
        };
        w.execute();
    }

    private void upsert() {
        try {
            if (currentExamSubjectId == null) {
                Ui.info(this, "请先选择考试和科目");
                return;
            }
            if (fStudentId.getText().isBlank()) {
                Ui.info(this, "请先在表格中选择一个学生");
                return;
            }
            String scoreText = fScore.getText().trim();
            if (scoreText.isBlank()) {
                Ui.info(this, "分数不能为空");
                return;
            }
            long studentId = Long.parseLong(fStudentId.getText().trim());
            BigDecimal v = new BigDecimal(scoreText);
            dao.upsertScore(currentExamSubjectId, studentId, v);
            reloadScores();
        } catch (Exception e) {
            Ui.error(this, "保存成绩失败", e);
        }
    }

    private void delete() {
        try {
            if (currentExamSubjectId == null) {
                Ui.info(this, "请先选择考试和科目");
                return;
            }
            if (fStudentId.getText().isBlank()) {
                Ui.info(this, "请先选择一个学生");
                return;
            }
            long studentId = Long.parseLong(fStudentId.getText().trim());
            int ok = JOptionPane.showConfirmDialog(this, "确认删除该学生该科成绩？", "确认", JOptionPane.OK_CANCEL_OPTION);
            if (ok != JOptionPane.OK_OPTION) return;
            dao.deleteScore(currentExamSubjectId, studentId);
            reloadScores();
            clearForm();
        } catch (Exception e) {
            Ui.error(this, "删除成绩失败", e);
        }
    }

    private void clearForm() {
        fStudentId.setText("");
        fStudentNo.setText("");
        fStudentName.setText("");
        fScore.setText("");
        table.clearSelection();
    }

    private static class ScoreTableModel extends AbstractTableModel {
        private final String[] cols = {"学生ID", "学号", "姓名", "分数"};
        private List<ScoreRow> rows = new ArrayList<>();

        public void setRows(List<ScoreRow> rows) {
            this.rows = rows == null ? new ArrayList<>() : rows;
            fireTableDataChanged();
        }

        public ScoreRow selected(int viewRow) {
            if (viewRow < 0 || viewRow >= rows.size()) return null;
            return rows.get(viewRow);
        }

        @Override public int getRowCount() { return rows.size(); }
        @Override public int getColumnCount() { return cols.length; }
        @Override public String getColumnName(int column) { return cols[column]; }

        @Override
        public Object getValueAt(int rowIndex, int columnIndex) {
            ScoreRow r = rows.get(rowIndex);
            return switch (columnIndex) {
                case 0 -> r.studentId();
                case 1 -> r.studentNo();
                case 2 -> r.studentName();
                case 3 -> r.scoreValue();
                default -> "";
            };
        }
    }
}

