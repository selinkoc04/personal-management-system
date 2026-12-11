package com.pms.repository;

import com.pms.domain.LeaveRecord;
import com.pms.domain.LeaveStatus;
import com.pms.domain.LeaveType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface LeaveRecordRepository extends JpaRepository<LeaveRecord, Long>, JpaSpecificationExecutor<LeaveRecord> {

    @Override
    @EntityGraph(attributePaths = {"employee", "employee.department"})
    Page<LeaveRecord> findAll(Specification<LeaveRecord> spec, Pageable pageable);

    @EntityGraph(attributePaths = {"employee"})
    Optional<LeaveRecord> findWithEmployeeById(Long id);

    List<LeaveRecord> findByEmployeeIdOrderByStartDateDesc(Long employeeId);

    List<LeaveRecord> findByEmployeeIdAndStatusAndEndDateGreaterThan(Long employeeId, LeaveStatus status, LocalDate date);

    /** Belirli türdeki geçerli izinlerin, tarih aralığında başlayanlarının toplam gün sayısı. */
    @Query("""
            select coalesce(sum(l.dayCount), 0) from LeaveRecord l
            where l.employee.id = :employeeId and l.leaveType = :type and l.status = :status
              and l.startDate between :from and :to
            """)
    long sumDays(@Param("employeeId") Long employeeId, @Param("type") LeaveType type,
                 @Param("status") LeaveStatus status, @Param("from") LocalDate from, @Param("to") LocalDate to);

    /** Verilen tarih aralığıyla çakışan geçerli izin var mı? */
    @Query("""
            select count(l) > 0 from LeaveRecord l
            where l.employee.id = :employeeId and l.status = :status
              and l.startDate <= :end and l.endDate >= :start
            """)
    boolean existsOverlapping(@Param("employeeId") Long employeeId, @Param("status") LeaveStatus status,
                              @Param("start") LocalDate start, @Param("end") LocalDate end);

    /** Verilen günde izinde olan personeller. */
    @EntityGraph(attributePaths = {"employee", "employee.department"})
    @Query("""
            select l from LeaveRecord l
            where l.status = :status and l.startDate <= :date and l.endDate >= :date
              and l.employee.deleted = false
            order by l.endDate
            """)
    List<LeaveRecord> findActiveOn(@Param("status") LeaveStatus status, @Param("date") LocalDate date);

    /** İzin türü bazında toplam gün: [LeaveType, sum] */
    @Query("""
            select l.leaveType, sum(l.dayCount) from LeaveRecord l
            where l.status = :status and l.startDate between :from and :to
            group by l.leaveType
            """)
    List<Object[]> sumDaysByType(@Param("status") LeaveStatus status,
                                 @Param("from") LocalDate from, @Param("to") LocalDate to);
}
