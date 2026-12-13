package com.charity.gui;
 
import com.charity.dao.Interfaces.IDonorDAO;
import com.charity.model.Donor;
 
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.util.List;
 
public class DonorForm extends JPanel {
 
    private final IDonorDAO dao;
 
    // خانات الإدخال
    private final JTextField nameField = new JTextField();
    private final JTextField countryField = new JTextField();
    private final JTextField cityField = new JTextField();
    private final JTextField phonesField = new JTextField();
    private final JTextField searchField = new JTextField(15);
 
    // الجدول
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"الرقم", "الاسم", "الدولة", "المدينة", "أرقام الهاتف"}, 0);
    private final JTable table = new JTable(model);
 
    public DonorForm(IDonorDAO dao) {
        this.dao = dao;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        table.setDefaultEditor(Object.class, null); // الجدول للعرض فقط
 
        // 1) الحقول (فوق)
        JPanel form = new JPanel(new GridLayout(4, 2, 8, 8));
        form.add(new JLabel("الاسم *"));
        form.add(nameField);
        form.add(new JLabel("الدولة *"));
        form.add(countryField);
        form.add(new JLabel("المدينة *"));
        form.add(cityField);
        form.add(new JLabel("أرقام الهاتف (مفصولة بفاصلة)"));
        form.add(phonesField);
 
        // 2) الأزرار (تحت)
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
 
        // لما أختار صف من الجدول، البيانات تظهر في الحقول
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
            Donor d = new Donor(0,
                    GuiUtil.required(nameField.getText(), "الاسم"),
                    GuiUtil.required(countryField.getText(), "الدولة"),
                    GuiUtil.required(cityField.getText(), "المدينة"),
                    GuiUtil.splitCsvDistinct(phonesField.getText()));
            dao.insert(d);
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
            Donor d = new Donor(id,
                    GuiUtil.required(nameField.getText(), "الاسم"),
                    GuiUtil.required(countryField.getText(), "الدولة"),
                    GuiUtil.required(cityField.getText(), "المدينة"),
                    GuiUtil.splitCsvDistinct(phonesField.getText()));
            dao.update(d);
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
        if (!GuiUtil.confirm(this, "هل تريد حذف المتبرع رقم " + id + "؟")) {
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
 
    public void refresh() {
        try {
            loadTable(dao.findAll());
        } catch (Exception e) {
            GuiUtil.showError(this, e);
        }
    }
 
    private void loadTable(List<Donor> donors) {
        clearForm();
        model.setRowCount(0);
        for (Donor d : donors) {
            model.addRow(new Object[]{
                    d.getId(), d.getName(), d.getCountry(), d.getCity(),
                    String.join(", ", d.getPhones())
            });
        }
    }
 
    private void fillForm() {
        int id = GuiUtil.getSelectedId(table);
        if (id < 0) {
            return;
        }
        try {
            Donor d = dao.findById(id);
            if (d == null) {
                return;
            }
            nameField.setText(d.getName());
            countryField.setText(d.getCountry());
            cityField.setText(d.getCity());
            phonesField.setText(String.join(", ", d.getPhones()));
        } catch (Exception e) {
            GuiUtil.showError(this, e);
        }
    }
 
    private void clearForm() {
        table.clearSelection();
        nameField.setText("");
        countryField.setText("");
        cityField.setText("");
        phonesField.setText("");
    }
}
 