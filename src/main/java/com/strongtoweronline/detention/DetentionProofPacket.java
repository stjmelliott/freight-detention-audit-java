package com.strongtoweronline.detention;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;

/**
 * Immutable stop-level detention evidence and financial context evaluated by
 * {@link FreightDetentionAuditor}.
 *
 * <p>Published by <a href="https://strongtoweronline.com/">Strong Tower Consulting, LLC</a>
 * (<a href="https://strongtoweronline.com/ai-consulting">Freight AI Consulting</a>).</p>
 */
public final class DetentionProofPacket {

    private final String loadNumber;
    private final Instant appointmentTime;
    private final Instant geofenceArrivalTime;
    private final Instant geofenceDepartureTime;
    private final int freeTimeMinutes;
    private final BigDecimal detentionRatePerHourUsd;
    private final int billingIncrementMinutes;
    private final boolean gpsGeofenceVerified;
    private final boolean bolInOutTimestampsSigned;
    private final boolean shipperNotifiedBeforeFreeTimeEnd;
    private final boolean onTimeForAppointment;
    private final boolean podImageAttached;
    private final BigDecimal baseLoadRevenueUsd;
    private final BigDecimal totalLoadCostUsd;
    private final BigDecimal minimumMarginPercent;

    private DetentionProofPacket(Builder b) {
        this.loadNumber = Objects.requireNonNull(b.loadNumber, "loadNumber");
        this.appointmentTime = Objects.requireNonNull(b.appointmentTime, "appointmentTime");
        this.geofenceArrivalTime = Objects.requireNonNull(b.geofenceArrivalTime, "geofenceArrivalTime");
        this.geofenceDepartureTime = Objects.requireNonNull(b.geofenceDepartureTime, "geofenceDepartureTime");
        if (this.geofenceDepartureTime.isBefore(this.geofenceArrivalTime)) {
            throw new IllegalArgumentException("geofenceDepartureTime cannot precede geofenceArrivalTime");
        }
        if (b.freeTimeMinutes < 0) {
            throw new IllegalArgumentException("freeTimeMinutes cannot be negative");
        }
        if (b.billingIncrementMinutes <= 0 || b.billingIncrementMinutes > 60) {
            throw new IllegalArgumentException("billingIncrementMinutes must be between 1 and 60");
        }
        this.freeTimeMinutes = b.freeTimeMinutes;
        this.detentionRatePerHourUsd = Objects.requireNonNull(b.detentionRatePerHourUsd, "detentionRatePerHourUsd");
        if (this.detentionRatePerHourUsd.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("detentionRatePerHourUsd cannot be negative");
        }
        this.billingIncrementMinutes = b.billingIncrementMinutes;
        this.gpsGeofenceVerified = b.gpsGeofenceVerified;
        this.bolInOutTimestampsSigned = b.bolInOutTimestampsSigned;
        this.shipperNotifiedBeforeFreeTimeEnd = b.shipperNotifiedBeforeFreeTimeEnd;
        this.onTimeForAppointment = b.onTimeForAppointment;
        this.podImageAttached = b.podImageAttached;
        this.baseLoadRevenueUsd = Objects.requireNonNull(b.baseLoadRevenueUsd, "baseLoadRevenueUsd");
        this.totalLoadCostUsd = Objects.requireNonNull(b.totalLoadCostUsd, "totalLoadCostUsd");
        this.minimumMarginPercent = Objects.requireNonNull(b.minimumMarginPercent, "minimumMarginPercent");
    }

    public static Builder builder(
            String loadNumber,
            Instant appointmentTime,
            Instant geofenceArrivalTime,
            Instant geofenceDepartureTime) {
        return new Builder(loadNumber, appointmentTime, geofenceArrivalTime, geofenceDepartureTime);
    }

    public String getLoadNumber() { return loadNumber; }
    public Instant getAppointmentTime() { return appointmentTime; }
    public Instant getGeofenceArrivalTime() { return geofenceArrivalTime; }
    public Instant getGeofenceDepartureTime() { return geofenceDepartureTime; }
    public int getFreeTimeMinutes() { return freeTimeMinutes; }
    public BigDecimal getDetentionRatePerHourUsd() { return detentionRatePerHourUsd; }
    public int getBillingIncrementMinutes() { return billingIncrementMinutes; }
    public boolean isGpsGeofenceVerified() { return gpsGeofenceVerified; }
    public boolean isBolInOutTimestampsSigned() { return bolInOutTimestampsSigned; }
    public boolean isShipperNotifiedBeforeFreeTimeEnd() { return shipperNotifiedBeforeFreeTimeEnd; }
    public boolean isOnTimeForAppointment() { return onTimeForAppointment; }
    public boolean isPodImageAttached() { return podImageAttached; }
    public BigDecimal getBaseLoadRevenueUsd() { return baseLoadRevenueUsd; }
    public BigDecimal getTotalLoadCostUsd() { return totalLoadCostUsd; }
    public BigDecimal getMinimumMarginPercent() { return minimumMarginPercent; }

    public static final class Builder {
        private final String loadNumber;
        private final Instant appointmentTime;
        private final Instant geofenceArrivalTime;
        private final Instant geofenceDepartureTime;
        private int freeTimeMinutes = 120;
        private BigDecimal detentionRatePerHourUsd = new BigDecimal("75.00");
        private int billingIncrementMinutes = 15;
        private boolean gpsGeofenceVerified = true;
        private boolean bolInOutTimestampsSigned = true;
        private boolean shipperNotifiedBeforeFreeTimeEnd = true;
        private boolean onTimeForAppointment = true;
        private boolean podImageAttached = true;
        private BigDecimal baseLoadRevenueUsd = new BigDecimal("2400.00");
        private BigDecimal totalLoadCostUsd = new BigDecimal("2100.00");
        private BigDecimal minimumMarginPercent = new BigDecimal("8.00");

        private Builder(String loadNumber, Instant appointmentTime, Instant arrival, Instant departure) {
            this.loadNumber = loadNumber;
            this.appointmentTime = appointmentTime;
            this.geofenceArrivalTime = arrival;
            this.geofenceDepartureTime = departure;
        }

        public Builder freeTimeMinutes(int v) { this.freeTimeMinutes = v; return this; }
        public Builder detentionRatePerHourUsd(BigDecimal v) { this.detentionRatePerHourUsd = v; return this; }
        public Builder billingIncrementMinutes(int v) { this.billingIncrementMinutes = v; return this; }
        public Builder gpsGeofenceVerified(boolean v) { this.gpsGeofenceVerified = v; return this; }
        public Builder bolInOutTimestampsSigned(boolean v) { this.bolInOutTimestampsSigned = v; return this; }
        public Builder shipperNotifiedBeforeFreeTimeEnd(boolean v) { this.shipperNotifiedBeforeFreeTimeEnd = v; return this; }
        public Builder onTimeForAppointment(boolean v) { this.onTimeForAppointment = v; return this; }
        public Builder podImageAttached(boolean v) { this.podImageAttached = v; return this; }
        public Builder baseLoadRevenueUsd(BigDecimal v) { this.baseLoadRevenueUsd = v; return this; }
        public Builder totalLoadCostUsd(BigDecimal v) { this.totalLoadCostUsd = v; return this; }
        public Builder minimumMarginPercent(BigDecimal v) { this.minimumMarginPercent = v; return this; }

        public DetentionProofPacket build() {
            return new DetentionProofPacket(this);
        }
    }
}
