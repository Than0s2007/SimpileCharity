package com.charity.dao.Implementations;

import com.charity.dao.Interfaces.IVolunteerDAO;
import com.charity.database.DBConnection;
import com.charity.model.Volunteer;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class VolunteerDAO implements IVolunteerDAO {

    private static final String SELECT =
            "SELECT id, name, gender, phone, `role` FROM Volunteer";

    private final Connection con = DBConnection.getConnection();

    @Override
    public int insert(Volunteer v) {
        String sql = "INSERT INTO Volunteer (name, gender, phone, `role`) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            fill(ps, v);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                rs.next();
                v.setId(rs.getInt(1));
            }
            return v.getId();
        } catch (SQLException e) {
            throw new RuntimeException("Insert volunteer failed", e);
        }
    }

    @Override
    public void update(Volunteer v) {
        String sql = "UPDATE Volunteer SET name = ?, gender = ?, phone = ?, `role` = ? WHERE id = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            fill(ps, v);
            ps.setInt(5, v.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Update volunteer failed", e);
        }
    }

    @Override
    public void delete(int id) {

		try (PreparedStatement ps = con.prepareStatement("DELETE FROM Volunteer WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new IllegalStateException(
                    "لا يمكن حذف المتطوع رقم " + id + " لأنه مرتبط بتبرعات", e);
        } catch (SQLException e) {
            throw new RuntimeException("Delete volunteer failed", e);
        }
    }

    @Override
    public Volunteer findById(int id) {
        List<Volunteer> list = query(SELECT + " WHERE id = ?", id);
        return list.isEmpty() ? null : list.get(0);
    }

    @Override
    public List<Volunteer> findAll() {
        return query(SELECT + " ORDER BY id");
    }

    @Override
    public List<Volunteer> searchByName(String keyword) {
        return query(SELECT + " WHERE name LIKE ? ORDER BY name", "%" + keyword + "%");
    }

    // ---------- helpers ----------

    // مع ال READ Operations
    private List<Volunteer> query(String sql, Object... params) {
        List<Volunteer> list = new ArrayList<>();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                ps.setObject(i + 1, params[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Volunteer v = new Volunteer();
                    v.setId(rs.getInt("id"));
                    v.setName(rs.getString("name"));
                    String gender = rs.getString("gender");
                    v.setGender(gender == null ? null : Volunteer.Gender.valueOf(gender.trim().toUpperCase()));
                    v.setPhone(rs.getString("phone"));
                    v.setRole(rs.getString("role"));
                    list.add(v);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Load volunteers failed", e);
        }
        return list;
    }

    // مع ال CREATE & Update & Delete
    private void fill(PreparedStatement ps, Volunteer v) throws SQLException {
        ps.setString(1, v.getName());
        ps.setString(2, v.getGender() == null ? null : v.getGender().name());
        ps.setString(3, v.getPhone());
        ps.setString(4, v.getRole());
    }
}