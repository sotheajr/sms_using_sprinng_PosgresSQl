package com.school.classroom.room;

import com.school.common.entity.BaseEntity;
import jakarta.persistence.*;
import org.hibernate.annotations.Nationalized;

/**
 * អង្គភាពតំណាងឱ្យបន្ទប់រៀន និងបន្ទប់មុខងារ (ROOM)
 */
@Entity
@Table(name = "ROOM")
public class Room extends BaseEntity {

    @Nationalized
    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "capacity", nullable = false)
    private Integer capacity = 40;

    @Column(name = "type", nullable = false, length = 20)
    private String type = "CLASSROOM"; // CLASSROOM, LAB, LIBRARY, OTHER

    @Column(name = "is_active", nullable = false)
    private Integer isActive = 1;

    public Room() {}

    public Room(String name, Integer capacity, String type, Long branchId) {
        this.name = name;
        this.capacity = capacity;
        this.type = type;
        setBranchId(branchId);
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Integer getCapacity() {
        return capacity;
    }

    public void setCapacity(Integer capacity) {
        this.capacity = capacity;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public Integer getIsActive() {
        return isActive;
    }

    public void setIsActive(Integer isActive) {
        this.isActive = isActive;
    }
}
