package com.strongtoweronline.detention;

import com.strongtoweronline.detention.DetentionAuditResult.BillingVerdict;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FreightDetentionAuditorTest {

    private final FreightDetentionAuditor auditor = new FreightDetentionAuditor();

    @Test
    void completeProofPacketCalculatesExactDetentionAndApprovesForHumanBilling() {
        Instant appt = Instant.parse("2026-12-18T14:00:00Z");
        Instant arrive = Instant.parse("2026-12-18T13:45:00Z");
        Instant depart = Instant.parse("2026-12-18T18:10:00Z");

        DetentionProofPacket packet = DetentionProofPacket
                .builder("LD-90421", appt, arrive, depart)
                .freeTimeMinutes(120)
                .detentionRatePerHourUsd(new BigDecimal("80.00"))
                .billingIncrementMinutes(15)
                .baseLoadRevenueUsd(new BigDecimal("2400.00"))
                .totalLoadCostUsd(new BigDecimal("2100.00"))
                .minimumMarginPercent(new BigDecimal("10.00"))
                .build();

        DetentionAuditResult res = auditor.audit(packet);
        assertEquals(250L, res.getTotalDwellMinutes());
        assertEquals(135L, res.getBillableDetentionMinutes());
        assertEquals(new BigDecimal("2.25"), res.getBillableHours());
        assertEquals(new BigDecimal("180.00"), res.getBillableDetentionUsd());
        assertEquals(100, res.getProofCompletenessScore());
        assertFalse(res.isMarginFloorBreached());
        assertEquals(BillingVerdict.READY_FOR_HUMAN_BILLING_APPROVAL, res.getVerdict());
    }

    @Test
    void incompleteProofPacketHoldsDetentionClaim() {
        Instant appt = Instant.parse("2026-12-18T14:00:00Z");
        Instant depart = Instant.parse("2026-12-18T18:00:00Z");

        DetentionProofPacket packet = DetentionProofPacket
                .builder("LD-90422", appt, appt, depart)
                .gpsGeofenceVerified(false)
                .bolInOutTimestampsSigned(false)
                .build();

        DetentionAuditResult res = auditor.audit(packet);
        assertEquals(60, res.getProofCompletenessScore());
        assertEquals(BillingVerdict.HOLD_INCOMPLETE_PROOF_PACKET, res.getVerdict());
        assertEquals(2, res.getAuditFindings().size());
    }

    @Test
    void marginFloorBreachHoldsBilling() {
        Instant appt = Instant.parse("2026-12-18T14:00:00Z");
        Instant depart = Instant.parse("2026-12-18T15:30:00Z");

        DetentionProofPacket packet = DetentionProofPacket
                .builder("LD-90423", appt, appt, depart)
                .baseLoadRevenueUsd(new BigDecimal("2000.00"))
                .totalLoadCostUsd(new BigDecimal("1960.00"))
                .minimumMarginPercent(new BigDecimal("8.00"))
                .build();

        DetentionAuditResult res = auditor.audit(packet);
        assertTrue(res.isMarginFloorBreached());
        assertEquals(BillingVerdict.HOLD_MARGIN_FLOOR_BREACH, res.getVerdict());
    }
}
