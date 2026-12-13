package com.charity.dao.Interfaces;

import com.charity.model.Donation;
import java.math.BigDecimal;
import java.util.List;

public interface IDonationDAO {
    int insert(Donation d);
    void update(Donation d);
    void delete(int id);
    Donation findById(int id);
    List<Donation> findAll();
    List<Donation> searchByDonorName(String keyword);
    List<Donation> findByDonorId(int donorId);
    List<Donation> findAvailableForAid();
    BigDecimal getRemainingAmount(int donationId);
    BigDecimal sumFinancial();
    int count();
}