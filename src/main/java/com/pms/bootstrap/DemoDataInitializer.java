package com.pms.bootstrap;

import com.pms.domain.AssignmentChangeType;
import com.pms.domain.Department;
import com.pms.domain.EducationLevel;
import com.pms.domain.Employee;
import com.pms.domain.Gender;
import com.pms.domain.LeaveType;
import com.pms.domain.MaritalStatus;
import com.pms.domain.Position;
import com.pms.domain.Role;
import com.pms.domain.TerminationReason;
import com.pms.dto.AssignmentChangeForm;
import com.pms.dto.DepartmentForm;
import com.pms.dto.EmployeeForm;
import com.pms.dto.LeaveForm;
import com.pms.dto.PositionForm;
import com.pms.dto.TerminationForm;
import com.pms.dto.UserForm;
import com.pms.exception.BusinessException;
import com.pms.repository.EmployeeRepository;
import com.pms.service.DepartmentService;
import com.pms.service.EmployeeService;
import com.pms.service.LeaveService;
import com.pms.service.PositionService;
import com.pms.service.TerminationService;
import com.pms.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

/**
 * Uygulamayı denemek için örnek veri yükler. Veritabanında personel varsa hiçbir şey yapmaz.
 *
 * <p>DI örneği - <b>Koşullu bean ({@code @ConditionalOnProperty})</b>: Bu bean sadece
 * {@code pms.demo-data.enabled=true} ise oluşturulur. "dev" profilinde açık, "prod" profilinde kapalıdır.
 *
 * <p>Veriler doğrudan repository'lere değil, servisler üzerinden eklenir. Böylece iş kuralları,
 * görev geçmişi ve denetim kayıtları gerçek kullanımdaki gibi oluşur. Tarihler enjekte edilen
 * {@link Clock}'a göre hesaplanır; demo verisi her zaman "güncel" görünür.
 */
@Component
@Order(2)
@ConditionalOnProperty(prefix = "pms.demo-data", name = "enabled", havingValue = "true")
public class DemoDataInitializer implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DemoDataInitializer.class);

    private final DepartmentService departmentService;
    private final PositionService positionService;
    private final EmployeeService employeeService;
    private final LeaveService leaveService;
    private final TerminationService terminationService;
    private final UserService userService;
    private final EmployeeRepository employeeRepository;
    private final Clock clock;

    private final Map<String, Long> departments = new HashMap<>();
    private final Map<String, Long> positions = new HashMap<>();
    private final Map<String, Long> employees = new HashMap<>();
    private long tcSeed = 102345678L;
    private LocalDate today;

    public DemoDataInitializer(DepartmentService departmentService, PositionService positionService,
                               EmployeeService employeeService, LeaveService leaveService,
                               TerminationService terminationService, UserService userService,
                               EmployeeRepository employeeRepository, Clock clock) {
        this.departmentService = departmentService;
        this.positionService = positionService;
        this.employeeService = employeeService;
        this.leaveService = leaveService;
        this.terminationService = terminationService;
        this.userService = userService;
        this.employeeRepository = employeeRepository;
        this.clock = clock;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (employeeRepository.count() > 0) {
            return;
        }
        log.info("Demo verileri yükleniyor...");
        today = LocalDate.now(clock);
        createDepartments();
        createPositions();
        createEmployees();
        assignManagers();
        createCareerChanges();
        createLeaves();
        createTerminations();
        createUsers();
        log.info("Demo verileri yüklendi: {} personel. Giriş: admin/admin123, ik/ik12345, personel/personel123",
                employees.size());
    }

    // ------------------------------------------------------------------ Departmanlar ve görevler

    private void createDepartments() {
        department("GM", "Genel Müdürlük", "Şirketin üst yönetimi", null);
        department("IK", "İnsan Kaynakları", "İşe alım, özlük ve bordro süreçleri", "GM");
        department("BT", "Bilgi Teknolojileri", "Yazılım ve altyapı hizmetleri", "GM");
        department("YAZ", "Yazılım Geliştirme", "Kurumsal uygulamaların geliştirilmesi", "BT");
        department("SIS", "Sistem ve Ağ Yönetimi", "Sunucu, ağ ve güvenlik altyapısı", "BT");
        department("MUH", "Muhasebe ve Finans", "Mali işler ve raporlama", "GM");
        department("SAT", "Satış ve Pazarlama", "Satış, müşteri ilişkileri ve pazarlama", "GM");
    }

    private void createPositions() {
        position("GM-01", "Genel Müdür", "GM", 150_000, 300_000);
        position("IK-MUD", "İK Müdürü", "IK", 80_000, 140_000);
        position("IK-UZM", "İK Uzmanı", "IK", 45_000, 80_000);
        position("YAZ-JR", "Yazılım Geliştirici", "YAZ", 45_000, 75_000);
        position("YAZ-SR", "Kıdemli Yazılım Geliştirici", "YAZ", 75_000, 130_000);
        position("BT-LDR", "Takım Lideri", "BT", 100_000, 170_000);
        position("SIS-UZM", "Sistem Yöneticisi", "SIS", 55_000, 100_000);
        position("FIN-MUD", "Finans Müdürü", "MUH", 90_000, 150_000);
        position("MUH-UZM", "Muhasebe Uzmanı", "MUH", 40_000, 75_000);
        position("SAT-TEM", "Satış Temsilcisi", "SAT", 35_000, 70_000);
        position("PAZ-UZM", "Pazarlama Uzmanı", "SAT", 40_000, 75_000);
        position("STJ", "Stajyer", null, 17_000, 30_000);
    }

    // ------------------------------------------------------------------ Personel

    private void createEmployees() {
        employee("ahmet", "Ahmet", "Yılmaz", Gender.MALE, MaritalStatus.MARRIED, 1975, 3, 14, "Ankara",
                EducationLevel.MASTER, "ODTÜ İşletme", years(16).minusDays(40), "GM", "GM-01", 220_000);
        employee("zeynep", "Zeynep", "Kaya", Gender.FEMALE, MaritalStatus.MARRIED, 1984, 7, 2, "İstanbul",
                EducationLevel.BACHELOR, "Marmara Üniversitesi", years(9).minusDays(100), "IK", "IK-MUD", 110_000);
        employee("elif", "Elif", "Demir", Gender.FEMALE, MaritalStatus.SINGLE, 1995, 11, 21, "İzmir",
                EducationLevel.BACHELOR, "Ege Üniversitesi", years(3).minusDays(15), "IK", "IK-UZM", 52_000);
        employee("mehmet", "Mehmet", "Çelik", Gender.MALE, MaritalStatus.MARRIED, 1986, 1, 9, "Bursa",
                EducationLevel.MASTER, "İTÜ Bilgisayar Müh.", years(11).minusDays(200), "BT", "BT-LDR", 145_000);
        employee("can", "Can", "Öztürk", Gender.MALE, MaritalStatus.SINGLE, 1993, today.getMonthValue(),
                Math.min(today.getDayOfMonth() + 5, 28), "Eskişehir",
                EducationLevel.BACHELOR, "Anadolu Üniversitesi", years(6).minusDays(60), "YAZ", "YAZ-JR", 70_000);
        employee("selin", "Selin", "Arslan", Gender.FEMALE, MaritalStatus.MARRIED, 1991, 5, 30, "Ankara",
                EducationLevel.BACHELOR, "Hacettepe Üniversitesi", years(5).minusDays(120), "YAZ", "YAZ-SR", 98_000);
        employee("burak", "Burak", "Aydın", Gender.MALE, MaritalStatus.SINGLE, 1998, 8, 17, "Konya",
                EducationLevel.BACHELOR, "Selçuk Üniversitesi", years(2).minusDays(30), "YAZ", "YAZ-JR", 55_000);
        employee("deniz", "Deniz", "Koç", Gender.FEMALE, MaritalStatus.SINGLE, 2000, 2, 11, "Antalya",
                EducationLevel.BACHELOR, "Akdeniz Üniversitesi", today.minusMonths(7), "YAZ", "YAZ-JR", 48_000);
        employee("emre", "Emre", "Şahin", Gender.MALE, MaritalStatus.MARRIED, 1988, 12, 3, "Trabzon",
                EducationLevel.ASSOCIATE, "KTÜ Bilgisayar Prog.", years(8).minusDays(10), "SIS", "SIS-UZM", 85_000);
        employee("ayse", "Ayşe", "Yıldız", Gender.FEMALE, MaritalStatus.MARRIED, 1980, 4, 25, "Kayseri",
                EducationLevel.MASTER, "Bilkent Üniversitesi", years(14).minusDays(70), "MUH", "FIN-MUD", 125_000);
        employee("murat", "Murat", "Özdemir", Gender.MALE, MaritalStatus.DIVORCED, 1990, 9, 6, "Samsun",
                EducationLevel.BACHELOR, "Ondokuz Mayıs Üni.", years(4).minusDays(45), "MUH", "MUH-UZM", 58_000);
        employee("fatma", "Fatma", "Aksoy", Gender.FEMALE, MaritalStatus.MARRIED, 1987, 6, 19, "Adana",
                EducationLevel.BACHELOR, "Çukurova Üniversitesi", years(7).minusDays(90), "SAT", "PAZ-UZM", 66_000);
        employee("oguz", "Oğuz", "Kurt", Gender.MALE, MaritalStatus.MARRIED, 1985, 10, 28, "Gaziantep",
                EducationLevel.HIGH_SCHOOL, "Gaziantep Anadolu Lisesi", years(10).minusDays(20), "SAT", "SAT-TEM", 62_000);
        employee("gizem", "Gizem", "Polat", Gender.FEMALE, MaritalStatus.SINGLE, 1997, 3, 8, "İstanbul",
                EducationLevel.BACHELOR, "Yıldız Teknik Üni.", years(1).minusDays(80), "SAT", "SAT-TEM", 45_000);
        employee("kerem", "Kerem", "Erdoğan", Gender.MALE, MaritalStatus.SINGLE, 2003, 7, 1, "Ankara",
                EducationLevel.HIGH_SCHOOL, "Gazi Üniversitesi (öğrenci)", today.minusMonths(3), "YAZ", "STJ", 20_000);
        // Daha sonra ayrılış kaydı girilecek personeller
        employee("hakan", "Hakan", "Tekin", Gender.MALE, MaritalStatus.MARRIED, 1962, 1, 15, "Sivas",
                EducationLevel.BACHELOR, "Gazi Üniversitesi", years(25), "MUH", "MUH-UZM", 72_000);
        employee("ece", "Ece", "Güneş", Gender.FEMALE, MaritalStatus.SINGLE, 1996, 9, 12, "Mersin",
                EducationLevel.BACHELOR, "Mersin Üniversitesi", years(3).minusDays(200), "SAT", "PAZ-UZM", 50_000);
    }

    private void assignManagers() {
        setManager("GM", "ahmet");
        setManager("IK", "zeynep");
        setManager("BT", "mehmet");
        setManager("YAZ", "selin");
        setManager("SIS", "emre");
        setManager("MUH", "ayse");
        setManager("SAT", "fatma");
    }

    private void createCareerChanges() {
        change("selin", AssignmentChangeType.SALARY_CHANGE, "YAZ", "YAZ-SR", 105_000, today.minusMonths(5),
                "Yıllık performans değerlendirmesi sonucu maaş artışı");
        change("can", AssignmentChangeType.PROMOTION, "YAZ", "YAZ-SR", 82_000, today.minusMonths(2),
                "Kıdemli yazılım geliştiriciliğe terfi");
        change("murat", AssignmentChangeType.TRANSFER, "IK", "IK-UZM", 60_000, today.minusMonths(10),
                "Bordro ekibine transfer");
        change("fatma", AssignmentChangeType.SALARY_CHANGE, "SAT", "PAZ-UZM", 72_000, today.minusMonths(4),
                "Enflasyon farkı düzenlemesi");
    }

    private void createLeaves() {
        LocalDate yearStart = today.withDayOfYear(1);
        // Bugün izinde olanlar (takvim günü bazlı türler)
        leave("burak", LeaveType.SICK, today.minusDays(1), today.plusDays(2), "Grip - sağlık raporu");
        leave("oguz", LeaveType.UNPAID, today, today.plusDays(4), "Ailevi nedenler");
        // Bu yılın yıllık izinleri
        leave("mehmet", LeaveType.ANNUAL, yearStart.plusMonths(6).plusDays(3), yearStart.plusMonths(6).plusDays(14), "Yaz tatili");
        leave("selin", LeaveType.ANNUAL, yearStart.plusMonths(7).plusDays(10), yearStart.plusMonths(7).plusDays(16), "Yaz tatili");
        leave("ayse", LeaveType.ANNUAL, yearStart.plusMonths(3).plusDays(20), yearStart.plusMonths(3).plusDays(24), null);
        leave("emre", LeaveType.ANNUAL, yearStart.plusMonths(8).plusDays(1), yearStart.plusMonths(8).plusDays(12), "Memleket ziyareti");
        leave("fatma", LeaveType.ANNUAL, yearStart.plusMonths(5).plusDays(8), yearStart.plusMonths(5).plusDays(12), null);
        leave("zeynep", LeaveType.EXCUSE, yearStart.plusMonths(2).plusDays(5), yearStart.plusMonths(2).plusDays(6), "Taşınma");
        leave("murat", LeaveType.SICK, yearStart.plusMonths(1).plusDays(10), yearStart.plusMonths(1).plusDays(12), "Sağlık raporu");
        leave("elif", LeaveType.MARRIAGE, yearStart.plusMonths(4).plusDays(2), yearStart.plusMonths(4).plusDays(4), "Evlilik");
        leave("can", LeaveType.BEREAVEMENT, yearStart.plusMonths(9).plusDays(6), yearStart.plusMonths(9).plusDays(8), null);
        // İleri tarihli izinler
        leave("elif", LeaveType.ANNUAL, today.plusDays(10), today.plusDays(14), "Yılbaşı tatili");
        leave("ece", LeaveType.ANNUAL, today.plusDays(3), today.plusDays(6), "Bu izin ayrılış nedeniyle iptal edilecek");
    }

    private void createTerminations() {
        terminate("hakan", today.minusMonths(3), TerminationReason.RETIREMENT,
                "25 yıllık hizmetin ardından emekliye ayrıldı.", true);
        terminate("ece", today.minusDays(5), TerminationReason.RESIGNATION,
                "Başka bir firmada iş teklifini kabul etti.", true);
    }

    private void createUsers() {
        user("ik", "ik12345", Role.HR, "zeynep");
        user("personel", "personel123", Role.EMPLOYEE, "can");
    }

    // ------------------------------------------------------------------ Yardımcı metotlar

    private LocalDate years(int years) {
        return today.minusYears(years);
    }

    private void department(String code, String name, String description, String parentCode) {
        DepartmentForm form = new DepartmentForm();
        form.setCode(code);
        form.setName(name);
        form.setDescription(description);
        form.setParentId(parentCode == null ? null : departments.get(parentCode));
        Department saved = departmentService.save(form);
        departments.put(code, saved.getId());
    }

    private void position(String code, String title, String departmentCode, int min, int max) {
        PositionForm form = new PositionForm();
        form.setCode(code);
        form.setTitle(title);
        form.setDepartmentId(departmentCode == null ? null : departments.get(departmentCode));
        form.setMinSalary(BigDecimal.valueOf(min));
        form.setMaxSalary(BigDecimal.valueOf(max));
        Position saved = positionService.save(form);
        positions.put(code, saved.getId());
    }

    private void employee(String key, String firstName, String lastName, Gender gender, MaritalStatus maritalStatus,
                          int birthYear, int birthMonth, int birthDay, String city, EducationLevel education,
                          String school, LocalDate hireDate, String departmentCode, String positionCode, int salary) {
        EmployeeForm form = new EmployeeForm();
        form.setFirstName(firstName);
        form.setLastName(lastName);
        form.setNationalId(nextTcKimlikNo());
        form.setBirthDate(LocalDate.of(birthYear, birthMonth, birthDay));
        form.setBirthPlace(city);
        form.setGender(gender);
        form.setMaritalStatus(maritalStatus);
        form.setEmail(asciiKey(key) + "." + asciiKey(lastName) + "@ornekteknoloji.com.tr");
        form.setPhone(String.format("0532 %03d %02d %02d", 100 + employees.size() * 37 % 900,
                10 + employees.size() * 7 % 89, 10 + employees.size() * 13 % 89));
        form.setAddress(city + " merkez, Örnek Mah. No: " + (employees.size() + 3));
        form.setCity(city);
        form.setEducationLevel(education);
        form.setSchool(school);
        form.setEmergencyContactName("Yakını - " + lastName);
        form.setEmergencyContactPhone("0555 000 00 " + String.format("%02d", employees.size() + 10));
        form.setHireDate(hireDate);
        form.setDepartmentId(departments.get(departmentCode));
        form.setPositionId(positions.get(positionCode));
        form.setSalary(BigDecimal.valueOf(salary));
        Employee saved = employeeService.create(form);
        employees.put(key, saved.getId());
    }

    private void setManager(String departmentCode, String employeeKey) {
        DepartmentForm form = departmentService.toForm(departments.get(departmentCode));
        form.setManagerId(employees.get(employeeKey));
        departmentService.save(form);
    }

    private void change(String key, AssignmentChangeType type, String departmentCode, String positionCode,
                        int salary, LocalDate effectiveDate, String note) {
        AssignmentChangeForm form = new AssignmentChangeForm();
        form.setChangeType(type);
        form.setDepartmentId(departments.get(departmentCode));
        form.setPositionId(positions.get(positionCode));
        form.setSalary(BigDecimal.valueOf(salary));
        form.setEffectiveDate(effectiveDate);
        form.setNote(note);
        runSafely(() -> employeeService.changeAssignment(employees.get(key), form));
    }

    private void leave(String key, LeaveType type, LocalDate start, LocalDate end, String description) {
        runSafely(() -> leaveService.create(new LeaveForm(employees.get(key), type, start, end, description)));
    }

    private void terminate(String key, LocalDate date, TerminationReason reason, String description, boolean rehire) {
        TerminationForm form = new TerminationForm();
        form.setTerminationDate(date);
        form.setReason(reason);
        form.setDescription(description);
        form.setEligibleForRehire(rehire);
        runSafely(() -> terminationService.terminate(employees.get(key), form));
    }

    private void user(String username, String password, Role role, String employeeKey) {
        UserForm form = new UserForm();
        form.setUsername(username);
        form.setPassword(password);
        form.setRole(role);
        form.setEmployeeId(employees.get(employeeKey));
        runSafely(() -> userService.create(form));
    }

    /** Tarihe bağlı bir kural (ör. yıl başı) bir demo kaydını engellerse uygulama açılışı durmasın. */
    private void runSafely(Runnable action) {
        try {
            action.run();
        } catch (BusinessException ex) {
            log.warn("Demo kaydı atlandı: {}", ex.getMessage());
        }
    }

    /** Algoritmaya uygun (geçerli) ama gerçek kişilere ait olmayan T.C. Kimlik No üretir. */
    private String nextTcKimlikNo() {
        String base = String.valueOf(tcSeed);
        tcSeed += 1_111_111L;
        int[] d = base.chars().map(c -> c - '0').toArray();
        int odd = d[0] + d[2] + d[4] + d[6] + d[8];
        int even = d[1] + d[3] + d[5] + d[7];
        int d10 = Math.floorMod(odd * 7 - even, 10);
        int d11 = (odd + even + d10) % 10;
        return base + d10 + d11;
    }

    private static String asciiKey(String value) {
        return value.toLowerCase()
                .replace('ç', 'c').replace('ğ', 'g').replace('ı', 'i').replace('ö', 'o')
                .replace('ş', 's').replace('ü', 'u').replace("i̇", "i");
    }
}
