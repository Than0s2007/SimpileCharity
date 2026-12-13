package com.charity.dao.Interfaces;

import com.charity.model.Beneficiary;
import java.util.List;

public interface IBeneficiaryDAO {
    int insert(Beneficiary b);
    void update(Beneficiary b);
    void delete(int id);
    Beneficiary findById(int id);
    List<Beneficiary> findAll();
    List<Beneficiary> searchByName(String keyword);
    int count();
}