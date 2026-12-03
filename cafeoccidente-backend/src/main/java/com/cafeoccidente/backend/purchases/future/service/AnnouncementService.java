package com.cafeoccidente.backend.purchases.future.service;

import com.cafeoccidente.backend.purchases.future.dto.AnnouncementRequest;
import com.cafeoccidente.backend.purchases.future.dto.AnnouncementResponse;
import com.cafeoccidente.backend.purchases.future.dto.AnnouncementTypeRequest;
import com.cafeoccidente.backend.purchases.future.dto.AnnouncementTypesRequest;
import com.cafeoccidente.backend.purchases.future.dto.AnnouncementTypeResponse;
import com.cafeoccidente.backend.purchases.future.dto.HuskAnnouncementRequest;
import java.util.List;

/** Resuelve el anuncio de precio vigente para una agencia/fondo/especial y administra su alta. */
public interface AnnouncementService {
    /**
     * Hallazgo #6: el anuncio con que empezo la compra ({@code startedNumber}, el que se ve en pantalla) si sigue siendo el
     * vigente o es de hoy; si ya no, la compra se rechaza. Null si no viene (el contexto toma el vigente).
     */
    AnnouncementResponse findStarted(Long agencyId, Long fundId, String specialType, Integer startedNumber);

    /** Costos/Pr Sustentacion/Bonificacion calculados en vivo con el ControlRecord de esa agencia. */
    AnnouncementResponse findLatest(Long agencyId, Long fundId, String specialType);

    /**
     * El anuncio de una compra: el vigente o, si viene {@code announcementNumber} (Facturar Anuncios con Cupos,
     * RF-21.2), ese anuncio de la agencia, que tiene que ser del mismo fondo y especial.
     */
    AnnouncementResponse findForPurchase(Long agencyId, Long fundId, String specialType, Integer announcementNumber);

    /**
     * "Actualizar Anuncio con Factor" (RF-08): un anuncio maestro por cada tipo de cafe del fondo, cada uno
     * numerado para todas las agencias con ControlRecord activo (fan-out).
     */
    List<AnnouncementResponse> publishAll(AnnouncementRequest request);

    /** Listado "Actualizar" (RN-08.5): los tipos de cafe del fondo con su anuncio vigente. */
    List<AnnouncementTypeResponse> types(Long fundId);

    /** Listado "Actualizar" (RN-08.6): un anuncio nuevo solo para el tipo elegido, si cambio (vacio si no). */
    List<AnnouncementResponse> publishType(AnnouncementTypeRequest request);

    /** Listado "Actualizar", Guardar todos (3-dic): un anuncio nuevo por cada tipo que cambio, en una transaccion. */
    List<AnnouncementResponse> publishTypes(AnnouncementTypesRequest request);

    /** "Actualizar Anuncio Pasilla": mismo fan-out que create(), Fondo RP y Especial PASILLA fijos. */
    List<AnnouncementResponse> createHusk(HuskAnnouncementRequest request);

    /** Historial de anuncios de la agencia del admin autenticado, mas reciente primero. */
    List<AnnouncementResponse> history();
}
