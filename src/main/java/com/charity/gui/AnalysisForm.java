package com.charity.gui;
 
import com.charity.dao.Interfaces.IAidDAO;
import com.charity.dao.Interfaces.IBeneficiaryDAO;
import com.charity.dao.Interfaces.IDonationDAO;
import com.charity.dao.Interfaces.IDonorDAO;
import com.charity.dao.Interfaces.IVolunteerDAO;
import com.charity.model.Aid;
 
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import java.awt.BorderLayout;
import java.math.BigDecimal;
 
public class AnalysisForm extends JPanel {
 
    private final IDonorDAO donorDAO;
    private final IVolunteerDAO volunteerDAO;
    private final IBeneficiaryDAO beneficiaryDAO;
    private final IDonationDAO donationDAO;
    private final IAidDAO aidDAO;
 
    private final JTextArea textArea = new JTextArea();
 
    public AnalysisForm(IDonorDAO donorDAO, IVolunteerDAO volunteerDAO,
                        IBeneficiaryDAO beneficiaryDAO, IDonationDAO donationDAO,
                        IAidDAO aidDAO) {
        this.donorDAO = donorDAO;
        this.volunteerDAO = volunteerDAO;
        this.beneficiaryDAO = beneficiaryDAO;
        this.donationDAO = donationDAO;
        this.aidDAO = aidDAO;
 
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
 
        textArea.setEditable(false);
 
        JButton refreshBtn = new JButton("تحديث التحليل");
        refreshBtn.addActionListener(e -> refresh());
        JPanel bottom = new JPanel();
        bottom.add(refreshBtn);
 
        add(new JScrollPane(textArea), BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);
 
        refresh();
    }
 
    public void refresh() {
        try {
            // مجموع المساعدات المالية
            BigDecimal aidTotal = BigDecimal.ZERO;
            for (Aid aid : aidDAO.findAll()) {
                if (aid.getType() == Aid.AidType.FINANCIAL && aid.getAmount() != null) {
                    aidTotal = aidTotal.add(aid.getAmount());
                }
            }
 
            String text = "عدد المتبرعين: " + donorDAO.count() + "\n"
                    + "عدد المتطوعين: " + volunteerDAO.findAll().size() + "\n"
                    + "عدد المستفيدين: " + beneficiaryDAO.count() + "\n"
                    + "عدد التبرعات: " + donationDAO.count() + "\n"
                    + "عدد المساعدات: " + aidDAO.count() + "\n"
                    + "إجمالي التبرعات المالية: " + donationDAO.sumFinancial() + "\n"
                    + "إجمالي المساعدات المالية: " + aidTotal + "\n";
            textArea.setText(text);
        } catch (Exception e) {
            GuiUtil.showError(this, e);
        }
    }
}
 