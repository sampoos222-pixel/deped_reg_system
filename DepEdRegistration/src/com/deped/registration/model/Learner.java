package com.deped.registration.model;

import java.sql.Date;
import java.time.LocalDateTime;

public class Learner {
    private int id;
    private String lrn;
    private String schoolYearFrom;
    private String schoolYearTo;
    private String gradeLevel;
    private String trackStrand;
    private boolean attendedElp;
    private String elpSpecify;

    // Personal Info
    private String lastName;
    private String firstName;
    private String middleName;
    private String extensionName;
    private Date birthdate;
    private int age;
    private String sex;
    private String religion;

    // Indigenous / PWD
    private boolean isIp;
    private String ipSpecify;
    private boolean isPwd;
    private String pwdSpecify;

    // Address
    private String houseNo;
    private String sitioStreet;
    private String barangay;
    private String municipalityCity;
    private String province;

    // Parents
    private String fatherLast, fatherFirst, fatherMiddle, fatherExtension;
    private String motherLast, motherFirst, motherMiddle, motherExtension;
    private String guardianLast, guardianFirst, guardianMiddle, guardianExtension;
    private String contactNumber;

    private LocalDateTime dateRegistered;
    private LocalDateTime dateUpdated;

    public Learner() {}

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getLrn() { return lrn; }
    public void setLrn(String lrn) { this.lrn = lrn; }

    public String getSchoolYearFrom() { return schoolYearFrom; }
    public void setSchoolYearFrom(String schoolYearFrom) { this.schoolYearFrom = schoolYearFrom; }

    public String getSchoolYearTo() { return schoolYearTo; }
    public void setSchoolYearTo(String schoolYearTo) { this.schoolYearTo = schoolYearTo; }

    public String getGradeLevel() { return gradeLevel; }
    public void setGradeLevel(String gradeLevel) { this.gradeLevel = gradeLevel; }

    public String getTrackStrand() { return trackStrand; }
    public void setTrackStrand(String trackStrand) { this.trackStrand = trackStrand; }

    public boolean isAttendedElp() { return attendedElp; }
    public void setAttendedElp(boolean attendedElp) { this.attendedElp = attendedElp; }

    public String getElpSpecify() { return elpSpecify; }
    public void setElpSpecify(String elpSpecify) { this.elpSpecify = elpSpecify; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getMiddleName() { return middleName; }
    public void setMiddleName(String middleName) { this.middleName = middleName; }

    public String getExtensionName() { return extensionName; }
    public void setExtensionName(String extensionName) { this.extensionName = extensionName; }

    public Date getBirthdate() { return birthdate; }
    public void setBirthdate(Date birthdate) { this.birthdate = birthdate; }

    public int getAge() { return age; }
    public void setAge(int age) { this.age = age; }

    public String getSex() { return sex; }
    public void setSex(String sex) { this.sex = sex; }

    public String getReligion() { return religion; }
    public void setReligion(String religion) { this.religion = religion; }

    public boolean isIp() { return isIp; }
    public void setIp(boolean ip) { isIp = ip; }

    public String getIpSpecify() { return ipSpecify; }
    public void setIpSpecify(String ipSpecify) { this.ipSpecify = ipSpecify; }

    public boolean isPwd() { return isPwd; }
    public void setPwd(boolean pwd) { isPwd = pwd; }

    public String getPwdSpecify() { return pwdSpecify; }
    public void setPwdSpecify(String pwdSpecify) { this.pwdSpecify = pwdSpecify; }

    public String getHouseNo() { return houseNo; }
    public void setHouseNo(String houseNo) { this.houseNo = houseNo; }

    public String getSitioStreet() { return sitioStreet; }
    public void setSitioStreet(String sitioStreet) { this.sitioStreet = sitioStreet; }

    public String getBarangay() { return barangay; }
    public void setBarangay(String barangay) { this.barangay = barangay; }

    public String getMunicipalityCity() { return municipalityCity; }
    public void setMunicipalityCity(String municipalityCity) { this.municipalityCity = municipalityCity; }

    public String getProvince() { return province; }
    public void setProvince(String province) { this.province = province; }

    public String getFatherLast() { return fatherLast; }
    public void setFatherLast(String v) { this.fatherLast = v; }
    public String getFatherFirst() { return fatherFirst; }
    public void setFatherFirst(String v) { this.fatherFirst = v; }
    public String getFatherMiddle() { return fatherMiddle; }
    public void setFatherMiddle(String v) { this.fatherMiddle = v; }
    public String getFatherExtension() { return fatherExtension; }
    public void setFatherExtension(String v) { this.fatherExtension = v; }

    public String getMotherLast() { return motherLast; }
    public void setMotherLast(String v) { this.motherLast = v; }
    public String getMotherFirst() { return motherFirst; }
    public void setMotherFirst(String v) { this.motherFirst = v; }
    public String getMotherMiddle() { return motherMiddle; }
    public void setMotherMiddle(String v) { this.motherMiddle = v; }
    public String getMotherExtension() { return motherExtension; }
    public void setMotherExtension(String v) { this.motherExtension = v; }

    public String getGuardianLast() { return guardianLast; }
    public void setGuardianLast(String v) { this.guardianLast = v; }
    public String getGuardianFirst() { return guardianFirst; }
    public void setGuardianFirst(String v) { this.guardianFirst = v; }
    public String getGuardianMiddle() { return guardianMiddle; }
    public void setGuardianMiddle(String v) { this.guardianMiddle = v; }
    public String getGuardianExtension() { return guardianExtension; }
    public void setGuardianExtension(String v) { this.guardianExtension = v; }

    public String getContactNumber() { return contactNumber; }
    public void setContactNumber(String contactNumber) { this.contactNumber = contactNumber; }

    public LocalDateTime getDateRegistered() { return dateRegistered; }
    public void setDateRegistered(LocalDateTime dateRegistered) { this.dateRegistered = dateRegistered; }

    public LocalDateTime getDateUpdated() { return dateUpdated; }
    public void setDateUpdated(LocalDateTime dateUpdated) { this.dateUpdated = dateUpdated; }

    public String getFullName() {
        String fn = (firstName != null ? firstName : "") + " "
                + (middleName != null && !middleName.isBlank() ? middleName + " " : "")
                + (lastName != null ? lastName : "");
        if (extensionName != null && !extensionName.isBlank()) fn += " " + extensionName;
        return fn.trim();
    }

    @Override
    public String toString() {
        return getFullName();
    }
}
