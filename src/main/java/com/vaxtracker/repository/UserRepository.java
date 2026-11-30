package com.vaxtracker.repository;

import com.vaxtracker.model.Role;
import com.vaxtracker.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    boolean existsByEmail(String email);
    long countByRole(Role role);
    List<User> findByRoleOrderByNameAsc(Role role);
    List<User> findAllByOrderByNameAsc();

    @Query("select u from User u where u.role = :role and " +
           "(lower(u.name) like lower(concat('%', :q, '%')) or lower(u.email) like lower(concat('%', :q, '%'))) " +
           "order by u.name")
    List<User> search(@Param("role") Role role, @Param("q") String q);
}
