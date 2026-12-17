package tracker.model;

import java.time.LocalDate;

/**
 * Unit 1: Encapsulation
 * Represents a generated utility bill linked to a meter reading.
 */
public class UtilityBill {

    private int billId;
    private int readingId;
    private int userId;
    private String utilityType;
    private String billingMonth;
    private double unitsConsumed;
    private double billAmount;
    private String paymentStatus;   // "UNPAID" or "PAID"
    private LocalDate generatedDate;

    public UtilityBill() {
    }

    public UtilityBill(int billId, int readingId, int userId, String utilityType,
                       String billingMonth, double unitsConsumed, double billAmount,
                       String paymentStatus, LocalDate generatedDate) {
        this.billId = billId;
        this.readingId = readingId;
        this.userId = userId;
        this.utilityType = utilityType;
        this.billingMonth = billingMonth;
        this.unitsConsumed = unitsConsumed;
        this.billAmount = billAmount;
        this.paymentStatus = paymentStatus;
        this.generatedDate = generatedDate;
    }

    public int getBillId() {
        return billId;
    }

    public void setBillId(int billId) {
        this.billId = billId;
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

    public double getUnitsConsumed() {
        return unitsConsumed;
    }

    public void setUnitsConsumed(double unitsConsumed) {
        this.unitsConsumed = unitsConsumed;
    }

    public double getBillAmount() {
        return billAmount;
    }

    public void setBillAmount(double billAmount) {
        this.billAmount = billAmount;
    }

    public String getPaymentStatus() {
        return paymentStatus;
    }

    public void setPaymentStatus(String paymentStatus) {
        this.paymentStatus = paymentStatus;
    }

    public LocalDate getGeneratedDate() {
        return generatedDate;
    }

    public void setGeneratedDate(LocalDate generatedDate) {
        this.generatedDate = generatedDate;
    }
}
