package com.vaxtracker.repository;

import com.vaxtracker.model.Reminder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

public interface ReminderRepository extends JpaRepository<Reminder, Long> {

    boolean existsByPatientIdAndVaccineIdAndDoseNumberAndDueDate(Long patientId, Long vaccineId, int doseNumber, LocalDate dueDate);

    @Query("select r from Reminder r join fetch r.vaccine where r.patient.id = :patientId order by r.dueDate asc, r.id desc")
    List<Reminder> findForPatient(@Param("patientId") Long patientId);

    @Transactional
    @Modifying(flushAutomatically = true)
    @Query("delete from Reminder r where r.patient.id = :patientId and r.vaccine.id = :vaccineId")
    void deleteAllFor(@Param("patientId") Long patientId, @Param("vaccineId") Long vaccineId);

    /** Removes reminders that no longer match the patient's current schedule. */
    @Transactional
    @Modifying(flushAutomatically = true)
    @Query("delete from Reminder r where r.patient.id = :patientId and r.vaccine.id = :vaccineId " +
           "and (r.doseNumber <= :lastDose or r.dueDate <> :due)")
    void deleteStale(@Param("patientId") Long patientId, @Param("vaccineId") Long vaccineId,
                     @Param("lastDose") int lastDose, @Param("due") LocalDate due);
}
