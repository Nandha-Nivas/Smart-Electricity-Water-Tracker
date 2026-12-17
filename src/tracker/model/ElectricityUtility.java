package tracker.model;

/**
 * Unit 1: Inheritance (extends Utility)
 * Unit 2: Method Overriding (overrides calculateBill and getUnitName)
 *
 * Calculates electricity bills using 3 consumption slabs (in kWh).
 */
public class ElectricityUtility extends Utility {

    private double slab1Rate; // 0 to 100 kWh
    private double slab2Rate; // 101 to 300 kWh
    private double slab3Rate; // Above 300 kWh

    public ElectricityUtility() {
        super("Electricity", 50.0);
        this.slab1Rate = 4.0;
        this.slab2Rate = 6.5;
        this.slab3Rate = 8.5;
    }

    public ElectricityUtility(double slab1Rate, double slab2Rate, double slab3Rate, double fixedCharge) {
        super("Electricity", fixedCharge);
        this.slab1Rate = slab1Rate;
        this.slab2Rate = slab2Rate;
        this.slab3Rate = slab3Rate;
    }

    public double getSlab1Rate() {
        return slab1Rate;
    }

    public void setSlab1Rate(double slab1Rate) {
        this.slab1Rate = slab1Rate;
    }

    public double getSlab2Rate() {
        return slab2Rate;
    }

    public void setSlab2Rate(double slab2Rate) {
        this.slab2Rate = slab2Rate;
    }

    public double getSlab3Rate() {
        return slab3Rate;
    }

    public void setSlab3Rate(double slab3Rate) {
        this.slab3Rate = slab3Rate;
    }

    @Override
    public double calculateBill(double units) {
        if (units <= 0) {
            return fixedCharge;
        }

        double energyCharge = 0;

        if (units <= 100) {
            energyCharge = units * slab1Rate;
        } else if (units <= 300) {
            energyCharge = (100 * slab1Rate) + ((units - 100) * slab2Rate);
        } else {
            energyCharge = (100 * slab1Rate) + (200 * slab2Rate) + ((units - 300) * slab3Rate);
        }

        return Math.round((energyCharge + fixedCharge) * 100.0) / 100.0;
    }

    @Override
    public String getUnitName() {
        return "kWh";
    }
}
