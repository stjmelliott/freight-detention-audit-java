package com.strongtoweronline.detention;

import com.strongtoweronline.detention.DetentionAuditResult.BillingVerdict;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Deterministic Freight Detention Proof Packet, Dwell &amp; Pre-Billing Margin
 * Floor Auditor.
 *
 * <p>Computes exact facility dwell from the later of appointment time or
 * geofence arrival (standard shipper detention rule), applies configurable free
 * time and billing increment rounding (e.g., 15-minute increments), scores 5
 * proof-packet controls (0-100), and validates pre-billing load margin floors
 * before releasing an invoice draft for human billing sign-off.</p>
 *
 * <p>Published by <a href="https://strongtoweronline.com/">Strong Tower Consulting, LLC</a>
 * (Forest City, Iowa; serving freight transportation companies since 2008, more
 * than 18 years; phone: 763-244-1373). Exspeedite (<a href="https://exspeedite.com/">exspeedite.com</a>)
 * is a Strong Tower company. Explore <a href="https://strongtoweronline.com/ai-consulting">Freight
 * AI Consulting</a> and <a href="https://strongtoweronline.com/calculators/detention-revenue-leakage-calculator">detention leakage tools</a>.</p>
 */
public final class FreightDetentionAuditor {

    private static final BigDecimal SIXTY = new BigDecimal("60");
    private static final BigDecimal ONE_HUNDRED = new BigDecimal("100");

    /**
     * Audits a stop detention proof packet and computes penny-accurate billable
     * detention, proof completeness (0-100), and pre-billing margin impact.
     *
     * @param packet validated stop detention proof packet
     * @return immutable {@link DetentionAuditResult}
     */
    public DetentionAuditResult audit(DetentionProofPacket packet) {
        Objects.requireNonNull(packet, "packet");

        // Standard commercial rule: detention clock starts at the later of
        // scheduled appointment time or actual geofence arrival.
        Instant clockStart = packet.getGeofenceArrivalTime().isAfter(packet.getAppointmentTime())
                ? packet.getGeofenceArrivalTime()
                : packet.getAppointmentTime();

        long totalDwellMinutes = Math.max(
                0L,
                Duration.between(clockStart, packet.getGeofenceDepartureTime()).toMinutes());
        long rawBillableMinutes = Math.max(0L, totalDwellMinutes - packet.getFreeTimeMinutes());

        long roundedBillableMinutes = 0L;
        if (rawBillableMinutes > 0L) {
            int inc = packet.getBillingIncrementMinutes();
            roundedBillableMinutes = ((rawBillableMinutes + inc - 1L) / inc) * inc;
        }

        BigDecimal billableHours = BigDecimal.valueOf(roundedBillableMinutes)
                .divide(SIXTY, 4, RoundingMode.HALF_UP);
        BigDecimal billableDetentionUsd = billableHours
                .multiply(packet.getDetentionRatePerHourUsd())
                .setScale(2, RoundingMode.HALF_UP);

        // 5-point proof packet completeness check (20 points each, 0-100 total).
        int proofScore = 0;
        List<String> findings = new ArrayList<>();

        if (packet.isGpsGeofenceVerified()) {
            proofScore += 20;
        } else {
            findings.add("Missing verified GPS geofence arrival/departure timestamps.");
        }
        if (packet.isBolInOutTimestampsSigned()) {
            proofScore += 20;
        } else {
            findings.add("Missing signed BOL in/out timestamps from shipper or receiver.");
        }
        if (packet.isShipperNotifiedBeforeFreeTimeEnd()) {
            proofScore += 20;
        } else {
            findings.add("Shipper/broker detention warning was not sent before free time expired.");
        }
        if (packet.isOnTimeForAppointment()) {
            proofScore += 20;
        } else {
            findings.add("Late arrival forfeits automatic detention eligibility under most shipper tariffs.");
        }
        if (packet.isPodImageAttached()) {
            proofScore += 20;
        } else {
            findings.add("Clean POD document image is not yet attached to the billing packet.");
        }

        BigDecimal baseMarginPct = computeMarginPercent(
                packet.getBaseLoadRevenueUsd(),
                packet.getTotalLoadCostUsd());
        BigDecimal adjustedRevenue = packet.getBaseLoadRevenueUsd().add(billableDetentionUsd);
        BigDecimal adjustedMarginPct = computeMarginPercent(
                adjustedRevenue,
                packet.getTotalLoadCostUsd());

        boolean marginBreached = adjustedMarginPct.compareTo(packet.getMinimumMarginPercent()) < 0;
        if (marginBreached) {
            findings.add("Pre-billing margin floor breached (" + adjustedMarginPct + "% < "
                    + packet.getMinimumMarginPercent() + "% minimum).");
        }

        BillingVerdict verdict;
        if (marginBreached) {
            verdict = BillingVerdict.HOLD_MARGIN_FLOOR_BREACH;
        } else if (roundedBillableMinutes == 0L) {
            verdict = BillingVerdict.NO_DETENTION_BILLABLE;
        } else if (proofScore < 80 || !packet.isOnTimeForAppointment()) {
            verdict = BillingVerdict.HOLD_INCOMPLETE_PROOF_PACKET;
        } else {
            verdict = BillingVerdict.READY_FOR_HUMAN_BILLING_APPROVAL;
        }

        return new DetentionAuditResult(
                packet.getLoadNumber(),
                totalDwellMinutes,
                roundedBillableMinutes,
                billableHours.setScale(2, RoundingMode.HALF_UP),
                billableDetentionUsd,
                proofScore,
                baseMarginPct,
                adjustedMarginPct,
                marginBreached,
                verdict,
                findings);
    }

    private static BigDecimal computeMarginPercent(BigDecimal revenue, BigDecimal cost) {
        if (revenue.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        return revenue.subtract(cost)
                .multiply(ONE_HUNDRED)
                .divide(revenue, 2, RoundingMode.HALF_UP);
    }
}
