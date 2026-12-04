package com.cafeoccidente.backend.purchases.future.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;

/** Listado "Actualizar", Guardar todos (3-dic): varios tipos de una vez; solo se publican los que cambiaron. */
public record AnnouncementTypesRequest(@NotEmpty List<@Valid AnnouncementTypeRequest> types) {
}
