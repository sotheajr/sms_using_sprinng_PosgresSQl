package com.school.user;

/**
 * DTO សម្រាប់បង្ហាញព័ត៌មានតួនាទី
 */
public class RoleDto {

    private Long id;
    private String code;
    private String nameKh;
    private String nameEn;
    private String description;

    public RoleDto() {}

    public RoleDto(Long id, String code, String nameKh, String nameEn, String description) {
        this.id = id;
        this.code = code;
        this.nameKh = nameKh;
        this.nameEn = nameEn;
        this.description = description;
    }

    public static RoleDto fromEntity(Role role) {
        if (role == null) return null;
        return new RoleDto(role.getId(), role.getCode(), role.getNameKh(), role.getNameEn(), role.getDescription());
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getNameKh() {
        return nameKh;
    }

    public void setNameKh(String nameKh) {
        this.nameKh = nameKh;
    }

    public String getNameEn() {
        return nameEn;
    }

    public void setNameEn(String nameEn) {
        this.nameEn = nameEn;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
