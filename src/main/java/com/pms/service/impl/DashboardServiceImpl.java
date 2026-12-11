package com.pms.service.impl;

import com.pms.domain.Department;
import com.pms.domain.Employee;
import com.pms.domain.EmploymentStatus;
import com.pms.domain.LeaveRecord;
import com.pms.domain.LeaveStatus;
import com.pms.domain.LeaveType;
import com.pms.domain.Termination;
import com.pms.dto.DashboardStats;
import com.pms.repository.DepartmentRepository;
import com.pms.repository.EmployeeRepository;
import com.pms.repository.LeaveRecordRepository;
import com.pms.repository.TerminationRepository;
import com.pms.service.DashboardService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.time.MonthDay;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class DashboardServiceImpl implements DashboardService {

    private static final DateTimeFormatter MONTH_LABEL = DateTimeFormatter.ofPattern("MMM yy", Locale.forLanguageTag("tr"));
    private static final int BIRTHDAY_WINDOW_DAYS = 30;

    private final EmployeeRepository employeeRepository;
    private final DepartmentRepository departmentRepository;
    private final LeaveRecordRepository leaveRecordRepository;
    private final TerminationRepository terminationRepository;
    private final Clock clock;

    public DashboardServiceImpl(EmployeeRepository employeeRepository,
                                DepartmentRepository departmentRepository,
                                LeaveRecordRepository leaveRecordRepository,
                                TerminationRepository terminationRepository,
                                Clock clock) {
        this.employeeRepository = employeeRepository;
        this.departmentRepository = departmentRepository;
        this.leaveRecordRepository = leaveRecordRepository;
        this.terminationRepository = terminationRepository;
        this.clock = clock;
    }

    @Override
    public DashboardStats getStats() {
        LocalDate today = LocalDate.now(clock);
        LocalDate yearStart = today.withDayOfYear(1);
        LocalDate yearEnd = today.withMonth(12).withDayOfMonth(31);

        List<Employee> activeEmployees =
                employeeRepository.findByDeletedFalseAndStatusOrderByFirstNameAscLastNameAsc(EmploymentStatus.ACTIVE);
        List<LeaveRecord> onLeaveToday = leaveRecordRepository.findActiveOn(LeaveStatus.ACTIVE, today);

        // Son 12 ayın işe giriş ve ayrılış sayıları
        YearMonth firstMonth = YearMonth.from(today).minusMonths(11);
        LocalDate rangeStart = firstMonth.atDay(1);
        Map<YearMonth, Long> hiresByMonth = employeeRepository.findByDeletedFalseAndHireDateBetween(rangeStart, today)
                .stream().collect(Collectors.groupingBy(e -> YearMonth.from(e.getHireDate()), Collectors.counting()));
        List<Termination> recentTerminations = terminationRepository.findByTerminationDateBetween(rangeStart, today);
        Map<YearMonth, Long> terminationsByMonth = recentTerminations.stream()
                .collect(Collectors.groupingBy(t -> YearMonth.from(t.getTerminationDate()), Collectors.counting()));

        List<String> labels = new ArrayList<>();
        List<Long> hires = new ArrayList<>();
        List<Long> terminations = new ArrayList<>();
        for (int i = 0; i < 12; i++) {
            YearMonth month = firstMonth.plusMonths(i);
            labels.add(month.format(MONTH_LABEL));
            hires.add(hiresByMonth.getOrDefault(month, 0L));
            terminations.add(terminationsByMonth.getOrDefault(month, 0L));
        }

        long hiresThisYear = employeeRepository.findByDeletedFalseAndHireDateBetween(yearStart, yearEnd).size();

        return new DashboardStats(
                activeEmployees.size(),
                departmentRepository.findByActiveTrueOrderByNameAsc().size(),
                onLeaveToday.size(),
                terminationRepository.findByTerminationDateBetween(yearStart, yearEnd).size(),
                hiresThisYear,
                employeesByDepartment(),
                leaveDaysByType(yearStart, yearEnd),
                labels, hires, terminations,
                onLeaveToday,
                upcomingBirthdays(activeEmployees, today));
    }

    private Map<String, Long> employeesByDepartment() {
        Map<Long, String> names = departmentRepository.findAll().stream()
                .collect(Collectors.toMap(Department::getId, Department::getName));
        Map<String, Long> result = new LinkedHashMap<>();
        employeeRepository.countByDepartment(EmploymentStatus.ACTIVE).stream()
                .sorted(Comparator.comparing((Object[] row) -> (Long) row[1]).reversed())
                .forEach(row -> result.put(names.get((Long) row[0]), (Long) row[1]));
        return result;
    }

    private Map<String, Long> leaveDaysByType(LocalDate from, LocalDate to) {
        Map<String, Long> result = new LinkedHashMap<>();
        leaveRecordRepository.sumDaysByType(LeaveStatus.ACTIVE, from, to)
                .forEach(row -> result.put(((LeaveType) row[0]).getLabel(), ((Number) row[1]).longValue()));
        return result;
    }

    /** Önümüzdeki 30 gün içinde doğum günü olan personeller (en yakından uzağa). */
    private List<Employee> upcomingBirthdays(List<Employee> employees, LocalDate today) {
        Function<Employee, Long> daysUntilBirthday = e -> {
            MonthDay birthday = MonthDay.from(e.getBirthDate());
            LocalDate next = birthday.atYear(today.getYear());
            if (next.isBefore(today)) {
                next = birthday.atYear(today.getYear() + 1);
            }
            return ChronoUnit.DAYS.between(today, next);
        };
        return employees.stream()
                .filter(e -> daysUntilBirthday.apply(e) <= BIRTHDAY_WINDOW_DAYS)
                .sorted(Comparator.comparing(daysUntilBirthday))
                .limit(6)
                .toList();
    }
}
