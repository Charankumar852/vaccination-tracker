package com.vaxtracker.service;

import com.vaxtracker.dto.Dtos.VaccineDto;
import com.vaxtracker.dto.Dtos.VaccineRequest;
import com.vaxtracker.exception.ApiException;
import com.vaxtracker.model.Vaccine;
import com.vaxtracker.repository.VaccinationRepository;
import com.vaxtracker.repository.VaccineRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class VaccineService {
    private final VaccineRepository vaccines;
    private final VaccinationRepository vaccinations;
    private final VaccinationService vaccinationService;

    public VaccineService(VaccineRepository vaccines, VaccinationRepository vaccinations,
                          VaccinationService vaccinationService) {
        this.vaccines = vaccines;
        this.vaccinations = vaccinations;
        this.vaccinationService = vaccinationService;
    }

    static VaccineDto toDto(Vaccine v) {
        return new VaccineDto(v.getId(), v.getName(), v.getDescription(), v.getTotalDoses(), v.getIntervalDays());
    }

    @Transactional(readOnly = true)
    public List<VaccineDto> list() {
        return vaccines.findAllByOrderByNameAsc().stream().map(VaccineService::toDto).toList();
    }

    @Transactional
    public VaccineDto create(VaccineRequest r) {
        if (vaccines.findByNameIgnoreCase(r.name().trim()).isPresent()) {
            throw ApiException.conflict("A vaccine with this name already exists");
        }
        Vaccine v = new Vaccine();
        apply(v, r);
        return toDto(vaccines.save(v));
    }

    @Transactional
    public VaccineDto update(Long id, VaccineRequest r) {
        Vaccine v = vaccines.findById(id).orElseThrow(() -> ApiException.notFound("Vaccine not found"));
        if (vaccines.findByNameIgnoreCase(r.name().trim()).filter(o -> !o.getId().equals(id)).isPresent()) {
            throw ApiException.conflict("A vaccine with this name already exists");
        }
        Integer maxRecorded = vaccinations.findMaxDoseNumberByVaccineId(id);
        if (maxRecorded != null && r.totalDoses() < maxRecorded) {
            throw ApiException.badRequest("Total doses cannot be lower than dose " + maxRecorded
                    + ", which has already been recorded");
        }
        boolean scheduleChanged = v.getTotalDoses() != r.totalDoses() || v.getIntervalDays() != r.intervalDays();
        apply(v, r);
        vaccines.saveAndFlush(v);
        if (scheduleChanged) {
            for (Long patientId : vaccinations.findPatientIdsByVaccineId(id)) {
                vaccinationService.recomputeSchedule(patientId, v);
            }
        }
        return toDto(v);
    }

    @Transactional
    public void delete(Long id) {
        Vaccine v = vaccines.findById(id).orElseThrow(() -> ApiException.notFound("Vaccine not found"));
        if (vaccinations.existsByVaccineId(id)) {
            throw ApiException.conflict("This vaccine has recorded doses and cannot be deleted");
        }
        vaccines.delete(v);
    }

    private void apply(Vaccine v, VaccineRequest r) {
        v.setName(r.name().trim());
        v.setDescription(r.description() == null || r.description().isBlank() ? null : r.description().trim());
        v.setTotalDoses(r.totalDoses());
        v.setIntervalDays(r.intervalDays());
    }
}
