package com.pms.service;

import com.pms.domain.LeaveRecord;
import com.pms.domain.LeaveType;
import com.pms.dto.LeaveBalance;
import com.pms.dto.LeaveForm;
import com.pms.dto.LeaveSearchCriteria;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface LeaveService {

    Page<LeaveRecord> search(LeaveSearchCriteria criteria, Pageable pageable);

    LeaveRecord create(LeaveForm form);

    void cancel(Long id);

    List<LeaveRecord> findByEmployee(Long employeeId);

    LeaveBalance getAnnualBalance(Long employeeId, int year);

    List<LeaveRecord> findOnLeave(LocalDate date);

    /** Her izin türünün kural açıklaması (formda yardım metni olarak gösterilir). */
    Map<LeaveType, String> ruleDescriptions();
}
