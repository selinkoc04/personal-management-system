# Personnel Management System (Personel Yönetim Sistemi)

Personel özlük, departman, görev, izin ve işten ayrılış bilgilerinin yönetildiği, **Java 17 + Spring Boot 3** ile geliştirilmiş bir web uygulaması.

Proje, **Dependency Injection (Bağımlılık Enjeksiyonu)** konusunu uygulamalı olarak göstermek üzere tasarlanmıştır. DI'ın projede nerede ve nasıl kullanıldığı [Dependency Injection Uygulamaları](#dependency-injection-uygulamaları) bölümünde dosya bazında anlatılmaktadır.

---

## İçindekiler

1. [Kullanılan Teknolojiler](#kullanılan-teknolojiler)
2. [Kurulum ve Çalıştırma](#kurulum-ve-çalıştırma)
3. [Temel İsterler](#temel-i̇sterler)
4. [Ek Özellikler](#ek-özellikler)
5. [Dependency Injection Uygulamaları](#dependency-injection-uygulamaları)
6. [Mimari ve Paket Yapısı](#mimari-ve-paket-yapısı)
7. [Veritabanı](#veritabanı)
8. [İş Kuralları](#i̇ş-kuralları)
9. [Testler](#testler)
10. [Basitleştirmeler](#basitleştirmeler)

---

## Kullanılan Teknolojiler

| Katman | Teknoloji |
|---|---|
| Dil / Çatı | Java 17, Spring Boot 3.5 (Spring Framework 6) |
| Web | Spring MVC, Thymeleaf, Bootstrap 5, Bootstrap Icons, Chart.js (WebJar olarak, internet gerektirmez) |
| Veri erişimi | Spring Data JPA (Hibernate), JPA Criteria API (Specification) |
| Veritabanı | H2 (geliştirme/demo, kurulum gerektirmez) ve PostgreSQL (üretim) |
| Şema yönetimi | Flyway |
| Güvenlik | Spring Security (form ile giriş, REST API için HTTP Basic, rol bazlı yetkilendirme, BCrypt) |
| Doğrulama | Jakarta Bean Validation (özel T.C. Kimlik No doğrulayıcısı dahil) |
| API dokümantasyonu | springdoc-openapi (Swagger UI) |
| Test | JUnit 5, Mockito, AssertJ, Spring Boot Test, Spring Security Test |
| Derleme | Maven (Maven Wrapper ile, ayrıca kurulum gerekmez) |

---

## Kurulum ve Çalıştırma

### Gereksinimler

- **Java 17** veya üzeri (`java -version` ile kontrol edilebilir)
- Maven kurmaya gerek yoktur; proje Maven Wrapper (`mvnw`) içerir. İlk çalıştırmada bağımlılıklar indirileceği için internet bağlantısı gerekir.

### Çalıştırma (H2 ile, kurulum gerektirmez)

```bash
# macOS / Linux
./mvnw spring-boot:run

# Windows
mvnw.cmd spring-boot:run
```

Uygulama açıldıktan sonra tarayıcıda **http://localhost:8080** adresine gidin.

İlk açılışta veritabanı tabloları Flyway ile oluşturulur ve **demo veriler** (7 departman, 12 görev, 17 personel, izin ve ayrılış kayıtları) otomatik yüklenir. Veriler proje klasöründeki `data/` dizininde saklanır. Sıfırdan başlamak için uygulamayı durdurup `data/` klasörünü silmeniz yeterlidir.

### Demo hesaplar

| Kullanıcı adı | Parola | Rol | Yetki |
|---|---|---|---|
| `admin` | `admin123` | Sistem Yöneticisi | Tüm işlemler, kullanıcı yönetimi, denetim kayıtları |
| `ik` | `ik12345` | İnsan Kaynakları | Personel, departman, görev, izin ve ayrılış işlemleri |
| `personel` | `personel123` | Personel | Sadece kendi profili, izinleri ve görev geçmişi |

### Diğer adresler

| Adres | Açıklama |
|---|---|
| http://localhost:8080/swagger-ui.html | REST API dokümantasyonu (ADMIN/HR ile giriş yapılmış olmalı) |
| http://localhost:8080/h2-console | H2 veritabanı konsolu (sadece `dev` profili, ADMIN). JDBC URL: `jdbc:h2:file:./data/pmsdb;MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE;DEFAULT_NULL_ORDERING=HIGH;AUTO_SERVER=TRUE`, kullanıcı: `sa`, parola: boş |

### PostgreSQL ile çalıştırma (isteğe bağlı)

```bash
createdb pmsdb   # veya pgAdmin ile "pmsdb" adlı bir veritabanı oluşturun

DB_URL=jdbc:postgresql://localhost:5432/pmsdb DB_USERNAME=postgres DB_PASSWORD=parola \
DEMO_DATA=true ./mvnw spring-boot:run -Dspring-boot.run.profiles=prod
```

`prod` profilinde Thymeleaf önbelleği açılır, H2 konsolu kapanır ve bildirimler gerçek SMTP sunucusu üzerinden e-posta olarak gönderilir (`MAIL_HOST`, `MAIL_PORT` ortam değişkenleri).

### Çalıştırılabilir JAR

```bash
./mvnw clean package
java -jar target/personnel-management-system-1.0.0.jar
```

---

## Temel İsterler

Projeden beklenen temel özellikler ve karşılayan modüller:

| İster | Karşılayan modül | Ekranlar |
|---|---|---|
| **Personel özlük bilgileri** | Kimlik (T.C. Kimlik No, doğum tarihi/yeri, cinsiyet, medeni durum), iletişim, adres, eğitim, acil durum kişisi, işe giriş tarihi, maaş | Personel listesi, ekleme/düzenleme formu, detay sayfası |
| **Departman bilgileri** | Departman ekleme, düzenleme, silme, aktif/pasif yapma, departman yöneticisi atama | Departmanlar |
| **Görev bilgileri** | Görev/pozisyon tanımları, departmana bağlama, maaş aralığı | Görevler |
| **İzin bilgileri** | 8 izin türü, gün hesabı, bakiye ve kural kontrolleri, iptal | İzinler, personel detayı > İzinler |
| **İşten ayrılış bilgileri** | Ayrılış tarihi, nedeni, açıklama, tekrar işe alınabilirlik | Personel detayı > İşten Çıkış, İşten Ayrılışlar listesi |

---

## Ek Özellikler

Temel isterlere ek olarak projeye aşağıdaki özellikler eklenmiştir:

1. **Rol bazlı giriş ve yetkilendirme**: Spring Security ile üç rol (Sistem Yöneticisi, İnsan Kaynakları, Personel). Menüler ve sayfalar role göre gösterilir, yetkisiz erişimde 403 sayfası görünür. Parolalar BCrypt ile saklanır.
2. **Dashboard (ana sayfa)**: Özet kartlar (aktif personel, departman, bugün izinde olanlar, bu yılki işe giriş ve ayrılış sayıları) ve grafikler (son 12 ayın işe giriş/ayrılış dağılımı, departmanlara göre personel, izin türlerine göre kullanım). Ayrıca bugün izinde olanlar, yaklaşan doğum günleri ve son işlemler listelenir.
3. **Kıdeme göre otomatik yıllık izin hesabı**: 4857 sayılı İş Kanunu'na göre 1-5 yıl 14 gün, 5-15 yıl 20 gün, 15 yıl ve üzeri 26 gün. Kademeler `application.yml` dosyasından değiştirilebilir. Bakiye; hak edilen, kullanılan ve kalan gün olarak gösterilir.
4. **İzin türüne özel kurallar**: İş günü veya takvim günü hesabı, yıllık mazeret izni sınırı, cinsiyete bağlı izinler (doğum, babalık), olay başına sabit süreli izinler (evlilik, vefat) ve çakışan izin kontrolü.
5. **Görev ve departman geçmişi**: Terfi, transfer, görev değişikliği ve maaş düzenlemeleri tarihçeli olarak tutulur ve zaman çizelgesi şeklinde gösterilir.
6. **Hiyerarşik departman yapısı**: Departmanlar üst/alt ilişkisiyle ağaç şeklinde gösterilir. Bir departmanın kendi alt departmanının altına taşınması (döngü) engellenir.
7. **Özlük belgesi yönetimi**: Personele sözleşme, diploma, sağlık raporu gibi belgeler yüklenebilir, indirilebilir ve silinebilir. Dosya türü ve boyutu kontrol edilir, dosya adı manipülasyonuna (path traversal) karşı koruma vardır.
8. **Arama, filtreleme ve sayfalama**: Personel, izin, ayrılış ve denetim kaydı listelerinde dinamik filtreler (JPA Specification) ve sayfalama.
9. **Denetim kaydı (audit log)**: Kimin, ne zaman, hangi kayıt üzerinde hangi işlemi yaptığı otomatik kaydedilir. Kayıtlar personel detayında ve ayrı bir yönetici ekranında görüntülenir.
10. **Soft delete**: Silinen personel kaydı veritabanından kaldırılmaz, arşivlenir. Böylece geçmiş izin ve ayrılış verileri korunur.
11. **Ayrılış otomasyonu**: Ayrılış kaydedildiğinde güncel görev kaydı kapatılır, ileri tarihli izinler iptal edilir, departman yöneticiliği kaldırılır, kullanıcı hesabı pasifleştirilir ve İK'ya bildirim gider.
12. **Bildirimler**: İşe giriş, izin kaydı ve ayrılışta e-posta/log bildirimi. Geliştirme ortamında sahte e-posta (konsola yazılır), üretimde SMTP kullanılır.
13. **REST API ve Swagger dokümantasyonu**: Personel, departman, görev ve izin verilerine JSON erişimi (HTTP Basic). Personel ekleme, güncelleme, görev değişikliği, işten ayrılış ve silme (sadece ADMIN) işlemleri API üzerinden de yapılabilir. Hatalar RFC 7807 (Problem Details) biçiminde döner.
14. **T.C. Kimlik No doğrulaması**: Resmi algoritmaya göre kontrol eden özel bir Bean Validation anotasyonu (`@TcKimlikNo`).
15. **İş kuralı doğrulamaları**: Benzersiz T.C. Kimlik No ve e-posta, maaşın görev maaş aralığında olması, pasif departmana veya göreve atama yapılamaması, personeli olan departmanın silinememesi.
16. **Kullanıcı yönetimi ve profil**: Yönetici kullanıcı oluşturabilir, hesabı pasif yapabilir ve parola sıfırlayabilir. Her kullanıcı kendi profilini görüp parolasını değiştirebilir. Son giriş zamanı tutulur.
17. **Çift veritabanı desteği**: Aynı kod H2 ve PostgreSQL ile çalışır. Geçiş profil değiştirerek yapılır.
18. **Otomatik testler**: 38 birim ve entegrasyon testi (bkz. [Testler](#testler)).

---

## Dependency Injection Uygulamaları

### Kısaca DI ve IoC

Bir sınıfın ihtiyaç duyduğu nesneleri (bağımlılıklarını) **kendisinin `new` ile oluşturması yerine, dışarıdan hazır olarak almasına** Dependency Injection denir. Nesneleri oluşturma ve birbirine bağlama sorumluluğunun sınıflardan alınıp bir **IoC (Inversion of Control) container**'a verilmesine de *kontrolün tersine çevrilmesi* denir. Bu projede container, Spring'in `ApplicationContext`'idir.

```java
// DI OLMADAN: sınıf, bağımlılığının hangi somut sınıf olduğunu bilmek ve onu oluşturmak zorunda
public class LeaveService {
    private final LeaveRecordRepository repository = new JdbcLeaveRecordRepository("jdbc:...");
    private final NotificationService notifier = new SmtpMailNotificationService(...);
}

// DI İLE: sınıf sadece arayüzlere bağımlı; somut nesneleri container verir
@Service
public class LeaveServiceImpl implements LeaveService {
    private final LeaveRecordRepository leaveRecordRepository;
    private final LeavePolicyRegistry policyRegistry;

    public LeaveServiceImpl(LeaveRecordRepository leaveRecordRepository, LeavePolicyRegistry policyRegistry) {
        this.leaveRecordRepository = leaveRecordRepository;
        this.policyRegistry = policyRegistry;
    }
}
```

**Faydaları:** Sınıflar arası bağımlılık azalır (loose coupling), implementasyonlar kodu değiştirmeden değiştirilebilir, sınıflar sahte (mock) bağımlılıklarla kolayca test edilir ve yapılandırma tek bir yerde toplanır.

### Projede kullanılan DI teknikleri

| # | Teknik | Nerede | Açıklama |
|---|---|---|---|
| 1 | **Bileşen tarama (component scanning)** | [PersonnelManagementApplication.java](src/main/java/com/pms/PersonnelManagementApplication.java) | `@SpringBootApplication`, `com.pms` altındaki `@Component`, `@Service`, `@Repository`, `@Controller` sınıflarını bulur ve bean olarak kaydeder. |
| 2 | **Constructor injection** | Tüm servis, controller ve listener sınıfları, örn. [EmployeeServiceImpl.java](src/main/java/com/pms/service/impl/EmployeeServiceImpl.java) | Bağımlılıklar constructor'dan alınır ve `final` alanlarda tutulur. Tek constructor olduğu için `@Autowired` yazmaya gerek yoktur. Projede **field injection kullanılmamıştır** (testler hariç). |
| 3 | **Arayüze göre programlama** | `service` paketi (arayüzler) ve `service/impl` paketi (implementasyonlar) | Controller'lar `EmployeeService` arayüzünü ister, container `EmployeeServiceImpl` nesnesini verir. Controller implementasyonu tanımaz. |
| 4 | **Repository arayüzlerinin enjeksiyonu** | [repository](src/main/java/com/pms/repository) paketi | Spring Data JPA, `EmployeeRepository` gibi arayüzlerin implementasyonunu çalışma zamanında üretip bean olarak kaydeder. Servisler bu arayüzleri enjekte alır. |
| 5 | **`@Configuration` + `@Bean`** | [AppConfig.java](src/main/java/com/pms/config/AppConfig.java) | Üzerine `@Component` konulamayan, kütüphanelere ait sınıflardan (`Clock`, `BCryptPasswordEncoder`, `FixedLocaleResolver`) bean üretilir. |
| 6 | **Aynı sınıftan birden çok bean** | [LeavePolicyConfig.java](src/main/java/com/pms/service/leave/LeavePolicyConfig.java) | `FixedEntitlementLeavePolicy` sınıfından farklı parametrelerle üç bean (evlilik, babalık, vefat izni) oluşturulur. `@Bean` metotlarının parametreleri de container tarafından enjekte edilir. |
| 7 | **`@Primary` ve `@Qualifier`** | [NotificationEventListener.java](src/main/java/com/pms/event/NotificationEventListener.java), [notification](src/main/java/com/pms/service/notification) paketi | `NotificationService` arayüzünün birden çok implementasyonu vardır. Qualifier verilmeyen parametreye `@Primary` olan `LogNotificationService`, `@Qualifier("mail")` ile işaretli parametreye e-posta servisi enjekte edilir. |
| 8 | **`@Profile` ile ortama göre bean** | [FakeMailNotificationService.java](src/main/java/com/pms/service/notification/FakeMailNotificationService.java), [SmtpMailNotificationService.java](src/main/java/com/pms/service/notification/SmtpMailNotificationService.java) | Aynı qualifier'a sahip iki bean'den hangisinin oluşturulacağını aktif profil belirler: `dev` profilinde sahte e-posta, `prod` profilinde SMTP. Kullanan sınıfta hiçbir değişiklik gerekmez. |
| 9 | **Koleksiyon (List) enjeksiyonu / Strategy deseni** | [LeavePolicyRegistry.java](src/main/java/com/pms/service/leave/LeavePolicyRegistry.java) | `List<LeavePolicy>` parametresine container'daki tüm izin politikaları (5 `@Component` ve 3 `@Bean`) enjekte edilir. Yeni bir izin türü için sadece yeni bir sınıf yazmak yeterlidir; `if/switch` gerekmez (Open/Closed prensibi). |
| 10 | **`@ConfigurationProperties`** | [PmsProperties.java](src/main/java/com/pms/config/PmsProperties.java) | `application.yml` içindeki `pms.*` ayarları tip güvenli bir nesneye bağlanır ve doğrulanır. Bu nesne ihtiyaç duyan sınıflara (izin politikaları, dosya depolama, bildirim) enjekte edilir. |
| 11 | **Koşullu bean (`@ConditionalOnProperty`)** | [DemoDataInitializer.java](src/main/java/com/pms/bootstrap/DemoDataInitializer.java) | Demo veri yükleyici, sadece `pms.demo-data.enabled=true` ise bean olarak oluşturulur. |
| 12 | **Olay tabanlı gevşek bağlılık** | [event](src/main/java/com/pms/event) paketi | Servisler enjekte edilen `ApplicationEventPublisher` ile olay yayınlar. Denetim kaydı, bildirim ve hesap kapatma işlerini olayı dinleyen bean'ler yapar. Örneğin `TerminationServiceImpl`, `UserService`'i hiç tanımaz. |
| 13 | **Framework'e bean sağlama** | [AppUserDetailsService.java](src/main/java/com/pms/service/impl/AppUserDetailsService.java), [SecurityConfig.java](src/main/java/com/pms/config/SecurityConfig.java) | Spring Security, container'daki `UserDetailsService` ve `PasswordEncoder` bean'lerini kendisi bulup kullanır. Ek bağlama kodu yazılmaz. |
| 14 | **Soyutlama ile altyapı bağımsızlığı** | `FileStorageService`, `CurrentUserProvider`, `EmployeeNumberGenerator` | Dosya depolama, oturumdaki kullanıcı ve sicil numarası üretimi arayüz arkasındadır. Örneğin buluta dosya kaydetmek için sadece yeni bir `FileStorageService` implementasyonu yazmak yeterlidir. |
| 15 | **Test edilebilir zaman** | `Clock` bean'i ([AppConfig.java](src/main/java/com/pms/config/AppConfig.java)) | "Bugün" bilgisi `LocalDate.now()` ile değil, enjekte edilen `Clock` ile alınır. Testlerde sabit tarih verilebilir; demo veriler her zaman güncel tarihe göre oluşur. |
| 16 | **DI sayesinde birim test** | [EmployeeServiceImplTest.java](src/test/java/com/pms/service/impl/EmployeeServiceImplTest.java), [LeaveServiceImplTest.java](src/test/java/com/pms/service/impl/LeaveServiceImplTest.java) | Servisler Spring başlatılmadan, bağımlılıkları mock'larla veya lambda ile yazılmış sahte implementasyonlarla verilerek test edilir. |
| 17 | **Container'ın doğrulanması** | [DependencyInjectionContextTest.java](src/test/java/com/pms/config/DependencyInjectionContextTest.java) | Gerçek container başlatılarak `@Primary`, `@Qualifier`, `@Profile`, List enjeksiyonu ve singleton kapsamı test edilir. |

### Örnek 1: `@Primary`, `@Qualifier` ve `@Profile` birlikte

```java
public interface NotificationService { void send(String to, String subject, String message); }

@Service @Primary
public class LogNotificationService implements NotificationService { ... }

@Service @Qualifier("mail") @Profile("!prod")
public class FakeMailNotificationService implements NotificationService { ... }

@Service @Qualifier("mail") @Profile("prod")
public class SmtpMailNotificationService implements NotificationService {
    public SmtpMailNotificationService(JavaMailSender mailSender, PmsProperties properties) { ... }
}

@Component
public class NotificationEventListener {
    public NotificationEventListener(NotificationService systemNotifier,                 // -> LogNotificationService
                                     @Qualifier("mail") NotificationService mailNotifier, // -> profile göre Fake veya Smtp
                                     PmsProperties properties) { ... }
}
```

### Örnek 2: Strategy deseni ve List enjeksiyonu

```java
public interface LeavePolicy {
    LeaveType leaveType();
    int calculateDays(LocalDate start, LocalDate end);
    void validate(Employee employee, LocalDate start, LocalDate end, int dayCount);
}

@Component public class AnnualLeavePolicy implements LeavePolicy { ... }    // yıllık izin: bakiye kontrolü
@Component public class SickLeavePolicy implements LeavePolicy { ... }      // rapor: takvim günü
@Component public class ExcuseLeavePolicy implements LeavePolicy { ... }    // mazeret: yıllık sınır
// + LeavePolicyConfig içinde @Bean ile üretilen 3 politika

@Component
public class LeavePolicyRegistry {
    public LeavePolicyRegistry(List<LeavePolicy> policyBeans) { // tüm LeavePolicy bean'leri gelir
        ...
    }
}

// LeaveServiceImpl içinde izin türüne göre if/switch yok:
LeavePolicy policy = policyRegistry.get(form.getLeaveType());
int days = policy.calculateDays(start, end);
policy.validate(employee, start, end, days);
```

### Örnek 3: DI'ın test kolaylığı

```java
// Spring container'ı olmadan, bağımlılıklar elle verilerek test
EmployeeNumberGenerator fixedNumberGenerator = hireDate -> "TEST-0001"; // sahte implementasyon
EmployeeServiceImpl service = new EmployeeServiceImpl(employeeRepositoryMock, departmentRepositoryMock,
        positionRepositoryMock, historyRepositoryMock, fixedNumberGenerator, new EmployeeMapper(), eventPublisherMock);
```

### Bean bağımlılık şeması (özet)

```mermaid
flowchart LR
    EC[EmployeeController] --> ES[EmployeeService]
    EC --> LS[LeaveService]
    EC --> TS[TerminationService]
    ES --> ER[(EmployeeRepository)]
    ES --> NG[EmployeeNumberGenerator]
    ES --> EM[EmployeeMapper]
    ES --> EP[ApplicationEventPublisher]
    LS --> REG[LeavePolicyRegistry]
    REG --> P1[AnnualLeavePolicy]
    REG --> P2[SickLeavePolicy]
    REG --> P3[... 8 politika]
    P1 --> BC[LeaveBalanceCalculator]
    BC --> PP[PmsProperties]
    BC --> CL[Clock]
    TS --> EP
    EP -. olay .-> AL[AuditEventListener]
    EP -. olay .-> NL[NotificationEventListener]
    EP -. olay .-> TL[TerminationEventListener]
    NL --> N1["NotificationService (@Primary)"]
    NL --> N2["NotificationService (@Qualifier mail)"]
    TL --> US[UserService]
```

---

## Mimari ve Paket Yapısı

Katmanlı mimari kullanılmıştır: **Controller → Service (arayüz) → Repository → Veritabanı**. Her katman bir alttakine yalnızca arayüz üzerinden, DI ile bağlanır.

```
src/main/java/com/pms
├── PersonnelManagementApplication.java   Giriş noktası
├── bootstrap/        Uygulama açılışında çalışan bileşenler (yönetici hesabı, demo veri)
├── config/           @Configuration sınıfları: AppConfig, SecurityConfig, OpenApiConfig, PmsProperties
├── domain/           JPA entity'leri ve enum'lar
├── dto/              Form nesneleri, arama kriterleri, sonuç nesneleri
├── event/            Uygulama olayları ve olay dinleyicileri
├── exception/        NotFoundException, BusinessException
├── repository/       Spring Data JPA arayüzleri
├── service/          Servis arayüzleri
│   ├── impl/         Servis implementasyonları
│   ├── leave/        İzin politikaları (Strategy deseni)
│   ├── mapper/       Form ↔ entity dönüşümü
│   ├── notification/ Bildirim servisleri (çoklu implementasyon)
│   └── spec/         Dinamik sorgu koşulları (JPA Specification)
├── validation/       @TcKimlikNo anotasyonu ve doğrulayıcısı
└── web/
    ├── controller/   Thymeleaf sayfa controller'ları
    └── api/          REST API controller'ları ve DTO'ları

src/main/resources
├── application.yml, application-dev.yml, application-prod.yml
├── db/migration/     Flyway SQL betikleri
├── templates/        Thymeleaf şablonları
└── static/css/       Stil dosyası
```

---

## Veritabanı

Şema [V1__init_schema.sql](src/main/resources/db/migration/V1__init_schema.sql) dosyasında tanımlıdır ve Flyway tarafından otomatik uygulanır. Hibernate şemayı değiştirmez, sadece entity'lerle uyumunu doğrular (`ddl-auto: validate`).

```mermaid
erDiagram
    departments ||--o{ departments : "üst departman"
    departments ||--o{ positions : ""
    departments ||--o{ employees : ""
    positions ||--o{ employees : ""
    employees ||--o| departments : "yönetici"
    employees ||--o{ assignment_history : ""
    employees ||--o{ leave_records : ""
    employees ||--o| terminations : ""
    employees ||--o{ employee_documents : ""
    employees ||--o| app_users : ""
```

| Tablo | İçerik |
|---|---|
| `departments` | Departmanlar (hiyerarşik, yönetici atamalı) |
| `positions` | Görev tanımları ve maaş aralıkları |
| `employees` | Personel özlük bilgileri, güncel departman/görev/maaş, durum, soft delete bayrağı |
| `assignment_history` | İşe giriş, terfi, transfer ve maaş değişikliği geçmişi |
| `leave_records` | İzin kayıtları |
| `terminations` | İşten ayrılış kayıtları |
| `employee_documents` | Yüklenen belgelerin bilgileri (dosyalar `data/uploads` klasöründe) |
| `app_users` | Kullanıcı hesapları ve rolleri |
| `audit_logs` | Denetim kayıtları |

---

## İş Kuralları

| İzin türü | Gün hesabı | Kural |
|---|---|---|
| Yıllık İzin | İş günü | Kıdeme göre hak (1-5 yıl: 14, 5-15 yıl: 20, 15+ yıl: 26 gün). 1 yılı doldurmayana verilmez. Yıl sonunu aşamaz. |
| Hastalık İzni (Rapor) | Takvim günü | Sınır yok |
| Mazeret İzni | İş günü | Yılda en fazla 5 gün |
| Evlilik İzni | İş günü | Olay başına en fazla 3 gün |
| Babalık İzni | İş günü | Sadece erkek personel, en fazla 5 gün |
| Vefat İzni | İş günü | Olay başına en fazla 3 gün |
| Doğum İzni | Takvim günü | Sadece kadın personel, en fazla 112 gün |
| Ücretsiz İzin | Takvim günü | Sınır yok, yıllık izinden düşülmez |

Tüm izin türleri için ortak kurallar:

- Ayrılmış personele izin girilemez.
- İzin, işe giriş tarihinden önce başlayamaz.
- Aynı personelin geçerli izinleri çakışamaz.

Süre ve sınırlar `application.yml` içindeki `pms.leave` ayarlarından değiştirilebilir.

---

## Testler

```bash
./mvnw test
```

| Test sınıfı | Tür | Kapsam |
|---|---|---|
| `TcKimlikNoValidatorTest` | Birim | T.C. Kimlik No algoritması |
| `PmsPropertiesTest` | Birim | Kıdeme göre yıllık izin hakkı |
| `AnnualLeavePolicyTest` | Birim (Mockito) | İş günü hesabı, bakiye ve kıdem kontrolleri |
| `LeavePolicyRegistryTest` | Birim | Eksik veya tekrarlanan politika kontrolü |
| `LeaveServiceImplTest` | Birim (Mockito, `@InjectMocks`) | Strateji kullanımı, çakışma kontrolü, olay yayınlama |
| `EmployeeServiceImplTest` | Birim (elle constructor injection) | Sicil no, görev geçmişi, maaş aralığı, benzersizlik |
| `DependencyInjectionContextTest` | Entegrasyon | `@Primary`, `@Qualifier`, `@Profile`, List enjeksiyonu, singleton |
| `SecurityAccessTest` | Entegrasyon (MockMvc) | Rol bazlı erişim ve API kimlik doğrulaması |

Testler, bellek içi H2 veritabanı kullanan `test` profiliyle çalışır.

---

## Basitleştirmeler

Okul projesi kapsamında bilinçli olarak yapılan basitleştirmeler:

- İş günü hesabında sadece hafta sonları düşülür; resmi tatiller dikkate alınmaz.
- Kullanılmayan yıllık izin bir sonraki yıla devretmez.
- Varsayılan yönetici parolası (`admin123`) demo amaçlıdır; gerçek kullanımda ilk girişte değiştirilmelidir.
