
package Tailoring;

import java.time.LocalDate;

public class Model {

    // Tailoring task fields
    private int taskId;
    private int orderId;
    private int customerId;
    private int measurementId;
    private int tailorId;

    private String customerName;
    private String garmentType;
    private String tailorName;

    private LocalDate startDate;
    private LocalDate deliveryDate;

    private String workStatus;
    private String workNotes;

    // Tailor management fields
    private String phone;
    private String status;

    public Model() {
    }

    // Existing tailoring task constructor
    public Model(int taskId, int orderId, int customerId,
                 int measurementId, int tailorId,
                 String customerName, String garmentType,
                 String tailorName, LocalDate startDate,
                 LocalDate deliveryDate, String workStatus,
                 String workNotes) {

        this.taskId = taskId;
        this.orderId = orderId;
        this.customerId = customerId;
        this.measurementId = measurementId;
        this.tailorId = tailorId;
        this.customerName = customerName;
        this.garmentType = garmentType;
        this.tailorName = tailorName;
        this.startDate = startDate;
        this.deliveryDate = deliveryDate;
        this.workStatus = workStatus;
        this.workNotes = workNotes;
    }

    // Getters and Setters

    public int getTaskId() {
        return taskId;
    }

    public void setTaskId(int taskId) {
        this.taskId = taskId;
    }

    public int getOrderId() {
        return orderId;
    }

    public void setOrderId(int orderId) {
        this.orderId = orderId;
    }

    public int getCustomerId() {
        return customerId;
    }

    public void setCustomerId(int customerId) {
        this.customerId = customerId;
    }

    public int getMeasurementId() {
        return measurementId;
    }

    public void setMeasurementId(int measurementId) {
        this.measurementId = measurementId;
    }

    public int getTailorId() {
        return tailorId;
    }

    public void setTailorId(int tailorId) {
        this.tailorId = tailorId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String getGarmentType() {
        return garmentType;
    }

    public void setGarmentType(String garmentType) {
        this.garmentType = garmentType;
    }

    public String getTailorName() {
        return tailorName;
    }

    public void setTailorName(String tailorName) {
        this.tailorName = tailorName;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getDeliveryDate() {
        return deliveryDate;
    }

    public void setDeliveryDate(LocalDate deliveryDate) {
        this.deliveryDate = deliveryDate;
    }

    public String getWorkStatus() {
        return workStatus;
    }

    public void setWorkStatus(String workStatus) {
        this.workStatus = workStatus;
    }

    public String getWorkNotes() {
        return workNotes;
    }

    public void setWorkNotes(String workNotes) {
        this.workNotes = workNotes;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
