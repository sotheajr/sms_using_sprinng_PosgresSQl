package com.school.user;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository សម្រាប់គ្រប់គ្រងទិន្នន័យតួនាទី (Role)
 */
@Repository
public interface RoleRepository extends JpaRepository<Role, Long> {

    Optional<Role> findByCodeAndIsDeleted(String code, Integer isDeleted);

    default Optional<Role> findByCode(String code) {
        return findByCodeAndIsDeleted(code, 0);
    }

    List<Role> findAllByIsDeletedOrderByCodeAsc(Integer isDeleted);

    boolean existsByCodeAndIsDeleted(String code, Integer isDeleted);
}
