package com.deped.registration.ui;

import com.deped.registration.dao.LearnerDAO;
import com.deped.registration.model.Learner;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.Date;
import java.text.ParseException;
import java.text.SimpleDateFormat;

public class RegistrationDialog extends JDialog {

    private final LearnerDAO dao = new LearnerDAO();
    private Learner learner;
    private boolean saved = false;

    // Fields
    private JTextField tfLrn, tfSyFrom, tfSyTo, tfGradeLevel, tfTrackStrand;
    private JCheckBox cbElp;
    private JTextField tfElpSpecify;
    private JTextField tfLastName, tfFirstName, tfMiddleName, tfExtName;
    private JTextField tfBirthdate, tfAge, tfReligion;
    private JComboBox<String> cbSex;
    private JCheckBox cbIp, cbPwd;
    private JTextField tfIpSpecify, tfPwdSpecify;
    private JTextField tfHouseNo, tfSitioStreet, tfBarangay, tfMunCity, tfProvince;
    private JTextField tfFatherLast, tfFatherFirst, tfFatherMiddle, tfFatherExt;
    private JTextField tfMotherLast, tfMotherFirst, tfMotherMiddle, tfMotherExt;
    private JTextField tfGuardianLast, tfGuardianFirst, tfGuardianMiddle, tfGuardianExt;
    private JTextField tfContact;

    public RegistrationDialog(JFrame parent, Learner existing) {
        super(parent, existing == null ? "New Registration" : "Edit Registration", true);
        this.learner = existing == null ? new Learner() : existing;
        buildUI();
        if (existing != null) populate();
        pack();
        setMinimumSize(new Dimension(800, 700));
        setLocationRelativeTo(parent);
    }

    private void buildUI() {
        setLayout(new BorderLayout(5, 5));
        getContentPane().setBackground(new Color(245, 248, 255));

        // Header
        JPanel header = createHeader();
        add(header, BorderLayout.NORTH);

        // Tabbed content
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Arial", Font.BOLD, 11));
        tabs.addTab("📋 Basic Info", buildBasicInfoPanel());
        tabs.addTab("🏠 Address", buildAddressPanel());
        tabs.addTab("👨‍👩‍👧 Family", buildFamilyPanel());
        add(tabs, BorderLayout.CENTER);

        // Buttons
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 8));
        btnPanel.setBackground(new Color(245, 248, 255));
        JButton btnSave = new JButton("💾 Save");
        JButton btnCancel = new JButton("✖ Cancel");

        styleButton(btnSave, new Color(25, 100, 200), Color.WHITE);
        styleButton(btnCancel, new Color(180, 50, 50), Color.WHITE);

        btnSave.addActionListener(e -> save());
        btnCancel.addActionListener(e -> dispose());

        btnPanel.add(btnCancel);
        btnPanel.add(btnSave);
        add(btnPanel, BorderLayout.SOUTH);
    }

    private JPanel createHeader() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(new Color(20, 80, 170));
        p.setBorder(new EmptyBorder(10, 15, 10, 15));
        JLabel lbl = new JLabel(learner.getId() == 0 ? "New Learner Registration" : "Edit Learner Record");
        lbl.setFont(new Font("Arial", Font.BOLD, 15));
        lbl.setForeground(Color.WHITE);
        p.add(lbl, BorderLayout.CENTER);
        return p;
    }

    private JPanel buildBasicInfoPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));
        panel.setBackground(new Color(245, 248, 255));

        // Enrollment Info
        JPanel enroll = createSection("Enrollment Information");
        tfSyFrom = addField(enroll, "School Year From:", 4);
        tfSyTo = addField(enroll, "School Year To:", 4);
        tfGradeLevel = addField(enroll, "Grade Level to Enroll:", 20);
        tfTrackStrand = addField(enroll, "(For SHS) Track & Strand:", 30);
        tfLrn = addField(enroll, "Learner Reference No. (LRN):", 20);
        cbElp = new JCheckBox("Attended Early Learning Program (ELP)?");
        cbElp.setBackground(new Color(245, 248, 255));
        enroll.add(pad(cbElp));
        tfElpSpecify = addField(enroll, "If yes, specify ELP:", 40);
        panel.add(enroll);

        // Personal Info
        JPanel personal = createSection("Learner's Personal Information");
        tfLastName = addField(personal, "Last Name: *", 50);
        tfFirstName = addField(personal, "First Name: *", 50);
        tfMiddleName = addField(personal, "Middle Name:", 50);
        tfExtName = addField(personal, "Extension Name (Jr./Sr./etc.):", 10);
        tfBirthdate = addField(personal, "Birthdate (MM/DD/YYYY):", 10);
        tfAge = addField(personal, "Age:", 3);
        cbSex = new JComboBox<>(new String[]{"", "Male", "Female"});
        addCombo(personal, "Sex:", cbSex);
        tfReligion = addField(personal, "Religion:", 50);
        panel.add(personal);

        // IP / PWD
        JPanel ipPwd = createSection("Special Classifications");
        cbIp = new JCheckBox("Belonging to Indigenous Peoples (IP)/Indigenous Cultural Community?");
        cbIp.setBackground(new Color(245, 248, 255));
        ipPwd.add(pad(cbIp));
        tfIpSpecify = addField(ipPwd, "If yes, please specify:", 100);
        cbPwd = new JCheckBox("Person with Disability (PWD)?");
        cbPwd.setBackground(new Color(245, 248, 255));
        ipPwd.add(pad(cbPwd));
        tfPwdSpecify = addField(ipPwd, "If yes, please specify:", 100);
        panel.add(ipPwd);

        JScrollPane sp = new JScrollPane(panel);
        sp.getVerticalScrollBar().setUnitIncrement(16);
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.add(sp);
        return wrapper;
    }

    private JPanel buildAddressPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));
        panel.setBackground(new Color(245, 248, 255));

        JPanel addr = createSection("Current Address");
        tfHouseNo = addField(addr, "House No.:", 20);
        tfSitioStreet = addField(addr, "Sitio/Street:", 100);
        tfBarangay = addField(addr, "Barangay:", 100);
        tfMunCity = addField(addr, "Municipality/City:", 100);
        tfProvince = addField(addr, "Province:", 100);
        panel.add(addr);

        JScrollPane sp = new JScrollPane(panel);
        sp.getVerticalScrollBar().setUnitIncrement(16);
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.add(sp);
        return wrapper;
    }

    private JPanel buildFamilyPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));
        panel.setBackground(new Color(245, 248, 255));

        JPanel father = createSection("Father's Name");
        tfFatherLast = addField(father, "Last Name:", 50);
        tfFatherFirst = addField(father, "First Name:", 50);
        tfFatherMiddle = addField(father, "Middle Name:", 50);
        tfFatherExt = addField(father, "Extension Name:", 10);
        panel.add(father);

        JPanel mother = createSection("Mother's Maiden Name");
        tfMotherLast = addField(mother, "Last Name:", 50);
        tfMotherFirst = addField(mother, "First Name:", 50);
        tfMotherMiddle = addField(mother, "Middle Name:", 50);
        tfMotherExt = addField(mother, "Extension Name:", 10);
        panel.add(mother);

        JPanel guardian = createSection("Legal Guardian's Name");
        tfGuardianLast = addField(guardian, "Last Name:", 50);
        tfGuardianFirst = addField(guardian, "First Name:", 50);
        tfGuardianMiddle = addField(guardian, "Middle Name:", 50);
        tfGuardianExt = addField(guardian, "Extension Name:", 10);
        panel.add(guardian);

        JPanel contact = createSection("Contact Information");
        tfContact = addField(contact, "Contact Number:", 20);
        panel.add(contact);

        JScrollPane sp = new JScrollPane(panel);
        sp.getVerticalScrollBar().setUnitIncrement(16);
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.add(sp);
        return wrapper;
    }

    private JPanel createSection(String title) {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(
                new EmptyBorder(5, 0, 8, 0),
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(new Color(180, 200, 240), 1),
                        new EmptyBorder(8, 10, 10, 10))));

        JLabel lbl = new JLabel("  " + title);
        lbl.setFont(new Font("Arial", Font.BOLD, 10));
        lbl.setForeground(Color.WHITE);
        lbl.setOpaque(true);
        lbl.setBackground(new Color(20, 80, 170));
        lbl.setBorder(new EmptyBorder(4, 5, 4, 5));
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(lbl);
        p.add(Box.createVerticalStrut(6));
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));
        return p;
    }

    private JTextField addField(JPanel parent, String label, int cols) {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 3));
        row.setOpaque(false);
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Arial", Font.PLAIN, 10));
        lbl.setPreferredSize(new Dimension(200, 20));
        JTextField tf = new JTextField(cols);
        tf.setFont(new Font("Arial", Font.PLAIN, 10));
        tf.setPreferredSize(new Dimension(Math.max(cols * 7 + 10, 100), 22));
        row.add(lbl);
        row.add(tf);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        parent.add(row);
        return tf;
    }

    private void addCombo(JPanel parent, String label, JComboBox<?> cb) {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 3));
        row.setOpaque(false);
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Arial", Font.PLAIN, 10));
        lbl.setPreferredSize(new Dimension(200, 20));
        cb.setFont(new Font("Arial", Font.PLAIN, 10));
        row.add(lbl);
        row.add(cb);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        parent.add(row);
    }

    private JPanel pad(JComponent c) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 2));
        p.setOpaque(false);
        JLabel spacer = new JLabel();
        spacer.setPreferredSize(new Dimension(200, 1));
        p.add(spacer);
        p.add(c);
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        return p;
    }

    private void styleButton(JButton btn, Color bg, Color fg) {
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFont(new Font("Arial", Font.BOLD, 11));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(120, 32));
    }

    private void populate() {
        tfLrn.setText(s(learner.getLrn()));
        tfSyFrom.setText(s(learner.getSchoolYearFrom()));
        tfSyTo.setText(s(learner.getSchoolYearTo()));
        tfGradeLevel.setText(s(learner.getGradeLevel()));
        tfTrackStrand.setText(s(learner.getTrackStrand()));
        cbElp.setSelected(learner.isAttendedElp());
        tfElpSpecify.setText(s(learner.getElpSpecify()));
        tfLastName.setText(s(learner.getLastName()));
        tfFirstName.setText(s(learner.getFirstName()));
        tfMiddleName.setText(s(learner.getMiddleName()));
        tfExtName.setText(s(learner.getExtensionName()));
        if (learner.getBirthdate() != null)
            tfBirthdate.setText(new SimpleDateFormat("MM/dd/yyyy").format(learner.getBirthdate()));
        if (learner.getAge() > 0) tfAge.setText(String.valueOf(learner.getAge()));
        cbSex.setSelectedItem(s(learner.getSex()));
        tfReligion.setText(s(learner.getReligion()));
        cbIp.setSelected(learner.isIp());
        tfIpSpecify.setText(s(learner.getIpSpecify()));
        cbPwd.setSelected(learner.isPwd());
        tfPwdSpecify.setText(s(learner.getPwdSpecify()));
        tfHouseNo.setText(s(learner.getHouseNo()));
        tfSitioStreet.setText(s(learner.getSitioStreet()));
        tfBarangay.setText(s(learner.getBarangay()));
        tfMunCity.setText(s(learner.getMunicipalityCity()));
        tfProvince.setText(s(learner.getProvince()));
        tfFatherLast.setText(s(learner.getFatherLast()));
        tfFatherFirst.setText(s(learner.getFatherFirst()));
        tfFatherMiddle.setText(s(learner.getFatherMiddle()));
        tfFatherExt.setText(s(learner.getFatherExtension()));
        tfMotherLast.setText(s(learner.getMotherLast()));
        tfMotherFirst.setText(s(learner.getMotherFirst()));
        tfMotherMiddle.setText(s(learner.getMotherMiddle()));
        tfMotherExt.setText(s(learner.getMotherExtension()));
        tfGuardianLast.setText(s(learner.getGuardianLast()));
        tfGuardianFirst.setText(s(learner.getGuardianFirst()));
        tfGuardianMiddle.setText(s(learner.getGuardianMiddle()));
        tfGuardianExt.setText(s(learner.getGuardianExtension()));
        tfContact.setText(s(learner.getContactNumber()));
    }

    private void save() {
        // Validate required
        if (tfLastName.getText().trim().isEmpty() || tfFirstName.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Last Name and First Name are required.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        learner.setLrn(tfLrn.getText().trim());
        learner.setSchoolYearFrom(tfSyFrom.getText().trim());
        learner.setSchoolYearTo(tfSyTo.getText().trim());
        learner.setGradeLevel(tfGradeLevel.getText().trim());
        learner.setTrackStrand(tfTrackStrand.getText().trim());
        learner.setAttendedElp(cbElp.isSelected());
        learner.setElpSpecify(tfElpSpecify.getText().trim());
        learner.setLastName(tfLastName.getText().trim().toUpperCase());
        learner.setFirstName(tfFirstName.getText().trim().toUpperCase());
        learner.setMiddleName(tfMiddleName.getText().trim().toUpperCase());
        learner.setExtensionName(tfExtName.getText().trim().toUpperCase());

        // Parse birthdate
        String bdStr = tfBirthdate.getText().trim();
        if (!bdStr.isEmpty()) {
            try {
                learner.setBirthdate(new Date(new SimpleDateFormat("MM/dd/yyyy").parse(bdStr).getTime()));
            } catch (ParseException e) {
                JOptionPane.showMessageDialog(this, "Invalid birthdate format. Use MM/DD/YYYY.", "Error", JOptionPane.WARNING_MESSAGE);
                return;
            }
        }
        try {
            if (!tfAge.getText().trim().isEmpty())
                learner.setAge(Integer.parseInt(tfAge.getText().trim()));
        } catch (NumberFormatException ignored) {}

        learner.setSex(cbSex.getSelectedItem() != null ? cbSex.getSelectedItem().toString() : "");
        learner.setReligion(tfReligion.getText().trim());
        learner.setIp(cbIp.isSelected());
        learner.setIpSpecify(tfIpSpecify.getText().trim());
        learner.setPwd(cbPwd.isSelected());
        learner.setPwdSpecify(tfPwdSpecify.getText().trim());
        learner.setHouseNo(tfHouseNo.getText().trim());
        learner.setSitioStreet(tfSitioStreet.getText().trim());
        learner.setBarangay(tfBarangay.getText().trim());
        learner.setMunicipalityCity(tfMunCity.getText().trim());
        learner.setProvince(tfProvince.getText().trim());
        learner.setFatherLast(tfFatherLast.getText().trim().toUpperCase());
        learner.setFatherFirst(tfFatherFirst.getText().trim().toUpperCase());
        learner.setFatherMiddle(tfFatherMiddle.getText().trim().toUpperCase());
        learner.setFatherExtension(tfFatherExt.getText().trim());
        learner.setMotherLast(tfMotherLast.getText().trim().toUpperCase());
        learner.setMotherFirst(tfMotherFirst.getText().trim().toUpperCase());
        learner.setMotherMiddle(tfMotherMiddle.getText().trim().toUpperCase());
        learner.setMotherExtension(tfMotherExt.getText().trim());
        learner.setGuardianLast(tfGuardianLast.getText().trim().toUpperCase());
        learner.setGuardianFirst(tfGuardianFirst.getText().trim().toUpperCase());
        learner.setGuardianMiddle(tfGuardianMiddle.getText().trim().toUpperCase());
        learner.setGuardianExtension(tfGuardianExt.getText().trim());
        learner.setContactNumber(tfContact.getText().trim());

        try {
            if (learner.getId() == 0) {
                dao.insert(learner);
            } else {
                dao.update(learner);
            }
            saved = true;
            JOptionPane.showMessageDialog(this, "Record saved successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            dispose();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error saving: " + e.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public boolean isSaved() { return saved; }
    public Learner getLearner() { return learner; }
    private String s(String v) { return v != null ? v : ""; }
}
