package com.medicart.entity;

import com.medicart.exception.PrescriptionAlreadyVerifiedException;
import java.time.LocalDate;
import java.util.Set;

/** Prescription document metadata and one-time pharmacist decision. */
public class Prescription {
    private static final Set<String> VALID_STATUSES = Set.of("Pending", "Approved", "Rejected");
    private int prescriptionId;
    private int customerId;
    private Customer customer;
    private String documentPath;
    private String status;
    private Integer verifiedBy;
    private LocalDate verifiedOn;
    private LocalDate uploadedOn;

    public Prescription() {
        this(0, 0, "", null, null, LocalDate.now(), "Pending");
    }

    public Prescription(int id, int customerId, String path, Integer verifiedBy,
                        LocalDate verifiedOn, LocalDate uploadedOn, String status) {
        this.prescriptionId = id;
        this.customerId = customerId;
        this.documentPath = path;
        this.verifiedBy = verifiedBy;
        this.verifiedOn = verifiedOn;
        this.uploadedOn = uploadedOn;
        setStatus(status == null ? "Pending" : status);
    }

    public int getPrescriptionId() { return prescriptionId; }
    public void setPrescriptionId(int value) { prescriptionId = value; }
    public int getCustomerId() { return customerId; }
    public void setCustomerId(int value) { customerId = value; }
    public Customer getCustomer() { return customer; }
    public void setCustomer(Customer value) {
        if (value != null && value.getCustomerId() != customerId) {
            throw new IllegalArgumentException("Prescription customer reference does not match customerId.");
        }
        customer = value;
    }
    public String getDocumentPath() { return documentPath; }
    public void setDocumentPath(String value) { documentPath = value; }
    public Integer getVerifiedBy() { return verifiedBy; }
    public void setVerifiedBy(Integer value) { verifiedBy = value; }
    public LocalDate getVerifiedOn() { return verifiedOn; }
    public void setVerifiedOn(LocalDate value) { verifiedOn = value; }
    public LocalDate getUploadedOn() { return uploadedOn; }
    public void setUploadedOn(LocalDate value) { uploadedOn = value; }
    public String getStatus() { return status; }

    public void setStatus(String value) {
        String candidate = value == null ? "Pending" : value.trim();
        for (String valid : VALID_STATUSES) {
            if (valid.equalsIgnoreCase(candidate)) {
                status = valid;
                return;
            }
        }
        throw new IllegalArgumentException("Prescription status must be Pending, Approved or Rejected.");
    }

    public boolean isApproved() { return "Approved".equalsIgnoreCase(status); }

    public void approve(int reviewerId) {
        verifyReviewer(reviewerId);
        ensurePending();
        status = "Approved";
        verifiedBy = reviewerId;
        verifiedOn = LocalDate.now();
    }

    public void reject(int reviewerId) {
        verifyReviewer(reviewerId);
        ensurePending();
        status = "Rejected";
        verifiedBy = reviewerId;
        verifiedOn = LocalDate.now();
    }

    private void ensurePending() {
        if (!"Pending".equalsIgnoreCase(status)) {
            throw new PrescriptionAlreadyVerifiedException(
                    "Prescription already has status " + status);
        }
    }

    private void verifyReviewer(int reviewerId) {
        if (reviewerId <= 0) throw new IllegalArgumentException("Pharmacist ID must be positive.");
    }

    @Override
    public String toString() {
        return "Prescription " + prescriptionId + " customer=" + customerId
                + " status=" + status + " verifiedBy=" + verifiedBy + " verifiedOn=" + verifiedOn;
    }
}
