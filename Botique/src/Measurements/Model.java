
package Measurements;

import java.time.LocalDate;

public class Model {

    private int measurementId;
    private int customerId;
    private String customerName;
    private LocalDate measurementDate;

    private double bust;
    private double waist;
    private double hip;
    private double shoulder;
    private double sleeve;
    private double armhole;
    private double neck;
    private double length;

    private String notes;

    public Model() {
    }

    public Model(int measurementId, int customerId, String customerName,
                 LocalDate measurementDate, double bust, double waist,
                 double hip, double shoulder, double sleeve,
                 double armhole, double neck, double length, String notes) {

        this.measurementId = measurementId;
        this.customerId = customerId;
        this.customerName = customerName;
        this.measurementDate = measurementDate;
        this.bust = bust;
        this.waist = waist;
        this.hip = hip;
        this.shoulder = shoulder;
        this.sleeve = sleeve;
        this.armhole = armhole;
        this.neck = neck;
        this.length = length;
        this.notes = notes;
    }

    // Getters and Setters

    public int getMeasurementId() { return measurementId; }
    public void setMeasurementId(int measurementId) { this.measurementId = measurementId; }

    public int getCustomerId() { return customerId; }
    public void setCustomerId(int customerId) { this.customerId = customerId; }

    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }

    public LocalDate getMeasurementDate() { return measurementDate; }
    public void setMeasurementDate(LocalDate measurementDate) { this.measurementDate = measurementDate; }

    public double getBust() { return bust; }
    public void setBust(double bust) { this.bust = bust; }

    public double getWaist() { return waist; }
    public void setWaist(double waist) { this.waist = waist; }

    public double getHip() { return hip; }
    public void setHip(double hip) { this.hip = hip; }

    public double getShoulder() { return shoulder; }
    public void setShoulder(double shoulder) { this.shoulder = shoulder; }

    public double getSleeve() { return sleeve; }
    public void setSleeve(double sleeve) { this.sleeve = sleeve; }

    public double getArmhole() { return armhole; }
    public void setArmhole(double armhole) { this.armhole = armhole; }

    public double getNeck() { return neck; }
    public void setNeck(double neck) { this.neck = neck; }

    public double getLength() { return length; }
    public void setLength(double length) { this.length = length; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
}
