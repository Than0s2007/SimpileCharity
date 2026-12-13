package com.charity.dao.Implementations;

import com.charity.dao.Interfaces.IAidDAO;
import com.charity.database.DBConnection;
import com.charity.model.Aid;
import com.charity.model.Aid.AidType;
import com.charity.model.Aid.DonationLink;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;

public class AidDAO implements IAidDAO {

    private static final String SELECT =
            "SELECT id, `type`, amount, description, `date` FROM Aid";

    private Connection con() {
        return DBConnection.getConnection();
    }

    @Override
    public int insert(Aid aid) {
        aid.validateDonationLinksTotal();

        String sql = "INSERT INTO Aid (`type`, amount, description, `date`) VALUES (?, ?, ?, ?)";
        try {
            con().setAutoCommit(false);
            int id;
            try (PreparedStatement ps = con().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                fill(ps, aid);
                ps.executeUpdate();
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    rs.next();
                    id = rs.getInt(1);
                }
            }
            saveBeneficiaries(id, aid.getBeneficiaryIds());
            saveLinks(id, aid.getDonationLinks());
            con().commit();
            aid.setId(id);
            return id;
        } catch (SQLException e) {
            rollback();
            throw new RuntimeException("Insert aid failed", e);
        } catch (RuntimeException e) {
            rollback();
            throw e;
        } finally {
            autoCommit();
        }
    }

    @Override
    public void update(Aid aid) {
        aid.validateDonationLinksTotal();

        String sql = "UPDATE Aid SET `type` = ?, amount = ?, description = ?, `date` = ? WHERE id = ?";
        try {
            con().setAutoCommit(false);
            try (PreparedStatement ps = con().prepareStatement(sql)) {
                fill(ps, aid);
                ps.setInt(5, aid.getId());
                ps.executeUpdate();
            }
            execute("DELETE FROM Aid_Beneficiary WHERE aidId = ?", aid.getId());
            execute("DELETE FROM Aid_Donation WHERE aidId = ?", aid.getId());
            saveBeneficiaries(aid.getId(), aid.getBeneficiaryIds());
            saveLinks(aid.getId(), aid.getDonationLinks());
            con().commit();
        } catch (SQLException e) {
            rollback();
            throw new RuntimeException("Update aid failed", e);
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
            execute("DELETE FROM Aid WHERE id = ?", id);
        } catch (SQLException e) {
            throw new RuntimeException("Delete aid failed", e);
        }
    }

    @Override
    public Aid findById(int id) {
        List<Aid> list = query(SELECT + " WHERE id = ?", id);
        return list.isEmpty() ? null : list.get(0);
    }

    @Override
    public List<Aid> findAll() {
        return query(SELECT + " ORDER BY `date` DESC, id DESC");
    }

    @Override
    public List<Aid> findByBeneficiaryId(int beneficiaryId) {
        return query("SELECT a.id, a.`type`, a.amount, a.description, a.`date` "
                + "FROM Aid a JOIN Aid_Beneficiary ab ON ab.aidId = a.id "
                + "WHERE ab.beneficiaryId = ? ORDER BY a.id DESC", beneficiaryId);
    }

    @Override
    public int count() {
        try (PreparedStatement ps = con().prepareStatement("SELECT COUNT(*) FROM Aid");
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException e) {
            throw new RuntimeException("Count aids failed", e);
        }
    }

    // ---------- helpers ----------

    private void saveBeneficiaries(int aidId, List<Integer> ids) throws SQLException {
        try (PreparedStatement ps = con().prepareStatement(
                "INSERT INTO Aid_Beneficiary (aidId, beneficiaryId) VALUES (?, ?)")) {
            for (Integer beneficiaryId : new LinkedHashSet<>(ids)) {
                ps.setInt(1, aidId);
                ps.setInt(2, beneficiaryId);
                ps.executeUpdate();
            }
        }
    }

    private void saveLinks(int aidId, List<DonationLink> links) throws SQLException {
        try (PreparedStatement ps = con().prepareStatement(
                "INSERT INTO Aid_Donation (aidId, donationId, usedAmount) VALUES (?, ?, ?)")) {
            for (DonationLink link : links) {
                checkRemaining(link.getDonationId(), link.getUsedAmount());
                ps.setInt(1, aidId);
                ps.setInt(2, link.getDonationId());
                ps.setBigDecimal(3, link.getUsedAmount());
                ps.executeUpdate();
            }
        }
    }

    /** المبلغ المستخدم من أي تبرع مينفعش يزيد عن المتبقي منه. */
    private void checkRemaining(int donationId, BigDecimal used) throws SQLException {
        if (used == null) {
            return;
        }

        String sql = "SELECT d.amount - COALESCE(("
                + "SELECT SUM(usedAmount) FROM Aid_Donation WHERE donationId = d.id), 0) "
                + "FROM Donation d WHERE d.id = ? FOR UPDATE";

        try (PreparedStatement ps = con().prepareStatement(sql)) {
            ps.setInt(1, donationId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new IllegalArgumentException("Donation " + donationId + " does not exist");
                }
                BigDecimal remaining = rs.getBigDecimal(1); // null لو التبرع عيني
                if (used.signum() <= 0 || remaining == null || used.compareTo(remaining) > 0) {
                    throw new IllegalArgumentException(
                            "Invalid used amount for donation " + donationId);
                }
            }
        }
    }

    private List<Aid> query(String sql, Object... params) {
        List<Aid> list = new ArrayList<>();
        try (PreparedStatement ps = con().prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                ps.setObject(i + 1, params[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Aid aid = new Aid();
                    aid.setAmount(rs.getBigDecimal("amount"));
                    aid.setType(AidType.valueOf(rs.getString("type")));
                    aid.setDescription(rs.getString("description"));

                    Date date = rs.getDate("date");
                    aid.setDate(date == null ? null : date.toLocalDate());

                    aid.setId(rs.getInt("id"));
                    list.add(aid);
                }
            }
            for (Aid aid : list) {
                aid.setBeneficiaryIds(readBeneficiaryIds(aid.getId()));
                aid.setDonationLinks(readDonationLinks(aid.getId()));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Load aids failed", e);
        }
        return list;
    }

    private List<Integer> readBeneficiaryIds(int aidId) throws SQLException {
        List<Integer> ids = new ArrayList<>();
        try (PreparedStatement ps = con().prepareStatement(
                "SELECT beneficiaryId FROM Aid_Beneficiary WHERE aidId = ? ORDER BY beneficiaryId")) {
            ps.setInt(1, aidId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ids.add(rs.getInt(1));
                }
            }
        }
        return ids;
    }

    private List<DonationLink> readDonationLinks(int aidId) throws SQLException {
        List<DonationLink> links = new ArrayList<>();
        try (PreparedStatement ps = con().prepareStatement(
                "SELECT donationId, usedAmount FROM Aid_Donation WHERE aidId = ? ORDER BY donationId")) {
            ps.setInt(1, aidId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    links.add(new DonationLink(rs.getInt("donationId"), rs.getBigDecimal("usedAmount")));
                }
            }
        }
        return links;
    }

    private void fill(PreparedStatement ps, Aid aid) throws SQLException {
        ps.setString(1, aid.getType().name());
        ps.setBigDecimal(2, aid.getAmount());
        ps.setString(3, aid.getDescription());
        ps.setDate(4, Date.valueOf(aid.getDate() == null ? LocalDate.now() : aid.getDate()));
    }

    private void execute(String sql, int id) throws SQLException {
        try (PreparedStatement ps = con().prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    private void rollback() {
        try { con().rollback(); } catch (SQLException ignored) { }
    }

    private void autoCommit() {
        try { con().setAutoCommit(true); } catch (SQLException ignored) { }
    }
}