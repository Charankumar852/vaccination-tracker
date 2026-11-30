package com.vaxtracker.repository;

import com.vaxtracker.model.Vaccination;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface VaccinationRepository extends JpaRepository<Vaccination, Long> {

    @Query("select v from Vaccination v join fetch v.patient join fetch v.vaccine left join fetch v.administeredBy " +
           "where v.patient.id = :patientId order by v.dateAdministered desc, v.doseNumber desc")
    List<Vaccination> findByPatientWithDetails(@Param("patientId") Long patientId);

    @Query("select v from Vaccination v join fetch v.patient join fetch v.vaccine left join fetch v.administeredBy " +
           "where v.id = :id")
    Optional<Vaccination> findByIdWithDetails(@Param("id") Long id);

    /** Latest doses whose next dose is due on or before the cutoff (includes overdue). Enabled patients only. */
    @Query("select v from Vaccination v join fetch v.patient p join fetch v.vaccine left join fetch v.administeredBy " +
           "where v.nextDueDate is not null and v.nextDueDate <= :cutoff and p.enabled = true " +
           "order by v.nextDueDate asc")
    List<Vaccination> findDueOnOrBefore(@Param("cutoff") LocalDate cutoff);

    List<Vaccination> findByPatientIdAndVaccineIdOrderByDoseNumberAsc(Long patientId, Long vaccineId);

    boolean existsByVaccineId(Long vaccineId);

    @Query("select distinct v.patient.id from Vaccination v where v.vaccine.id = :vaccineId")
    List<Long> findPatientIdsByVaccineId(@Param("vaccineId") Long vaccineId);

    @Query("select max(v.doseNumber) from Vaccination v where v.vaccine.id = :vaccineId")
    Integer findMaxDoseNumberByVaccineId(@Param("vaccineId") Long vaccineId);

    long countByNextDueDateBefore(LocalDate date);
    long countByNextDueDateBetween(LocalDate from, LocalDate to);
}
