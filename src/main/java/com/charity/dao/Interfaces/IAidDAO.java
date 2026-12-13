package com.charity.dao.Interfaces;

import com.charity.model.Aid;
import java.util.List;

public interface IAidDAO {
    int insert(Aid a);
    void update(Aid a);
    void delete(int id);
    Aid findById(int id);
    List<Aid> findAll();
    List<Aid> findByBeneficiaryId(int beneficiaryId);
    int count();
}