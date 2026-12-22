package com.medicart.dao;

import com.medicart.entity.Prescription;
import com.medicart.exception.PrescriptionAlreadyVerifiedException;
import com.medicart.util.DBConnection;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class PrescriptionService implements IPrescriptionService {
    private static final CrudRepository<Prescription> REPOSITORY =
            new CrudRepository<>(
                    "prescription",
                    "prescriptionid",
                    "customerid,documentpath,verifiedby,verifiedon,status",
                    "?,?,?,?,?",
                    "customerid=?,documentpath=?,verifiedby=?,verifiedon=?,status=?",
                    PrescriptionService::bindPrescription,
                    PrescriptionService::bindPrescription,
                    PrescriptionService::mapPrescription) {
                @Override
                protected void setGeneratedId(Prescription value, int id) {
                    value.setPrescriptionId(id);
                }
            };

    @Override
    public Optional<Prescription> getPrescriptionById(int id) {
        return REPOSITORY.find(id);
    }

    @Override
    public List<Prescription> getAllPrescriptions() {
        return REPOSITORY.findAll();
    }

    @Override
    public Prescription addPrescription(Prescription data) {
        Objects.requireNonNull(data, "Prescription is required");
        data.setStatus("Pending");
        data.setVerifiedBy(null);
        data.setVerifiedOn(null);
        return REPOSITORY.add(data);
    }

    @Override
    public Prescription updatePrescription(Prescription data) {
        Objects.requireNonNull(data, "Prescription is required");
        Prescription current = getPrescriptionById(data.getPrescriptionId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Prescription not found: " + data.getPrescriptionId()));
        if (!"Pending".equalsIgnoreCase(current.getStatus())) {
            throw new PrescriptionAlreadyVerifiedException(
                    "A verified prescription cannot be edited. Current status: " + current.getStatus());
        }
        // Only the document reference is editable while the prescription is pending.
        data.setStatus("Pending");
        data.setVerifiedBy(null);
        data.setVerifiedOn(null);
        return REPOSITORY.update(data, data.getPrescriptionId());
    }

    @Override
    public void deletePrescription(int id) {
        REPOSITORY.delete(id);
    }

    @Override
    public List<Prescription> getPendingPrescriptions() {
        return getAllPrescriptions().stream()
                .filter(p -> "Pending".equalsIgnoreCase(p.getStatus()))
                .sorted((a, b) -> {
                    LocalDate aDate = a.getUploadedOn();
                    LocalDate bDate = b.getUploadedOn();
                    if (aDate == null && bDate == null) return 0;
                    if (aDate == null) return 1;
                    if (bDate == null) return -1;
                    return aDate.compareTo(bDate);
                })
                .toList();
    }

    @Override
    public Prescription approvePrescription(int prescriptionId, int pharmacistId) {
        return verify(prescriptionId, pharmacistId, "Approved");
    }

    @Override
    public Prescription rejectPrescription(int prescriptionId, int pharmacistId) {
        return verify(prescriptionId, pharmacistId, "Rejected");
    }

    /** Conditional UPDATE makes duplicate verification safe across concurrent reviewers. */
    private Prescription verify(int id, int pharmacistId, String decision) {
        if (pharmacistId <= 0) {
            throw new IllegalArgumentException("Pharmacist ID must be positive.");
        }

        String updateSql = "UPDATE prescription SET status=?, verifiedby=?, verifiedon=? "
                + "WHERE prescriptionid=? AND LOWER(status)='pending'";
        try (Connection connection = DBConnection.openConnection();
             PreparedStatement update = connection.prepareStatement(updateSql)) {
            update.setString(1, decision);
            update.setInt(2, pharmacistId);
            update.setDate(3, Date.valueOf(LocalDate.now()));
            update.setInt(4, id);

            int changed = update.executeUpdate();
            if (changed == 0) {
                Optional<Prescription> existing = getPrescriptionById(id);
                if (existing.isEmpty()) {
                    throw new IllegalArgumentException("Prescription not found: " + id);
                }
                throw new PrescriptionAlreadyVerifiedException(
                        "Prescription " + id + " already has status " + existing.get().getStatus());
            }
            return getPrescriptionById(id).orElseThrow(
                    () -> new IllegalStateException("Verified prescription could not be reloaded."));
        } catch (SQLException exception) {
            throw new IllegalStateException("Unable to " + decision.toLowerCase()
                    + " prescription " + id, exception);
        }
    }

    private static void bindPrescription(PreparedStatement statement, Prescription value)
            throws SQLException {
        statement.setInt(1, value.getCustomerId());
        statement.setString(2, value.getDocumentPath());
        if (value.getVerifiedBy() == null) statement.setNull(3, Types.INTEGER);
        else statement.setInt(3, value.getVerifiedBy());
        if (value.getVerifiedOn() == null) statement.setNull(4, Types.DATE);
        else statement.setDate(4, Date.valueOf(value.getVerifiedOn()));
        statement.setString(5, value.getStatus());
    }

    private static Prescription mapPrescription(ResultSet result) throws SQLException {
        Date verifiedDate = result.getDate("verifiedon");
        int reviewerId = result.getInt("verifiedby");
        Integer reviewer = result.wasNull() ? null : reviewerId;
        LocalDate verifiedOn = verifiedDate == null ? null : verifiedDate.toLocalDate();
        // The supplied six-table schema has no uploadedOn column. The domain object
        // retains this value in memory; a database-loaded row uses verifiedOn when available.
        LocalDate uploadedOn = verifiedOn == null ? null : verifiedOn;
        return new Prescription(
                result.getInt("prescriptionid"),
                result.getInt("customerid"),
                result.getString("documentpath"),
                reviewer,
                verifiedOn,
                uploadedOn,
                result.getString("status"));
    }
}
