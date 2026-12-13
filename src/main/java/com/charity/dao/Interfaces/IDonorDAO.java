package com.charity.dao.Interfaces;

import com.charity.model.Donor;
import java.util.List;

public interface IDonorDAO {
    int insert(Donor d);
    void update(Donor d);
    void delete(int id);
    Donor findById(int id);
    List<Donor> findAll();
    List<Donor> searchByName(String keyword);
    int count();
}