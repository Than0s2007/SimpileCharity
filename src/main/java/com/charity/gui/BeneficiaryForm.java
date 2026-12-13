package com.charity.gui;

import com.charity.dao.Interfaces.IBeneficiaryDAO;
import com.charity.model.Beneficiary;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JSplitPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.FlowLayout;
import java.util.List;

public class BeneficiaryForm extends JPanel {

    private final IBeneficiaryDAO dao;

    private final JTextField nameField = new JTextField();
    private final JTextField casteTypeField = new JTextField();
    private final JTextField cityField = new JTextField();
    private final JTextField streetField = new JTextField();
    private final JTextArea reportField = new JTextArea(3, 20);
    private final JTextField phonesField = new JTextField();
    private final JTextField searchField = new JTextField(15);
    private final JLabel summaryLabel = new JLabel("عدد المستفيدين: 0");

    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[]{"الرقم", "الاسم", "الفئة", "المدينة", "العنوان", "أرقام الهاتف"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(tableModel);

    public BeneficiaryForm(IBeneficiaryDAO dao) {
        this.dao = dao;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel formPanel = new JPanel(new GridLayout(6, 2, 8, 8));
        formPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createEtchedBorder(), "بيانات المستفيد"));
        formPanel.add(new JLabel("الاسم *"));
        formPanel.add(nameField);
        formPanel.add(new JLabel("الفئة"));
        formPanel.add(casteTypeField);
        formPanel.add(new JLabel("المدينة"));
        formPanel.add(cityField);
        formPanel.add(new JLabel("العنوان"));
        formPanel.add(streetField);
        reportField.setLineWrap(true);
        reportField.setWrapStyleWord(true);
        JScrollPane reportScroll = new JScrollPane(reportField);
        formPanel.add(new JLabel("التقرير / ملاحظات عن المستفيد"));
        formPanel.add(reportScroll);
        formPanel.add(new JLabel("أرقام الهاتف (مفصولة بفاصلة)"));
        formPanel.add(phonesField);

        JPanel editor = new JPanel(new BorderLayout());
        editor.add(formPanel, BorderLayout.CENTER);
        JScrollPane tableScroll = new JScrollPane(table);
        tableScroll.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createEtchedBorder(), "سجل المستفيدين"));
        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT, editor, tableScroll);
        splitPane.setResizeWeight(0.48);
        splitPane.setOneTouchExpandable(true);
        splitPane.setDividerSize(9);
        add(splitPane, BorderLayout.CENTER);

        JButton searchBtn = new JButton("بحث");
        searchBtn.addActionListener(e -> search());
        JButton refreshBtn = new JButton("تحديث");
        refreshBtn.addActionListener(e -> refresh());
        JButton deleteBtn = new JButton("حذف المحدد");
        deleteBtn.addActionListener(e -> deleteSelected());

        JButton updateBtn = new JButton("تعديل المحدد");
        updateBtn.addActionListener(e -> updateSelected());
        JButton clearBtn = new JButton("مسح الحقول");
        clearBtn.addActionListener(e -> {
            clearForm();
        });
        JButton addBtn = new JButton("إضافة مستفيد");
        addBtn.addActionListener(e -> addBeneficiary());

        JPanel searchControls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 3));
        searchControls.add(new JLabel("بحث باسم المستفيد:"));
        searchControls.add(searchField);
        searchControls.add(searchBtn);
        searchControls.add(refreshBtn);
        searchControls.add(summaryLabel);
        JPanel recordControls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 3));
        recordControls.add(addBtn);
        recordControls.add(updateBtn);
        recordControls.add(deleteBtn);
        recordControls.add(clearBtn);
        JPanel south = new JPanel(new GridLayout(2, 1, 0, 3));
        south.add(searchControls);
        south.add(recordControls);
        add(south, BorderLayout.SOUTH);

        table.getSelectionModel().addListSelectionListener((ListSelectionListener) e -> {
            if (!e.getValueIsAdjusting()) {
                fillFormFromSelection();
                updateBtn.setEnabled(table.getSelectedRow() >= 0);
                deleteBtn.setEnabled(table.getSelectedRow() >= 0);
            }
        });
        updateBtn.setEnabled(false);
        deleteBtn.setEnabled(false);

        applyComponentOrientation(java.awt.ComponentOrientation.RIGHT_TO_LEFT);
        refresh();
    }

    private void addBeneficiary() {
        try {
            Beneficiary b = new Beneficiary();
            b.setName(GuiUtil.required(nameField.getText(), "الاسم"));
            b.setCasteType(GuiUtil.emptyToNull(casteTypeField.getText()));
            b.setCity(GuiUtil.emptyToNull(cityField.getText()));
            b.setStreet(GuiUtil.emptyToNull(streetField.getText()));
            b.setReport(GuiUtil.emptyToNull(reportField.getText()));
            b.setPhones(GuiUtil.splitCsv(phonesField.getText()));

            dao.insert(b);

            clearForm();
            refresh();
            GuiUtil.showInfo(this, "تمت إضافة المستفيد بنجاح");
        } catch (Exception e) {
            GuiUtil.showError(this, e);
        }
    }

    private void updateSelected() {
        int id = GuiUtil.getSelectedId(table);
        if (id < 0) {
            GuiUtil.showInfo(this, "اختر سجلًا من الجدول أولًا");
            return;
        }
        try {
            String name = GuiUtil.required(nameField.getText(), "الاسم");
            Beneficiary b = dao.findById(id);
            if (b == null) {
                throw new IllegalArgumentException("لم يتم العثور على المستفيد");
            }
            b.setName(name);
            b.setCasteType(GuiUtil.emptyToNull(casteTypeField.getText()));
            b.setCity(GuiUtil.emptyToNull(cityField.getText()));
            b.setStreet(GuiUtil.emptyToNull(streetField.getText()));
            b.setReport(GuiUtil.emptyToNull(reportField.getText()));
            b.setPhones(GuiUtil.splitCsv(phonesField.getText()));

            dao.update(b);
            clearForm();
            refresh();
            GuiUtil.showInfo(this, "تم تحديث بيانات المستفيد بنجاح");
        } catch (Exception e) {
            GuiUtil.showError(this, e);
        }
    }

    private void fillFormFromSelection() {
        int id = GuiUtil.getSelectedId(table);
        if (id < 0) {
            return;
        }
        try {
            Beneficiary b = dao.findById(id);
            if (b == null) {
                return;
            }
            nameField.setText(b.getName() == null ? "" : b.getName());
            casteTypeField.setText(b.getCasteType() == null ? "" : b.getCasteType());
            cityField.setText(b.getCity() == null ? "" : b.getCity());
            streetField.setText(b.getStreet() == null ? "" : b.getStreet());
            reportField.setText(b.getReport() == null ? "" : b.getReport());
            phonesField.setText(b.getPhones() == null ? "" : String.join(", ", b.getPhones()));
        } catch (Exception e) {
            GuiUtil.showError(this, e);
        }
    }

    private void deleteSelected() {
        int id = GuiUtil.getSelectedId(table);
        if (id < 0) {
            GuiUtil.showInfo(this, "اختر سجلًا من الجدول أولًا");
            return;
        }
        if (!GuiUtil.confirm(this, "هل تريد حذف المستفيد رقم " + id + "؟")) {
            return;
        }
        try {
            dao.delete(id);
            clearForm();
            refresh();
        } catch (Exception e) {
            // لو المستفيد مربوط بمساعدة هيطلع الخطأ هنا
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

    public void refresh() {
        try {
            loadTable(dao.findAll());
            summaryLabel.setText("عدد المستفيدين: " + dao.count());
        } catch (Exception e) {
            GuiUtil.showError(this, e);
        }
    }

    private void loadTable(List<Beneficiary> list) {
        clearForm();
        tableModel.setRowCount(0);
        for (Beneficiary b : list) {
            tableModel.addRow(new Object[]{
                    b.getId(),
                    b.getName(),
                    b.getCasteType(),
                    b.getCity(),
                    b.getStreet(),
                    String.join(", ", b.getPhones())
            });
        }
    }

    private void clearForm() {
        table.clearSelection();
        nameField.setText("");
        casteTypeField.setText("");
        cityField.setText("");
        streetField.setText("");
        reportField.setText("");
        phonesField.setText("");
    }
}