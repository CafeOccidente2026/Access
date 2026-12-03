package com.cafeoccidente.backend.users.mapper;

import com.cafeoccidente.backend.purchases.shared.entity.Grower;
import com.cafeoccidente.backend.users.dto.UserResponse;
import com.cafeoccidente.backend.users.entity.User;
import org.springframework.stereotype.Component;

/** Sin MapStruct en el proyecto: mapeo manual, unica responsabilidad de traducir entidad <-> DTO. */
@Component
public class UserMapper {

    /** {@code grower} es el tercero de su cedula (RN-07.5), o nulo si no tiene. */
    public UserResponse toResponse(User user, Grower grower) {
        return new UserResponse(
                user.getId(),
                user.getUsername(),
                user.getIdNumber(),
                user.isActive(),
                user.getRole().getId(),
                user.getRole().getName(),
                user.getAgency().getId(),
                user.getAgency().getName(),
                grower == null ? null : grower.getFirstName(),
                grower == null ? null : grower.getSecondName(),
                grower == null ? null : grower.getLastName(),
                grower == null ? null : grower.getSecondLastName());
    }
}
