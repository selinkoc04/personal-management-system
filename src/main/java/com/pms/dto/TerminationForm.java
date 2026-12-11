package com.pms.dto;

import com.pms.domain.TerminationReason;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

public class TerminationForm {

    @NotNull(message = "Ayrılış tarihi zorunludur")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate terminationDate;

    @NotNull(message = "Ayrılış nedenini seçiniz")
    private TerminationReason reason;

    @Size(max = 1000)
    private String description;

    private boolean eligibleForRehire = true;

    public LocalDate getTerminationDate() {
        return terminationDate;
    }

    public void setTerminationDate(LocalDate terminationDate) {
        this.terminationDate = terminationDate;
    }

    public TerminationReason getReason() {
        return reason;
    }

    public void setReason(TerminationReason reason) {
        this.reason = reason;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public boolean isEligibleForRehire() {
        return eligibleForRehire;
    }

    public void setEligibleForRehire(boolean eligibleForRehire) {
        this.eligibleForRehire = eligibleForRehire;
    }
}
