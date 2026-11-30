package com.school.developer;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SystemSettingRepository extends JpaRepository<SystemSetting, Long> {

    Optional<SystemSetting> findBySettingKeyAndIsDeleted(String settingKey, Integer isDeleted);

    List<SystemSetting> findAllByIsDeletedOrderBySettingKeyAsc(Integer isDeleted);
}
