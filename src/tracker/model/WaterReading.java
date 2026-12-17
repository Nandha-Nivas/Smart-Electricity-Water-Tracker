package tracker.model;

import java.time.LocalDate;

/**
 * Unit 1: Inheritance (extends MeterReading)
 * Unit 2: Method Overriding (overrides getExtraDetails)
 *
 * Represents a water meter reading with household family member count.
 */
public class WaterReading extends MeterReading {

    private int familyMembers;

    public WaterReading() {
        super();
        setUtilityType("Water");
    }

    public WaterReading(int readingId, int userId, String billingMonth, LocalDate readingDate,
                        double previousReading, double currentReading, double unitsConsumed,
                        int familyMembers, String remarks) {
        super(readingId, userId, "Water", billingMonth, readingDate,
              previousReading, currentReading, unitsConsumed, remarks);
        this.familyMembers = familyMembers;
    }

    public int getFamilyMembers() {
        return familyMembers;
    }

    public void setFamilyMembers(int familyMembers) {
        this.familyMembers = familyMembers;
    }

    @Override
    public String getExtraDetails() {
        return "Family: " + familyMembers + " members";
    }
}
