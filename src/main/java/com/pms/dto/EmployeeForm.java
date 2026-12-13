package com.pms.dto;

import com.pms.domain.EducationLevel;
import com.pms.domain.Gender;
import com.pms.domain.MaritalStatus;
import com.pms.validation.TcKimlikNo;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Personel ekleme/düzenleme formu. Entity doğrudan forma bağlanmaz; böylece kullanıcı
 * formdan değiştirmemesi gereken alanları (ör. durum, sicil no) değiştiremez.
 * Departman, görev ve maaş sadece yeni kayıtta kullanılır; sonraki değişiklikler
 * görev geçmişi tutulabilmesi için "Görev Değişikliği" formu ile yapılır.
 */
public class EmployeeForm {

    private static final String PHONE_REGEX = "^$|^[0-9+()\\s-]{10,20}$";

    @Schema(hidden = true)
    private Long id;

    @NotBlank(message = "Ad zorunludur")
    @Size(max = 50, message = "Ad en fazla 50 karakter olabilir")
    @Schema(example = "Derya")
    private String firstName;

    @NotBlank(message = "Soyad zorunludur")
    @Size(max = 50, message = "Soyad en fazla 50 karakter olabilir")
    @Schema(example = "Yalçın")
    private String lastName;

    @NotBlank(message = "T.C. Kimlik No zorunludur")
    @TcKimlikNo
    @Schema(example = "10000000146")
    private String nationalId;

    @NotNull(message = "Doğum tarihi zorunludur")
    @Past(message = "Doğum tarihi geçmişte olmalıdır")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    @Schema(example = "1998-05-20")
    private LocalDate birthDate;

    @Size(max = 50)
    @Schema(example = "Ankara")
    private String birthPlace;

    @NotNull(message = "Cinsiyet seçiniz")
    @Schema(example = "FEMALE")
    private Gender gender;

    @Schema(example = "SINGLE")
    private MaritalStatus maritalStatus;

    @NotBlank(message = "E-posta zorunludur")
    @Email(message = "Geçerli bir e-posta adresi giriniz")
    @Size(max = 100)
    @Schema(example = "derya.yalcin@example.com")
    private String email;

    @Pattern(regexp = PHONE_REGEX, message = "Geçerli bir telefon numarası giriniz")
    @Schema(example = "0532 000 00 00")
    private String phone;

    @Size(max = 300)
    @Schema(example = "Çankaya")
    private String address;

    @Size(max = 50)
    @Schema(example = "Ankara")
    private String city;

    @Schema(example = "BACHELOR")
    private EducationLevel educationLevel;

    @Size(max = 150)
    @Schema(example = "Örnek Üniversitesi")
    private String school;

    @Size(max = 100)
    @Schema(example = "Ali Yalçın")
    private String emergencyContactName;

    @Pattern(regexp = PHONE_REGEX, message = "Geçerli bir telefon numarası giriniz")
    @Schema(example = "0533 000 00 00")
    private String emergencyContactPhone;

    @NotNull(message = "İşe giriş tarihi zorunludur")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    @Schema(example = "2026-12-01")
    private LocalDate hireDate;

    @NotNull(message = "Departman seçiniz")
    @Schema(example = "4")
    private Long departmentId;

    @NotNull(message = "Görev seçiniz")
    @Schema(example = "4")
    private Long positionId;

    @DecimalMin(value = "0.0", message = "Maaş negatif olamaz")
    @Digits(integer = 10, fraction = 2, message = "Geçersiz maaş değeri")
    @Schema(example = "60000")
    private BigDecimal salary;

    @Schema(hidden = true)
    public boolean isNew() {
        return id == null;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getNationalId() {
        return nationalId;
    }

    public void setNationalId(String nationalId) {
        this.nationalId = nationalId;
    }

    public LocalDate getBirthDate() {
        return birthDate;
    }

    public void setBirthDate(LocalDate birthDate) {
        this.birthDate = birthDate;
    }

    public String getBirthPlace() {
        return birthPlace;
    }

    public void setBirthPlace(String birthPlace) {
        this.birthPlace = birthPlace;
    }

    public Gender getGender() {
        return gender;
    }

    public void setGender(Gender gender) {
        this.gender = gender;
    }

    public MaritalStatus getMaritalStatus() {
        return maritalStatus;
    }

    public void setMaritalStatus(MaritalStatus maritalStatus) {
        this.maritalStatus = maritalStatus;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public EducationLevel getEducationLevel() {
        return educationLevel;
    }

    public void setEducationLevel(EducationLevel educationLevel) {
        this.educationLevel = educationLevel;
    }

    public String getSchool() {
        return school;
    }

    public void setSchool(String school) {
        this.school = school;
    }

    public String getEmergencyContactName() {
        return emergencyContactName;
    }

    public void setEmergencyContactName(String emergencyContactName) {
        this.emergencyContactName = emergencyContactName;
    }

    public String getEmergencyContactPhone() {
        return emergencyContactPhone;
    }

    public void setEmergencyContactPhone(String emergencyContactPhone) {
        this.emergencyContactPhone = emergencyContactPhone;
    }

    public LocalDate getHireDate() {
        return hireDate;
    }

    public void setHireDate(LocalDate hireDate) {
        this.hireDate = hireDate;
    }

    public Long getDepartmentId() {
        return departmentId;
    }

    public void setDepartmentId(Long departmentId) {
        this.departmentId = departmentId;
    }

    public Long getPositionId() {
        return positionId;
    }

    public void setPositionId(Long positionId) {
        this.positionId = positionId;
    }

    public BigDecimal getSalary() {
        return salary;
    }

    public void setSalary(BigDecimal salary) {
        this.salary = salary;
    }
}
