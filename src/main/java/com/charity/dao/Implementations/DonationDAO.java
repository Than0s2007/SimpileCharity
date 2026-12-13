package com.charity.dao.Implementations;

import com.charity.dao.Interfaces.IDonationDAO;
import com.charity.database.DBConnection;
import com.charity.model.Donation;
import com.charity.model.Donation.DonationType;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class DonationDAO implements IDonationDAO {

    private static final String SELECT =
            "SELECT d.id, d.`type`, d.amount, d.description, d.paymentMethod, "
            + "d.`date`, d.donorId, d.volunteerId, "
            + "don.name AS donorName, vol.name AS volunteerName "
            + "FROM Donation d "
            + "JOIN Donor don ON don.id = d.donorId "
            + "LEFT JOIN Volunteer vol ON vol.id = d.volunteerId";

    private final Connection con = DBConnection.getConnection();

    @Override
    public int insert(Donation d) {
        String sql = "INSERT INTO Donation (`type`, amount, description, paymentMethod, "
                + "`date`, donorId, volunteerId) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bind(ps, d);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                rs.next();
                d.setid(rs.getInt(1));
            }
            return d.getid();
        } catch (SQLException e) {
            throw new RuntimeException("تعذر إضافة التبرع", e);
        }
    }

    @Override
    public void update(Donation d) {
        checkUsedAmount(d);

        String sql = "UPDATE Donation SET `type` = ?, amount = ?, description = ?, "
                + "paymentMethod = ?, `date` = ?, donorId = ?, volunteerId = ? WHERE id = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            bind(ps, d);
            ps.setInt(8, d.getid());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("تعذر تحديث التبرع", e);
        }
    }

    @Override
    public void delete(int id) {
        if (intValue("SELECT COUNT(*) FROM Aid_Donation WHERE donationId = ?", id) > 0) {
            throw new IllegalStateException(
                    "لا يمكن حذف التبرع رقم " + id + " لأنه مرتبط بمساعدة");
        }
        try (PreparedStatement ps = prepare("DELETE FROM Donation WHERE id = ?", id)) {
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("تعذر حذف التبرع", e);
        }
    }

    @Override
    public Donation findById(int id) {
        List<Donation> list = query(SELECT + " WHERE d.id = ?", id);
        return list.isEmpty() ? null : list.get(0);
    }

    @Override
    public List<Donation> findAll() {
        return query(SELECT + " ORDER BY d.`date` DESC, d.id DESC");
    }

    @Override
    public List<Donation> searchByDonorName(String keyword) {
        return query(SELECT + " WHERE don.name LIKE ? ORDER BY d.id DESC", "%" + keyword + "%");
    }

    @Override
    public List<Donation> findByDonorId(int donorId) {
        return query(SELECT + " WHERE d.donorId = ? ORDER BY d.id DESC", donorId);
    }

    @Override
    public List<Donation> findAvailableForAid() {
        return query(SELECT
                + " LEFT JOIN ("
                + "   SELECT donationId, SUM(usedAmount) AS used "
                + "   FROM Aid_Donation GROUP BY donationId"
                + ") u ON u.donationId = d.id "
                + "WHERE d.`type` = 'FINANCIAL' "
                + "AND d.amount > COALESCE(u.used, 0) "
                + "ORDER BY d.id");
    }

    @Override
    public BigDecimal getRemainingAmount(int donationId) {
        String sql = "SELECT d.`type`, "
                + "d.amount - COALESCE(("
                + "  SELECT SUM(a.usedAmount) FROM Aid_Donation a WHERE a.donationId = d.id"
                + "), 0) AS remaining "
                + "FROM Donation d WHERE d.id = ?";
        try (PreparedStatement ps = prepare(sql, donationId);
             ResultSet rs = ps.executeQuery()) {
            if (!rs.next()) {
                throw new IllegalArgumentException("لا يوجد تبرع بالرقم " + donationId);
            }
            return DonationType.FINANCIAL.name().equals(rs.getString("type"))
                    ? rs.getBigDecimal("remaining")
                    : null;
        } catch (SQLException e) {
            throw new RuntimeException("Get remaining amount failed", e);
        }
    }

    @Override
    public BigDecimal sumFinancial() {
        return decimal("SELECT COALESCE(SUM(amount), 0) FROM Donation WHERE `type` = 'FINANCIAL'");
    }

    @Override
    public int count() {
        return intValue("SELECT COUNT(*) FROM Donation");
    }

    // ---------- helpers ----------

    private List<Donation> query(String sql, Object... params) {
        List<Donation> list = new ArrayList<>();
        try (PreparedStatement ps = prepare(sql, params);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Donation d = new Donation();
                d.setid(rs.getInt("id"));
                d.settype(DonationType.valueOf(rs.getString("type")));
                d.setamount(rs.getBigDecimal("amount"));
                d.setdescription(rs.getString("description"));
                d.setpaymentMethod(rs.getString("paymentMethod"));

                Date date = rs.getDate("date");
                d.setdate(date == null ? null : date.toLocalDate());

                d.setdonorId(rs.getInt("donorId"));

                int volunteerId = rs.getInt("volunteerId");
                d.setvolunteerId(rs.wasNull() ? null : volunteerId);

                d.setdonorName(rs.getString("donorName"));
                d.setvolunteerName(rs.getString("volunteerName"));
                list.add(d);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Load donations failed", e);
        }
        return list;
    }

    private void bind(PreparedStatement ps, Donation d) throws SQLException {
        ps.setString(1, d.gettype().name());
        ps.setBigDecimal(2, d.getamount());
        ps.setString(3, d.getdescription());
        ps.setString(4, d.getpaymentMethod());
        ps.setDate(5, Date.valueOf(d.getdate() == null ? LocalDate.now() : d.getdate()));
        ps.setInt(6, d.getdonorId());
        ps.setObject(7, d.getvolunteerID());
    }

    /** لو التبرع مستخدم في مساعدة، مينفعش نقلل مبلغه عن المستخدم أو نغيّر نوعه. */
    private void checkUsedAmount(Donation d) {
        BigDecimal used = decimal(
                "SELECT COALESCE(SUM(usedAmount), 0) FROM Aid_Donation WHERE donationId = ?",
                d.getid());

        if (used.signum() > 0
                && (d.gettype() != DonationType.FINANCIAL
                    || d.getamount() == null
                    || d.getamount().compareTo(used) < 0)) {
            throw new IllegalArgumentException(
                    "التبرع مستخدم في مساعدة: لازم يفضل مالي ومبلغه لا يقل عن " + used);
        }
    }

    private int intValue(String sql, Object... params) {
        try (PreparedStatement ps = prepare(sql, params);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException e) {
            throw new RuntimeException("Query failed", e);
        }
    }

    private BigDecimal decimal(String sql, Object... params) {
        try (PreparedStatement ps = prepare(sql, params);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getBigDecimal(1) : BigDecimal.ZERO;
        } catch (SQLException e) {
            throw new RuntimeException("Query failed", e);
        }
    }

    private PreparedStatement prepare(String sql, Object... params) throws SQLException {
        PreparedStatement ps = con.prepareStatement(sql);
        for (int i = 0; i < params.length; i++) {
            ps.setObject(i + 1, params[i]);
        }
        return ps;
    }
}