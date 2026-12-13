package com.charity.gui;
 
import com.charity.dao.Interfaces.IVolunteerDAO;
import com.charity.model.Volunteer;
 
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.util.List;
 
public class VolunteerForm extends JPanel {
 
    private final IVolunteerDAO dao;
 
    private final JTextField nameField = new JTextField();
    private final JComboBox<String> genderBox = new JComboBox<>(new String[]{"", "ذكر", "أنثى"});
    private final JTextField phoneField = new JTextField();
    private final JTextField roleField = new JTextField();
    private final JTextField searchField = new JTextField(15);
 
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"الرقم", "الاسم", "النوع", "الهاتف", "الدور"}, 0);
    private final JTable table = new JTable(model);
 
    public VolunteerForm(IVolunteerDAO dao) {
        this.dao = dao;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        table.setDefaultEditor(Object.class, null);
 
        // 1) الحقول
        JPanel form = new JPanel(new GridLayout(4, 2, 8, 8));
        form.add(new JLabel("الاسم *"));
        form.add(nameField);
        form.add(new JLabel("النوع"));
        form.add(genderBox);
        form.add(new JLabel("الهاتف"));
        form.add(phoneField);
        form.add(new JLabel("الدور"));
        form.add(roleField);
 
        // 2) الأزرار
        JButton addBtn = new JButton("إضافة");
        JButton updateBtn = new JButton("تعديل");
        JButton deleteBtn = new JButton("حذف");
        JButton clearBtn = new JButton("مسح الحقول");
        JButton searchBtn = new JButton("بحث");
        JButton refreshBtn = new JButton("تحديث");
 
        addBtn.addActionListener(e -> add());
        updateBtn.addActionListener(e -> update());
        deleteBtn.addActionListener(e -> delete());
        clearBtn.addActionListener(e -> clearForm());
        searchBtn.addActionListener(e -> search());
        refreshBtn.addActionListener(e -> refresh());
 
        JPanel buttons = new JPanel(new GridLayout(2, 1));
        JPanel row1 = new JPanel();
        row1.add(addBtn);
        row1.add(updateBtn);
        row1.add(deleteBtn);
        row1.add(clearBtn);
        JPanel row2 = new JPanel();
        row2.add(new JLabel("بحث بالاسم:"));
        row2.add(searchField);
        row2.add(searchBtn);
        row2.add(refreshBtn);
        buttons.add(row1);
        buttons.add(row2);
 
        add(form, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);
 
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                fillForm();
            }
        });
 
        refresh();
    }
 
    // ---------- الأزرار ----------
 
    private void add() {
        try {
            Volunteer v = new Volunteer();
            readForm(v);
            dao.insert(v);
            clearForm();
            refresh();
            GuiUtil.showInfo(this, "تمت الإضافة بنجاح");
        } catch (Exception e) {
            GuiUtil.showError(this, e);
        }
    }
 
    private void update() {
        int id = GuiUtil.getSelectedId(table);
        if (id < 0) {
            GuiUtil.showInfo(this, "اختر سجلًا من الجدول أولًا");
            return;
        }
        try {
            Volunteer v = dao.findById(id);
            if (v == null) {
                throw new IllegalArgumentException("لم يتم العثور على المتطوع رقم " + id);
            }
            readForm(v);
            dao.update(v);
            clearForm();
            refresh();
            GuiUtil.showInfo(this, "تم التحديث بنجاح");
        } catch (Exception e) {
            GuiUtil.showError(this, e);
        }
    }
 
    private void delete() {
        int id = GuiUtil.getSelectedId(table);
        if (id < 0) {
            GuiUtil.showInfo(this, "اختر سجلًا من الجدول أولًا");
            return;
        }
        if (!GuiUtil.confirm(this, "هل تريد حذف المتطوع رقم " + id + "؟")) {
            return;
        }
        try {
            dao.delete(id);
            clearForm();
            refresh();
        } catch (Exception e) {
            GuiUtil.showError(this, e);
        }
    }
 
    private void search() {
        try {
            String keyword = searchField.getText().trim();
            if (keyword.isEmpty()) {
                refresh();
            } else {
                loadTable(dao.searchByName(keyword));
            }
        } catch (Exception e) {
            GuiUtil.showError(this, e);
        }
    }
 
    // ---------- مساعدات ----------
 
    // بيقرأ الحقول ويحطها في الكائن (مستخدمة في الإضافة والتعديل)
    private void readForm(Volunteer v) {
        v.setName(GuiUtil.required(nameField.getText(), "الاسم"));
        v.setPhone(GuiUtil.emptyToNull(phoneField.getText()));
        v.setRole(GuiUtil.emptyToNull(roleField.getText()));
        if (genderBox.getSelectedIndex() == 1) {
            v.setGender(Volunteer.Gender.MALE);
        } else if (genderBox.getSelectedIndex() == 2) {
            v.setGender(Volunteer.Gender.FEMALE);
        } else {
            v.setGender(null);
        }
    }
 
    public void refresh() {
        try {
            loadTable(dao.findAll());
        } catch (Exception e) {
            GuiUtil.showError(this, e);
        }
    }
 
    private void loadTable(List<Volunteer> volunteers) {
        clearForm();
        model.setRowCount(0);
        for (Volunteer v : volunteers) {
            model.addRow(new Object[]{
                    v.getId(), v.getName(), genderText(v.getGender()), v.getPhone(), v.getRole()
            });
        }
    }
 
    private String genderText(Volunteer.Gender gender) {
        if (gender == null) {
            return "";
        }
        return gender == Volunteer.Gender.MALE ? "ذكر" : "أنثى";
    }
 
    private void fillForm() {
        int id = GuiUtil.getSelectedId(table);
        if (id < 0) {
            return;
        }
        try {
            Volunteer v = dao.findById(id);
            if (v == null) {
                return;
            }
            nameField.setText(v.getName());
            phoneField.setText(v.getPhone() == null ? "" : v.getPhone());
            roleField.setText(v.getRole() == null ? "" : v.getRole());
            if (v.getGender() == null) {
                genderBox.setSelectedIndex(0);
            } else {
                genderBox.setSelectedIndex(v.getGender() == Volunteer.Gender.MALE ? 1 : 2);
            }
        } catch (Exception e) {
            GuiUtil.showError(this, e);
        }
    }
 
    private void clearForm() {
        table.clearSelection();
        nameField.setText("");
        genderBox.setSelectedIndex(0);
        phoneField.setText("");
        roleField.setText("");
    }
}
 