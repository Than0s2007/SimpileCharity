package com.charity.gui;
 
import com.charity.dao.Implementations.AidDAO;
import com.charity.dao.Implementations.BeneficiaryDAO;
import com.charity.dao.Implementations.DonationDAO;
import com.charity.dao.Implementations.DonorDAO;
import com.charity.dao.Implementations.VolunteerDAO;
import com.charity.dao.Interfaces.IAidDAO;
import com.charity.dao.Interfaces.IBeneficiaryDAO;
import com.charity.dao.Interfaces.IDonationDAO;
import com.charity.dao.Interfaces.IDonorDAO;
import com.charity.dao.Interfaces.IVolunteerDAO;
 
import javax.swing.JFrame;
import javax.swing.JTabbedPane;
 
import java.awt.ComponentOrientation;
import java.awt.Dimension;
 
public class MainFrame extends JFrame {
 
    public MainFrame() {
        super("جمعية عباد الرحمن الخيرية");
 
        // DAO واحد لكل جدول
        IDonorDAO donorDAO = new DonorDAO();
        IVolunteerDAO volunteerDAO = new VolunteerDAO();
        IBeneficiaryDAO beneficiaryDAO = new BeneficiaryDAO();
        IDonationDAO donationDAO = new DonationDAO();
        IAidDAO aidDAO = new AidDAO();
 
        // التبويبات
        AnalysisForm analysisForm = new AnalysisForm(
                donorDAO, volunteerDAO, beneficiaryDAO, donationDAO, aidDAO);
 
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("المتبرعون", new DonorForm(donorDAO));
        tabs.addTab("المتطوعون", new VolunteerForm(volunteerDAO));
        tabs.addTab("المستفيدون", new BeneficiaryForm(beneficiaryDAO));
        tabs.addTab("التبرعات", new DonationForm(donationDAO, donorDAO, volunteerDAO));
        tabs.addTab("المساعدات", new AidForm(aidDAO, beneficiaryDAO, donationDAO));
        tabs.addTab("تحليل الجمعية", analysisForm);
 
        // تحديث التحليل كل ما أفتح التبويب
        tabs.addChangeListener(e -> {
            if (tabs.getSelectedComponent() == analysisForm) {
                analysisForm.refresh();
            }
        });
 
        add(tabs);
 
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 700);
        setMinimumSize(new Dimension(850, 600));
        setLocationRelativeTo(null);
        applyComponentOrientation(ComponentOrientation.RIGHT_TO_LEFT); // الواجهة من اليمين لليسار
    }
}
 