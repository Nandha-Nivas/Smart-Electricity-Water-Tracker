package tracker.model;

import java.time.LocalDate;

/**
 * Unit 1: Encapsulation & Inheritance Base Class
 * Unit 4: Implements Comparable<MeterReading> so Collections.sort() can sort readings by date.
 */
public class MeterReading implements Comparable<MeterReading> {

    private int readingId;
    private int userId;
    private String utilityType;     // "Electricity" or "Water"
    private String billingMonth;    // Format: YYYY-MM
    private LocalDate readingDate;
    private double previousReading;
    private double currentReading;
    private double unitsConsumed;
    private String remarks;

    public MeterReading() {
    }

    public MeterReading(int readingId, int userId, String utilityType, String billingMonth,
                        LocalDate readingDate, double previousReading, double currentReading,
                        double unitsConsumed, String remarks) {
        this.readingId = readingId;
        this.userId = userId;
        this.utilityType = utilityType;
        this.billingMonth = billingMonth;
        this.readingDate = readingDate;
        this.previousReading = previousReading;
        this.currentReading = currentReading;
        this.unitsConsumed = unitsConsumed;
        this.remarks = remarks;
    }

    public int getReadingId() {
        return readingId;
    }

    public void setReadingId(int readingId) {
        this.readingId = readingId;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getUtilityType() {
        return utilityType;
    }

    public void setUtilityType(String utilityType) {
        this.utilityType = utilityType;
    }

    public String getBillingMonth() {
        return billingMonth;
    }

    public void setBillingMonth(String billingMonth) {
        this.billingMonth = billingMonth;
    }

    public LocalDate getReadingDate() {
        return readingDate;
    }

    public void setReadingDate(LocalDate readingDate) {
        this.readingDate = readingDate;
    }

    public double getPreviousReading() {
        return previousReading;
    }

    public void setPreviousReading(double previousReading) {
        this.previousReading = previousReading;
    }

    public double getCurrentReading() {
        return currentReading;
    }

    public void setCurrentReading(double currentReading) {
        this.currentReading = currentReading;
    }

    public double getUnitsConsumed() {
        return unitsConsumed;
    }

    public void setUnitsConsumed(double unitsConsumed) {
        this.unitsConsumed = unitsConsumed;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }

    /**
     * Polymorphic helper overridden in ElectricityReading and WaterReading.
     */
    public String getExtraDetails() {
        return "-";
    }

    @Override
    public int compareTo(MeterReading other) {
        if (this.readingDate == null || other.readingDate == null) {
            return 0;
        }
        return this.readingDate.compareTo(other.readingDate);
    }
}
