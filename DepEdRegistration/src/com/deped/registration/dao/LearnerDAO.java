package com.deped.registration.dao;

import com.deped.registration.model.Learner;
import com.deped.registration.util.DatabaseConfig;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class LearnerDAO {

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(
                DatabaseConfig.getConnectionUrl(),
                DatabaseConfig.getUser(),
                DatabaseConfig.getPassword());
    }

    // CREATE
    public int insert(Learner l) throws SQLException {
        String sql = """
            INSERT INTO learners (
                lrn, school_year_from, school_year_to, grade_level, track_strand,
                attended_elp, elp_specify,
                last_name, first_name, middle_name, extension_name,
                birthdate, age, sex, religion,
                is_ip, ip_specify, is_pwd, pwd_specify,
                house_no, sitio_street, barangay, municipality_city, province,
                father_last, father_first, father_middle, father_extension,
                mother_last, mother_first, mother_middle, mother_extension,
                guardian_last, guardian_first, guardian_middle, guardian_extension,
                contact_number
            ) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)
        """;
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            setParams(ps, l);
            ps.executeUpdate();
            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) return rs.getInt(1);
        }
        return -1;
    }

    // READ ALL
    public List<Learner> findAll() throws SQLException {
        List<Learner> list = new ArrayList<>();
        String sql = "SELECT * FROM learners ORDER BY last_name, first_name";
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    // READ BY ID
    public Learner findById(int id) throws SQLException {
        String sql = "SELECT * FROM learners WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapRow(rs);
        }
        return null;
    }

    // SEARCH
    public List<Learner> search(String keyword, String gradeLevel, String schoolYear) throws SQLException {
        List<Learner> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT * FROM learners WHERE 1=1");

        List<Object> params = new ArrayList<>();

        if (keyword != null && !keyword.isBlank()) {
            sql.append(" AND (last_name LIKE ? OR first_name LIKE ? OR middle_name LIKE ? OR lrn LIKE ?)");
            String k = "%" + keyword.trim() + "%";
            params.add(k); params.add(k); params.add(k); params.add(k);
        }
        if (gradeLevel != null && !gradeLevel.equals("All")) {
            sql.append(" AND grade_level = ?");
            params.add(gradeLevel);
        }
        if (schoolYear != null && !schoolYear.isBlank()) {
            sql.append(" AND school_year_from = ?");
            params.add(schoolYear);
        }
        sql.append(" ORDER BY last_name, first_name");

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++)
                ps.setObject(i + 1, params.get(i));
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    // UPDATE
    public void update(Learner l) throws SQLException {
        String sql = """
            UPDATE learners SET
                lrn=?, school_year_from=?, school_year_to=?, grade_level=?, track_strand=?,
                attended_elp=?, elp_specify=?,
                last_name=?, first_name=?, middle_name=?, extension_name=?,
                birthdate=?, age=?, sex=?, religion=?,
                is_ip=?, ip_specify=?, is_pwd=?, pwd_specify=?,
                house_no=?, sitio_street=?, barangay=?, municipality_city=?, province=?,
                father_last=?, father_first=?, father_middle=?, father_extension=?,
                mother_last=?, mother_first=?, mother_middle=?, mother_extension=?,
                guardian_last=?, guardian_first=?, guardian_middle=?, guardian_extension=?,
                contact_number=?
            WHERE id=?
        """;
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            setParams(ps, l);
            ps.setInt(38, l.getId());
            ps.executeUpdate();
        }
    }

    // DELETE
    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM learners WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    // COUNT
    public int count() throws SQLException {
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM learners")) {
            if (rs.next()) return rs.getInt(1);
        }
        return 0;
    }

    // Recent registrations
    public List<Learner> findRecent(int limit) throws SQLException {
        List<Learner> list = new ArrayList<>();
        String sql = "SELECT * FROM learners ORDER BY date_registered DESC LIMIT ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, limit);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    private void setParams(PreparedStatement ps, Learner l) throws SQLException {
        ps.setString(1, l.getLrn());
        ps.setString(2, l.getSchoolYearFrom());
        ps.setString(3, l.getSchoolYearTo());
        ps.setString(4, l.getGradeLevel());
        ps.setString(5, l.getTrackStrand());
        ps.setBoolean(6, l.isAttendedElp());
        ps.setString(7, l.getElpSpecify());
        ps.setString(8, l.getLastName());
        ps.setString(9, l.getFirstName());
        ps.setString(10, l.getMiddleName());
        ps.setString(11, l.getExtensionName());
        ps.setDate(12, l.getBirthdate());
        ps.setInt(13, l.getAge());
        ps.setString(14, l.getSex());
        ps.setString(15, l.getReligion());
        ps.setBoolean(16, l.isIp());
        ps.setString(17, l.getIpSpecify());
        ps.setBoolean(18, l.isPwd());
        ps.setString(19, l.getPwdSpecify());
        ps.setString(20, l.getHouseNo());
        ps.setString(21, l.getSitioStreet());
        ps.setString(22, l.getBarangay());
        ps.setString(23, l.getMunicipalityCity());
        ps.setString(24, l.getProvince());
        ps.setString(25, l.getFatherLast());
        ps.setString(26, l.getFatherFirst());
        ps.setString(27, l.getFatherMiddle());
        ps.setString(28, l.getFatherExtension());
        ps.setString(29, l.getMotherLast());
        ps.setString(30, l.getMotherFirst());
        ps.setString(31, l.getMotherMiddle());
        ps.setString(32, l.getMotherExtension());
        ps.setString(33, l.getGuardianLast());
        ps.setString(34, l.getGuardianFirst());
        ps.setString(35, l.getGuardianMiddle());
        ps.setString(36, l.getGuardianExtension());
        ps.setString(37, l.getContactNumber());
    }

    private Learner mapRow(ResultSet rs) throws SQLException {
        Learner l = new Learner();
        l.setId(rs.getInt("id"));
        l.setLrn(rs.getString("lrn"));
        l.setSchoolYearFrom(rs.getString("school_year_from"));
        l.setSchoolYearTo(rs.getString("school_year_to"));
        l.setGradeLevel(rs.getString("grade_level"));
        l.setTrackStrand(rs.getString("track_strand"));
        l.setAttendedElp(rs.getBoolean("attended_elp"));
        l.setElpSpecify(rs.getString("elp_specify"));
        l.setLastName(rs.getString("last_name"));
        l.setFirstName(rs.getString("first_name"));
        l.setMiddleName(rs.getString("middle_name"));
        l.setExtensionName(rs.getString("extension_name"));
        l.setBirthdate(rs.getDate("birthdate"));
        l.setAge(rs.getInt("age"));
        l.setSex(rs.getString("sex"));
        l.setReligion(rs.getString("religion"));
        l.setIp(rs.getBoolean("is_ip"));
        l.setIpSpecify(rs.getString("ip_specify"));
        l.setPwd(rs.getBoolean("is_pwd"));
        l.setPwdSpecify(rs.getString("pwd_specify"));
        l.setHouseNo(rs.getString("house_no"));
        l.setSitioStreet(rs.getString("sitio_street"));
        l.setBarangay(rs.getString("barangay"));
        l.setMunicipalityCity(rs.getString("municipality_city"));
        l.setProvince(rs.getString("province"));
        l.setFatherLast(rs.getString("father_last"));
        l.setFatherFirst(rs.getString("father_first"));
        l.setFatherMiddle(rs.getString("father_middle"));
        l.setFatherExtension(rs.getString("father_extension"));
        l.setMotherLast(rs.getString("mother_last"));
        l.setMotherFirst(rs.getString("mother_first"));
        l.setMotherMiddle(rs.getString("mother_middle"));
        l.setMotherExtension(rs.getString("mother_extension"));
        l.setGuardianLast(rs.getString("guardian_last"));
        l.setGuardianFirst(rs.getString("guardian_first"));
        l.setGuardianMiddle(rs.getString("guardian_middle"));
        l.setGuardianExtension(rs.getString("guardian_extension"));
        l.setContactNumber(rs.getString("contact_number"));
        Timestamp ts = rs.getTimestamp("date_registered");
        if (ts != null) l.setDateRegistered(ts.toLocalDateTime());
        Timestamp tu = rs.getTimestamp("date_updated");
        if (tu != null) l.setDateUpdated(tu.toLocalDateTime());
        return l;
    }
}
