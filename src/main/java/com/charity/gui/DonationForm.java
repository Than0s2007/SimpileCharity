package com.charity.gui;
 
import com.charity.dao.Interfaces.IDonationDAO;
import com.charity.dao.Interfaces.IDonorDAO;
import com.charity.dao.Interfaces.IVolunteerDAO;
import com.charity.model.Donation;
 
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
import java.time.LocalDate;
import java.util.List;
 
public class DonationForm extends JPanel {
 
    private final IDonationDAO dao;
    private final IDonorDAO donorDAO;
    private final IVolunteerDAO volunteerDAO;
 
    private final JComboBox<String> typeBox = new JComboBox<>(new String[]{"مالي", "عيني"});
    private final JTextField donorIdField = new JTextField();
    private final JTextField volunteerIdField = new JTextField();
    private final JTextField amountField = new JTextField();
    private final JTextField paymentField = new JTextField();
    private final JTextField descriptionField = new JTextField();
    private final JTextField searchField = new JTextField(15);
    private final JLabel remainingLabel = new JLabel();
 
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"الرقم", "النوع", "المتبرع", "المتطوع", "المبلغ",
                    "طريقة الدفع", "التاريخ", "الوصف"}, 0);
    private final JTable table = new JTable(model);
 
    public DonationForm(IDonationDAO dao, IDonorDAO donorDAO, IVolunteerDAO volunteerDAO) {
        this.dao = dao;
        this.donorDAO = donorDAO;
        this.volunteerDAO = volunteerDAO;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        table.setDefaultEditor(Object.class, null);
 
        // 1) الحقول
        JPanel form = new JPanel(new GridLayout(6, 2, 8, 8));
        form.add(new JLabel("النوع *"));
        form.add(typeBox);
        form.add(new JLabel("رقم المتبرع *"));
        form.add(donorIdField);
        form.add(new JLabel("رقم المتطوع (اختياري)"));
        form.add(volunteerIdField);
        form.add(new JLabel("المبلغ (للمالي فقط)"));
        form.add(amountField);
        form.add(new JLabel("طريقة الدفع (للمالي فقط)"));
        form.add(paymentField);
        form.add(new JLabel("الوصف (مطلوب للعيني)"));
        form.add(descriptionField);
 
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
 
        JPanel buttons = new JPanel(new GridLayout(3, 1));
        JPanel row1 = new JPanel();
        row1.add(addBtn);
        row1.add(updateBtn);
        row1.add(deleteBtn);
        row1.add(clearBtn);
        JPanel row2 = new JPanel();
        row2.add(new JLabel("بحث باسم المتبرع:"));
        row2.add(searchField);
        row2.add(searchBtn);
        row2.add(refreshBtn);
        JPanel row3 = new JPanel();
        row3.add(remainingLabel);
        buttons.add(row1);
        buttons.add(row2);
        buttons.add(row3);
 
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
            Donation d = new Donation();
            readForm(d);
            d.setdate(LocalDate.now());
            d.validate(); // مهم: الـ DAO مش بيعملها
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
            Donation d = dao.findById(id);
            if (d == null) {
                throw new IllegalArgumentException("لم يتم العثور على التبرع رقم " + id);
            }
            readForm(d);
            d.validate();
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
        if (!GuiUtil.confirm(this, "هل تريد حذف التبرع رقم " + id + "؟")) {
            return;
        }
        try {
            dao.delete(id); // بيترفض لو التبرع مربوط بمساعدة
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
                loadTable(dao.searchByDonorName(keyword));
            }
        } catch (Exception e) {
            GuiUtil.showError(this, e);
        }
    }
 
    // ---------- مساعدات ----------
 
    // بيقرأ الحقول ويحطها في الكائن (مستخدمة في الإضافة والتعديل)
    private void readForm(Donation d) {
        int donorId = GuiUtil.parseInt(donorIdField.getText(), "رقم المتبرع");
        Integer volunteerId = GuiUtil.parseOptionalInt(volunteerIdField.getText(), "رقم المتطوع");
 
        if (donorDAO.findById(donorId) == null) {
            throw new IllegalArgumentException("لم يتم العثور على المتبرع رقم " + donorId);
        }
        if (volunteerId != null && volunteerDAO.findById(volunteerId) == null) {
            throw new IllegalArgumentException("لم يتم العثور على المتطوع رقم " + volunteerId);
        }
 
        d.setdonorId(donorId);
        d.setvolunteerId(volunteerId);
        d.setdescription(GuiUtil.emptyToNull(descriptionField.getText()));
 
        if (typeBox.getSelectedIndex() == 0) {
            d.settype(Donation.DonationType.FINANCIAL);
            d.setamount(GuiUtil.parsePositiveDecimal(amountField.getText(), "المبلغ"));
            d.setpaymentMethod(GuiUtil.required(paymentField.getText(), "طريقة الدفع"));
        } else {
            d.settype(Donation.DonationType.IN_KIND);
            GuiUtil.required(descriptionField.getText(), "الوصف");
            d.setamount(null);
            d.setpaymentMethod(null);
        }
    }
 
    public void refresh() {
        try {
            loadTable(dao.findAll());
        } catch (Exception e) {
            GuiUtil.showError(this, e);
        }
    }
 
    private void loadTable(List<Donation> list) {
        clearForm();
        model.setRowCount(0);
        for (Donation d : list) {
            model.addRow(new Object[]{
                    d.getid(),
                    d.gettype() == Donation.DonationType.FINANCIAL ? "مالي" : "عيني",
                    d.getdonorName(),
                    d.getvolunteerName(),
                    d.getamount(),
                    d.getpaymentMethod(),
                    d.getdate(),
                    d.getdescription()
            });
        }
    }
 
    private void fillForm() {
        int id = GuiUtil.getSelectedId(table);
        if (id < 0) {
            return;
        }
        try {
            Donation d = dao.findById(id);
            if (d == null) {
                return;
            }
            typeBox.setSelectedIndex(d.gettype() == Donation.DonationType.FINANCIAL ? 0 : 1);
            donorIdField.setText(String.valueOf(d.getdonorId()));
            volunteerIdField.setText(d.getvolunteerID() == null ? "" : String.valueOf(d.getvolunteerID()));
            amountField.setText(d.getamount() == null ? "" : d.getamount().toPlainString());
            paymentField.setText(d.getpaymentMethod() == null ? "" : d.getpaymentMethod());
            descriptionField.setText(d.getdescription() == null ? "" : d.getdescription());
 
            // المبلغ المتبقي من التبرع (للتبرع المالي)
            java.math.BigDecimal remaining = dao.getRemainingAmount(id);
            remainingLabel.setText(remaining == null ? "" : "المبلغ المتبقي: " + remaining.toPlainString());
        } catch (Exception e) {
            GuiUtil.showError(this, e);
        }
    }
 
    private void clearForm() {
        table.clearSelection();
        typeBox.setSelectedIndex(0);
        donorIdField.setText("");
        volunteerIdField.setText("");
        amountField.setText("");
        paymentField.setText("");
        descriptionField.setText("");
        remainingLabel.setText("");
    }
}
 