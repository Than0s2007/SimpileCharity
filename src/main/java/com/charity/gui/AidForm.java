package com.charity.gui;
 
import com.charity.dao.Interfaces.IAidDAO;
import com.charity.dao.Interfaces.IBeneficiaryDAO;
import com.charity.dao.Interfaces.IDonationDAO;
import com.charity.model.Aid;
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
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
 
public class AidForm extends JPanel {
 
    private final IAidDAO dao;
    private final IBeneficiaryDAO beneficiaryDAO;
    private final IDonationDAO donationDAO;
 
    private final JComboBox<String> typeBox = new JComboBox<>(new String[]{"مالي", "عيني"});
    private final JTextField amountField = new JTextField();
    private final JTextField descriptionField = new JTextField();
    private final JTextField beneficiariesField = new JTextField();   // مثال: 1, 2, 3
    private final JTextField donationsField = new JTextField();       // مثال: 1:500, 2:300
 
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"الرقم", "النوع", "المبلغ", "الوصف", "التاريخ",
                    "أرقام المستفيدين", "التبرعات المرتبطة"}, 0);
    private final JTable table = new JTable(model);
 
    // بنستخدم beneficiaryDAO و donationDAO للتأكد إن الأرقام اللي المستخدم
    // كتبها موجودة فعلًا، بدل ما الخطأ يظهر من الـ Foreign Key في الداتابيز.
    public AidForm(IAidDAO dao, IBeneficiaryDAO beneficiaryDAO, IDonationDAO donationDAO) {
        this.dao = dao;
        this.beneficiaryDAO = beneficiaryDAO;
        this.donationDAO = donationDAO;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        table.setDefaultEditor(Object.class, null);
 
        // 1) الحقول
        JPanel form = new JPanel(new GridLayout(5, 2, 8, 8));
        form.add(new JLabel("نوع المساعدة *"));
        form.add(typeBox);
        form.add(new JLabel("المبلغ (للمالي فقط)"));
        form.add(amountField);
        form.add(new JLabel("الوصف (مطلوب للعيني)"));
        form.add(descriptionField);
        form.add(new JLabel("أرقام المستفيدين * (مثال: 1, 2)"));
        form.add(beneficiariesField);
        form.add(new JLabel("التبرعات (رقم:مبلغ — مثال: 1:500, 2:300)"));
        form.add(donationsField);
 
        // 2) الأزرار
        JButton addBtn = new JButton("إضافة");
        JButton updateBtn = new JButton("تعديل");
        JButton deleteBtn = new JButton("حذف");
        JButton clearBtn = new JButton("مسح الحقول");
        JButton refreshBtn = new JButton("تحديث");
 
        addBtn.addActionListener(e -> add());
        updateBtn.addActionListener(e -> update());
        deleteBtn.addActionListener(e -> delete());
        clearBtn.addActionListener(e -> clearForm());
        refreshBtn.addActionListener(e -> refresh());
 
        JPanel buttons = new JPanel();
        buttons.add(addBtn);
        buttons.add(updateBtn);
        buttons.add(deleteBtn);
        buttons.add(clearBtn);
        buttons.add(refreshBtn);
 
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
            Aid a = new Aid();
            readForm(a);
            a.setDate(LocalDate.now());
            a.validateDonationLinksTotal();
            dao.insert(a); // الـ DAO بيتأكد من الروابط والمبالغ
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
            Aid a = dao.findById(id);
            if (a == null) {
                throw new IllegalArgumentException("لم يتم العثور على المساعدة رقم " + id);
            }
            readForm(a);
            a.validateDonationLinksTotal();
            dao.update(a);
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
        if (!GuiUtil.confirm(this, "هل تريد حذف المساعدة رقم " + id + "؟")) {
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
 
    // ---------- مساعدات ----------
 
    // بيقرأ الحقول ويحطها في الكائن (مستخدمة في الإضافة والتعديل)
    private void readForm(Aid a) {
        List<Integer> beneficiaryIds = GuiUtil.splitIds(beneficiariesField.getText());
        if (beneficiaryIds.isEmpty()) {
            throw new IllegalArgumentException("أدخل رقم مستفيد واحد على الأقل");
        }
        for (Integer beneficiaryId : beneficiaryIds) {
            if (beneficiaryDAO.findById(beneficiaryId) == null) {
                throw new IllegalArgumentException("لا يوجد مستفيد بالرقم " + beneficiaryId);
            }
        }
 
        if (typeBox.getSelectedIndex() == 0) {
            a.setType(Aid.AidType.FINANCIAL);
            a.setAmount(GuiUtil.parsePositiveDecimal(amountField.getText(), "المبلغ"));
        } else {
            a.setType(Aid.AidType.IN_KIND);
            GuiUtil.required(descriptionField.getText(), "الوصف");
            a.setAmount(null);
        }
        a.setDescription(GuiUtil.emptyToNull(descriptionField.getText()));
        a.setBeneficiaryIds(beneficiaryIds);
        a.setDonationLinks(parseLinks(donationsField.getText()));
    }
 
    // "1:500, 2:300" -> قائمة روابط التبرعات
    private List<Aid.DonationLink> parseLinks(String text) {
        List<Aid.DonationLink> links = new ArrayList<>();
        Set<Integer> seen = new HashSet<>();
        for (String part : GuiUtil.splitCsv(text)) {
            String[] p = part.split(":");
            if (p.length > 2) {
                throw new IllegalArgumentException(
                        "صيغة التبرع غير صحيحة: " + part + " (استخدم رقم:مبلغ)");
            }
            int donationId = GuiUtil.parseInt(p[0], "رقم التبرع");
            BigDecimal used = p.length > 1
                    ? GuiUtil.parsePositiveDecimal(p[1], "المبلغ المستخدم")
                    : null;

            if (!seen.add(donationId)) {
                throw new IllegalArgumentException("التبرع رقم " + donationId + " مكرر");
            }

            Donation donation = donationDAO.findById(donationId);
            if (donation == null) {
                throw new IllegalArgumentException("لا يوجد تبرع بالرقم " + donationId);
            }
            if (used != null && donation.gettype() != Donation.DonationType.FINANCIAL) {
                throw new IllegalArgumentException(
                        "التبرع رقم " + donationId + " عيني، مينفعش تحدّد له مبلغ مستخدم");
            }

            links.add(new Aid.DonationLink(donationId, used));
        }
        return links;
    }
 
    // قائمة الروابط -> "1:500, 2:300"
    private String linksToText(List<Aid.DonationLink> links) {
        List<String> parts = new ArrayList<>();
        for (Aid.DonationLink link : links) {
            if (link.getUsedAmount() == null) {
                parts.add(String.valueOf(link.getDonationId()));
            } else {
                parts.add(link.getDonationId() + ":" + link.getUsedAmount().toPlainString());
            }
        }
        return String.join(", ", parts);
    }
 
    // قائمة الأرقام -> "1, 2, 3"
    private String idsToText(List<Integer> ids) {
        List<String> parts = new ArrayList<>();
        for (Integer id : ids) {
            parts.add(String.valueOf(id));
        }
        return String.join(", ", parts);
    }
 
    public void refresh() {
        try {
            clearForm();
            model.setRowCount(0);
            for (Aid a : dao.findAll()) {
                model.addRow(new Object[]{
                        a.getId(),
                        a.getType() == Aid.AidType.FINANCIAL ? "مالي" : "عيني",
                        a.getAmount(),
                        a.getDescription(),
                        a.getDate(),
                        idsToText(a.getBeneficiaryIds()),
                        linksToText(a.getDonationLinks())
                });
            }
        } catch (Exception e) {
            GuiUtil.showError(this, e);
        }
    }
 
    private void fillForm() {
        int id = GuiUtil.getSelectedId(table);
        if (id < 0) {
            return;
        }
        try {
            Aid a = dao.findById(id);
            if (a == null) {
                return;
            }
            typeBox.setSelectedIndex(a.getType() == Aid.AidType.FINANCIAL ? 0 : 1);
            amountField.setText(a.getAmount() == null ? "" : a.getAmount().toPlainString());
            descriptionField.setText(a.getDescription() == null ? "" : a.getDescription());
            beneficiariesField.setText(idsToText(a.getBeneficiaryIds()));
            donationsField.setText(linksToText(a.getDonationLinks()));
        } catch (Exception e) {
            GuiUtil.showError(this, e);
        }
    }
 
    private void clearForm() {
        table.clearSelection();
        typeBox.setSelectedIndex(0);
        amountField.setText("");
        descriptionField.setText("");
        beneficiariesField.setText("");
        donationsField.setText("");
    }
}
 