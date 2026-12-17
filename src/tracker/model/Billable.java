package tracker.model;

/**
 * Unit 1: Interface
 * Defines the common contract for calculating bills and returning unit names
 * across different utilities (Electricity, Water).
 */
public interface Billable {

    double calculateBill(double units);

    String getUnitName();
}
