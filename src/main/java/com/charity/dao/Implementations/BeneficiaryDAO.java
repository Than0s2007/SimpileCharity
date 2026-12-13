package com.charity.dao.Implementations;

import com.charity.dao.Interfaces.IBeneficiaryDAO;
import com.charity.database.DBConnection;
import com.charity.model.Beneficiary;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;

public class BeneficiaryDAO implements IBeneficiaryDAO {

    private static final String SELECT =
            "SELECT id, name, casteType, city, street, report FROM Beneficiary";

    private final Connection con = DBConnection.getConnection();

    @Override
    public int insert(Beneficiary b) {
        String sql = "INSERT INTO Beneficiary (name, casteType, city, street, report) "
                + "VALUES (?, ?, ?, ?, ?)";
        try {
            con.setAutoCommit(false);
            int id;
            try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                fill(ps, b);
                ps.executeUpdate();
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    rs.next();
                    id = rs.getInt(1);
                }
            }
            b.setId(id);
            savePhones(id, b.getPhones());
            con.commit();
            return id;
        } catch (SQLException e) {
            rollback();
            throw new RuntimeException("Insert beneficiary failed", e);
        } catch (RuntimeException e) {
            rollback();
            throw e;
        } finally {
            autoCommit();
        }
    }

    @Override
    public void update(Beneficiary b) {
        String sql = "UPDATE Beneficiary SET name = ?, casteType = ?, city = ?, "
                + "street = ?, report = ? WHERE id = ?";
        try {
            con.setAutoCommit(false);
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                fill(ps, b);
                ps.setInt(6, b.getId());
                ps.executeUpdate();
            }
            execute("DELETE FROM Beneficiary_Phone WHERE beneficiaryId = ?", b.getId());
            savePhones(b.getId(), b.getPhones());
            con.commit();
        } catch (SQLException e) {
            rollback();
            throw new RuntimeException("Update beneficiary failed", e);
        } catch (RuntimeException e) {
            rollback();
            throw e;
        } finally {
            autoCommit();
        }
    }

    @Override
    public void delete(int id) {
        // لو المستفيد عنده مساعدات، الـ Foreign Key في الداتابيز هيمنع الحذف
        try {
            execute("DELETE FROM Beneficiary WHERE id = ?", id);
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new IllegalStateException(
                    "لا يمكن حذف المستفيد رقم " + id + " لأن له مساعدات مسجلة", e);
        } catch (SQLException e) {
            throw new RuntimeException("Delete beneficiary failed", e);
        }
    }

    @Override
    public Beneficiary findById(int id) {
        List<Beneficiary> list = query(SELECT + " WHERE id = ?", id);
        return list.isEmpty() ? null : list.get(0);
    }

    @Override
    public List<Beneficiary> findAll() {
        return query(SELECT + " ORDER BY id");
    }

    @Override
    public List<Beneficiary> searchByName(String keyword) {
        return query(SELECT + " WHERE name LIKE ? ORDER BY name", "%" + keyword + "%");
    }

    @Override
    public int count() {
        try (PreparedStatement ps = con.prepareStatement("SELECT COUNT(*) FROM Beneficiary");
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException e) {
            throw new RuntimeException("Count beneficiaries failed", e);
        }
    }

    // ---------- helpers ----------

    private List<Beneficiary> query(String sql, Object... params) {
        List<Beneficiary> list = new ArrayList<>();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                ps.setObject(i + 1, params[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Beneficiary b = new Beneficiary();
                    b.setId(rs.getInt("id"));
                    b.setName(rs.getString("name"));
                    b.setCasteType(rs.getString("casteType"));
                    b.setCity(rs.getString("city"));
                    b.setStreet(rs.getString("street"));
                    b.setReport(rs.getString("report"));
                    list.add(b);
                }
            }
            for (Beneficiary b : list) {
                b.setPhones(loadPhones(b.getId()));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Load beneficiaries failed", e);
        }
        return list;
    }

    private List<String> loadPhones(int id) throws SQLException {
        List<String> phones = new ArrayList<>();
        try (PreparedStatement ps = con.prepareStatement(
                "SELECT phone FROM Beneficiary_Phone WHERE beneficiaryId = ? ORDER BY phone")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    phones.add(rs.getString("phone"));
                }
            }
        }
        return phones;
    }

    private void savePhones(int id, List<String> phones) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(
                "INSERT INTO Beneficiary_Phone (beneficiaryId, phone) VALUES (?, ?)")) {
            for (String phone : new LinkedHashSet<>(phones)) {
                if (phone != null && !phone.isBlank()) {
                    ps.setInt(1, id);
                    ps.setString(2, phone.trim());
                    ps.executeUpdate();
                }
            }
        }
    }

    private void fill(PreparedStatement ps, Beneficiary b) throws SQLException {
        ps.setString(1, b.getName());
        ps.setString(2, b.getCasteType());
        ps.setString(3, b.getCity());
        ps.setString(4, b.getStreet());
        ps.setString(5, b.getReport());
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
}