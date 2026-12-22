package com.medicart.dao;

import com.medicart.entity.Prescription;
import java.util.List;
import java.util.Optional;

public interface IPrescriptionService {
    Optional<Prescription> getPrescriptionById(int prescriptionId);
    List<Prescription> getAllPrescriptions();
    Prescription addPrescription(Prescription data);
    Prescription updatePrescription(Prescription data);
    void deletePrescription(int prescriptionId);

    /** Returns pending prescriptions ordered by their in-memory upload date. */
    List<Prescription> getPendingPrescriptions();

    /** Atomically changes Pending to Approved and records the pharmacist. */
    Prescription approvePrescription(int prescriptionId, int pharmacistId);

    /** Atomically changes Pending to Rejected and records the pharmacist. */
    Prescription rejectPrescription(int prescriptionId, int pharmacistId);
}
