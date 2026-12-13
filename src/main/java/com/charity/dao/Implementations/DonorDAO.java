package com.charity.dao.Implementations;

import com.charity.dao.Interfaces.IDonorDAO;
import com.charity.database.DBConnection;
import com.charity.model.Donor;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;

public class DonorDAO implements IDonorDAO {

    private static final String SELECT = "SELECT id, name, country, city FROM Donor";

    private final Connection con = DBConnection.getConnection();

    @Override
    public int insert(Donor d) {
        String sql = "INSERT INTO Donor (name, country, city) VALUES (?, ?, ?)";
        try {
            con.setAutoCommit(false);
            int id;
            try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                fill(ps, d);
                ps.executeUpdate();
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    rs.next();
                    id = rs.getInt(1);
                }
            }
            d.setId(id);
            savePhones(id, d.getPhones());
            con.commit();
            return id;
        } catch (SQLException e) {
            rollback();
            throw new RuntimeException("Insert donor failed: " + e.getMessage(), e);
        } catch (RuntimeException e) {
            rollback();
            throw e;
        } finally {
            autoCommit();
        }
    }

    @Override
    public void update(Donor d) {
        String sql = "UPDATE Donor SET name = ?, country = ?, city = ? WHERE id = ?";
        try {
            con.setAutoCommit(false);
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                fill(ps, d);
                ps.setInt(4, d.getId());
                ps.executeUpdate();
            }
            execute("DELETE FROM Donor_Phone WHERE donorId = ?", d.getId());
            savePhones(d.getId(), d.getPhones());
            con.commit();
        } catch (SQLException e) {
            rollback();
            throw new RuntimeException("Update donor failed", e);
        } catch (RuntimeException e) {
            rollback();
            throw e;
        } finally {
            autoCommit();
        }
    }

    @Override
    public void delete(int id) {

		try {
            execute("DELETE FROM Donor WHERE id = ?", id);
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new IllegalStateException(
                    "لا يمكن حذف المتبرع رقم " + id + " لأن له تبرعات مسجلة", e);
        } catch (SQLException e) {
            throw new RuntimeException("Delete donor failed", e);
        }
    }

    @Override
    public Donor findById(int id) {
        List<Donor> list = query(SELECT + " WHERE id = ?", id);
        return list.isEmpty() ? null : list.get(0);
    }

    @Override
    public List<Donor> findAll() {
        return query(SELECT + " ORDER BY id");
    }

    @Override
    public List<Donor> searchByName(String keyword) {
        return query(SELECT + " WHERE name LIKE ? ORDER BY name", "%" + keyword + "%");
    }

    @Override
    public int count() {
        try (PreparedStatement ps = con.prepareStatement("SELECT COUNT(*) FROM Donor");
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException e) {
            throw new RuntimeException("Count donors failed", e);
        }
    }

    // ---------- helpers ----------

    private List<Donor> query(String sql, Object... params) {
        List<Donor> list = new ArrayList<>();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                ps.setObject(i + 1, params[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Donor d = new Donor();
                    d.setId(rs.getInt("id"));
                    d.setName(rs.getString("name"));

                    String country = rs.getString("country");
                    if (!blank(country)) d.setCountry(country);

                    String city = rs.getString("city");
                    if (!blank(city)) d.setCity(city);

                    list.add(d);
                }
            }
            for (Donor d : list) {
                loadPhones(d);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Load donors failed", e);
        }
        return list;
    }

    private void loadPhones(Donor d) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(
                "SELECT phone FROM Donor_Phone WHERE donorId = ? ORDER BY phone")) {
            ps.setInt(1, d.getId());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    d.addPhone(rs.getString("phone"));
                }
            }
        }
    }

    private void savePhones(int id, List<String> phones) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(
                "INSERT INTO Donor_Phone (donorId, phone) VALUES (?, ?)")) {
            for (String phone : new LinkedHashSet<>(phones)) {
                if (!blank(phone)) {
                    ps.setInt(1, id);
                    ps.setString(2, phone.trim());
                    ps.executeUpdate();
                }
            }
        }
    }

    private void fill(PreparedStatement ps, Donor d) throws SQLException {
        ps.setString(1, d.getName());
        ps.setString(2, d.getCountry());
        ps.setString(3, d.getCity());
    }

    private void execute(String sql, int id) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    private void rollback() {
        try { con.rollback(); } catch (SQLException ignored) { }
    }

    private void autoCommit() {
        try { con.setAutoCommit(true); } catch (SQLException ignored) { }
    }

    private static boolean blank(String value) {
        return value == null || value.isBlank();
    }
}