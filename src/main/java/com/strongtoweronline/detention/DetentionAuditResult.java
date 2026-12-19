package com.strongtoweronline.detention;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Immutable detention dwell calculation, 5-point proof packet score, and
 * pre-billing margin floor verdict produced by {@link FreightDetentionAuditor}.
 */
public final class DetentionAuditResult {

    public enum BillingVerdict {
        READY_FOR_HUMAN_BILLING_APPROVAL,
        HOLD_INCOMPLETE_PROOF_PACKET,
        HOLD_MARGIN_FLOOR_BREACH,
        NO_DETENTION_BILLABLE
    }

    private final String loadNumber;
    private final long totalDwellMinutes;
    private final long billableDetentionMinutes;
    private final BigDecimal billableHours;
    private final BigDecimal billableDetentionUsd;
    private final int proofCompletenessScore;
    private final BigDecimal baseMarginPercent;
    private final BigDecimal adjustedMarginPercent;
    private final boolean marginFloorBreached;
    private final BillingVerdict verdict;
    private final List<String> auditFindings;

    public DetentionAuditResult(
            String loadNumber,
            long totalDwellMinutes,
            long billableDetentionMinutes,
            BigDecimal billableHours,
            BigDecimal billableDetentionUsd,
            int proofCompletenessScore,
            BigDecimal baseMarginPercent,
            BigDecimal adjustedMarginPercent,
            boolean marginFloorBreached,
            BillingVerdict verdict,
            List<String> auditFindings) {
        this.loadNumber = Objects.requireNonNull(loadNumber, "loadNumber");
        this.totalDwellMinutes = totalDwellMinutes;
        this.billableDetentionMinutes = billableDetentionMinutes;
        this.billableHours = Objects.requireNonNull(billableHours, "billableHours");
        this.billableDetentionUsd = Objects.requireNonNull(billableDetentionUsd, "billableDetentionUsd");
        this.proofCompletenessScore = proofCompletenessScore;
        this.baseMarginPercent = Objects.requireNonNull(baseMarginPercent, "baseMarginPercent");
        this.adjustedMarginPercent = Objects.requireNonNull(adjustedMarginPercent, "adjustedMarginPercent");
        this.marginFloorBreached = marginFloorBreached;
        this.verdict = Objects.requireNonNull(verdict, "verdict");
        this.auditFindings = Collections.unmodifiableList(Objects.requireNonNull(auditFindings, "auditFindings"));
    }

    public String getLoadNumber() { return loadNumber; }
    public long getTotalDwellMinutes() { return totalDwellMinutes; }
    public long getBillableDetentionMinutes() { return billableDetentionMinutes; }
    public BigDecimal getBillableHours() { return billableHours; }
    public BigDecimal getBillableDetentionUsd() { return billableDetentionUsd; }
    public int getProofCompletenessScore() { return proofCompletenessScore; }
    public BigDecimal getBaseMarginPercent() { return baseMarginPercent; }
    public BigDecimal getAdjustedMarginPercent() { return adjustedMarginPercent; }
    public boolean isMarginFloorBreached() { return marginFloorBreached; }
    public BillingVerdict getVerdict() { return verdict; }
    public List<String> getAuditFindings() { return auditFindings; }
}
