package tracker.model;

/**
 * Unit 1: Inheritance (extends Utility)
 * Unit 2: Method Overriding (overrides calculateBill and getUnitName)
 *
 * Calculates water bills using 3 consumption slabs (in Kiloliters - kL).
 */
public class WaterUtility extends Utility {

    private double slab1Rate; // 0 to 15 kL
    private double slab2Rate; // 16 to 30 kL
    private double slab3Rate; // Above 30 kL

    public WaterUtility() {
        super("Water", 30.0);
        this.slab1Rate = 12.0;
        this.slab2Rate = 20.0;
        this.slab3Rate = 30.0;
    }

    public WaterUtility(double slab1Rate, double slab2Rate, double slab3Rate, double fixedCharge) {
        super("Water", fixedCharge);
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

        double waterCharge = 0;

        if (units <= 15) {
            waterCharge = units * slab1Rate;
        } else if (units <= 30) {
            waterCharge = (15 * slab1Rate) + ((units - 15) * slab2Rate);
        } else {
            waterCharge = (15 * slab1Rate) + (15 * slab2Rate) + ((units - 30) * slab3Rate);
        }

        return Math.round((waterCharge + fixedCharge) * 100.0) / 100.0;
    }

    @Override
    public String getUnitName() {
        return "kL";
    }
}
