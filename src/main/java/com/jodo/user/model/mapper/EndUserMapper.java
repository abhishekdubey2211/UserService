package com.jodo.user.model.mapper;

import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

import com.jodo.user.model.dto.EndUserDTO;
import com.jodo.user.model.entity.EndUser;

@Component
public class EndUserMapper {

    private final ModelMapper modelMapper;

    public EndUserMapper(ModelMapper modelMapper) {
        this.modelMapper = modelMapper;
    }

    /* ===============================
       CREATE : DTO → ENTITY
       =============================== */
    public EndUser toEntity(EndUserDTO dto) {
        EndUser user = modelMapper.map(dto, EndUser.class);

        // system-managed fields
        user.setId(null);
        user.setUserUniqueId(null);
        user.setPassword(null);
        user.setIsBlocked((byte) 0);
        user.setCreatedBy(null);
        user.setUpdatedBy(null);
        user.setCreatedAt(null);
        user.setUpdatedAt(null);
        user.setDeletedAt(null);

        return user;
    }

    /* ===============================
       READ : ENTITY → DTO
       =============================== */
    public EndUserDTO toDto(EndUser user) {
        EndUserDTO dto = modelMapper.map(user, EndUserDTO.class);
        dto.setUserId(user.getId());
        dto.setPassword(null); // never expose password
        return dto;
    }

    /* ===============================
       PARTIAL UPDATE / PATCH
       =============================== */
    public void partialUpdate(EndUserDTO dto, EndUser user) {
        modelMapper.map(dto, user);

        // protect immutable/system fields
        user.setId(user.getId());
        user.setPassword(user.getPassword());
        user.setIsBlocked(user.getIsBlocked());
        user.setUserUniqueId(user.getUserUniqueId());
        user.setCreatedBy(user.getCreatedBy());
        user.setCreatedAt(user.getCreatedAt());
        user.setDeletedAt(user.getDeletedAt());
    }
}
