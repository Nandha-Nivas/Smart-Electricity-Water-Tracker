package tracker.model;

/**
 * Unit 1: Class, Object, Encapsulation (private fields, constructors, getters/setters)
 * Represents a household account in the system.
 */
public class User {

    private int userId;
    private String fullName;
    private String meterNumber;
    private String address;
    private int householdSize;

    public User() {
    }

    public User(int userId, String fullName, String meterNumber, String address, int householdSize) {
        this.userId = userId;
        this.fullName = fullName;
        this.meterNumber = meterNumber;
        this.address = address;
        this.householdSize = householdSize;
    }

    public User(String fullName, String meterNumber, String address, int householdSize) {
        this.fullName = fullName;
        this.meterNumber = meterNumber;
        this.address = address;
        this.householdSize = householdSize;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getMeterNumber() {
        return meterNumber;
    }

    public void setMeterNumber(String meterNumber) {
        this.meterNumber = meterNumber;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public int getHouseholdSize() {
        return householdSize;
    }

    public void setHouseholdSize(int householdSize) {
        this.householdSize = householdSize;
    }

    @Override
    public String toString() {
        return fullName + " (" + meterNumber + ")";
    }
}
