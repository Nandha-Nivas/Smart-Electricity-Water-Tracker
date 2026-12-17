package tracker.model;

import java.time.LocalDate;

/**
 * Unit 1: Inheritance (extends MeterReading)
 * Unit 2: Method Overriding (overrides getExtraDetails)
 *
 * Represents an electricity meter reading with connected load in kW.
 */
public class ElectricityReading extends MeterReading {

    private double loadKw;

    public ElectricityReading() {
        super();
        setUtilityType("Electricity");
    }

    public ElectricityReading(int readingId, int userId, String billingMonth, LocalDate readingDate,
                              double previousReading, double currentReading, double unitsConsumed,
                              double loadKw, String remarks) {
        super(readingId, userId, "Electricity", billingMonth, readingDate,
              previousReading, currentReading, unitsConsumed, remarks);
        this.loadKw = loadKw;
    }

    public double getLoadKw() {
        return loadKw;
    }

    public void setLoadKw(double loadKw) {
        this.loadKw = loadKw;
    }

    @Override
    public String getExtraDetails() {
        return "Load: " + loadKw + " kW";
    }
}
