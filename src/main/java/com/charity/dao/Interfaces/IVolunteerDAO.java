package com.charity.dao.Interfaces;

import com.charity.model.Volunteer;
import java.util.List;

public interface IVolunteerDAO {
    int insert(Volunteer v);
    void update(Volunteer v);
    void delete(int id);
    Volunteer findById(int id);
    List<Volunteer> findAll();
    List<Volunteer> searchByName(String keyword);
}