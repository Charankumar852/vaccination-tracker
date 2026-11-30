package com.vaxtracker.repository;

import com.vaxtracker.model.Vaccine;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface VaccineRepository extends JpaRepository<Vaccine, Long> {
    List<Vaccine> findAllByOrderByNameAsc();
    Optional<Vaccine> findByNameIgnoreCase(String name);
}
