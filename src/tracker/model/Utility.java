package tracker.model;

/**
 * Unit 1: Abstract Class & Encapsulation
 * Unit 2: Method Overloading (calculateBill with 1, 2, and 3 parameters)
 *
 * Base class for ElectricityUtility and WaterUtility.
 */
public abstract class Utility implements Billable {

    protected String utilityName;
    protected double fixedCharge;

    public Utility(String utilityName, double fixedCharge) {
        this.utilityName = utilityName;
        this.fixedCharge = fixedCharge;
    }

    public String getUtilityName() {
        return utilityName;
    }

    public void setUtilityName(String utilityName) {
        this.utilityName = utilityName;
    }

    public double getFixedCharge() {
        return fixedCharge;
    }

    public void setFixedCharge(double fixedCharge) {
        this.fixedCharge = fixedCharge;
    }

    /**
     * Abstract method overridden by subclasses (ElectricityUtility / WaterUtility)
     * to calculate tiered slab bills (Unit 2: Method Overriding / Dynamic Dispatch).
     */
    @Override
    public abstract double calculateBill(double units);

    /**
     * Unit 2: Method Overloading #1
     * Calculates the bill using a custom flat rate per unit plus fixed charge.
     */
    public double calculateBill(double units, double customRatePerUnit) {
        if (units < 0) {
            return 0;
        }
        return (units * customRatePerUnit) + fixedCharge;
    }

    /**
     * Unit 2: Method Overloading #2
     * Calculates the bill using a custom rate per unit and applies a discount/subsidy percentage.
     */
    public double calculateBill(double units, double customRatePerUnit, double discountPercent) {
        double grossAmount = calculateBill(units, customRatePerUnit);
        double discountAmount = grossAmount * (discountPercent / 100.0);
        double finalAmount = grossAmount - discountAmount;
        if (finalAmount < 0) {
            return 0;
        }
        return finalAmount;
    }
}
