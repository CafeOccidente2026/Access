package com.cafeoccidente.backend.purchases.shared.service.impl;

import com.cafeoccidente.backend.common.exception.BusinessRuleException;
import com.cafeoccidente.backend.common.exception.ResourceNotFoundException;
import com.cafeoccidente.backend.history.service.ChangeHistoryService;
import com.cafeoccidente.backend.history.service.ChangeHistoryService.Action;
import com.cafeoccidente.backend.history.service.ChangeHistoryService.Entity;
import com.cafeoccidente.backend.purchases.shared.dto.AgencyPointPrefixRequest;
import com.cafeoccidente.backend.purchases.shared.dto.AgencyRequest;
import com.cafeoccidente.backend.purchases.shared.dto.AgencyResponse;
import com.cafeoccidente.backend.purchases.shared.entity.Agency;
import com.cafeoccidente.backend.purchases.shared.repository.AgencyRepository;
import com.cafeoccidente.backend.purchases.shared.service.AgencyService;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AgencyServiceImpl implements AgencyService {

    private static final String SELECT = "SELECT a.id, a.nombre,"
            + " EXISTS (SELECT 1 FROM registros_control r WHERE r.agencia_id = a.id AND r.activo) AS has_control_record,"
            + " ps.prefijo, a.prefijo_punto FROM agencias a LEFT JOIN prefijos_sugeridos ps ON ps.agencia_id = a.id"
            + " WHERE a.activa";
    /** Las tablas que guardan el anuncio con el prefijo del punto (V40), cada una con su consulta fija. */
    private static final String ANNOUNCEMENT_SET = " SET numero_anuncio = :prefix || substring(numero_anuncio FROM '([0-9]+)$')"
            + " WHERE agencia_id = :id AND numero_anuncio ~ '^[^0-9]*[0-9]+$'";
    private static final List<String> ANNOUNCEMENT_UPDATES = List.of(
            "UPDATE compras_cafe_seco" + ANNOUNCEMENT_SET,
            "UPDATE compras_cafe_verde" + ANNOUNCEMENT_SET,
            "UPDATE compras_pasilla" + ANNOUNCEMENT_SET,
            "UPDATE compras_anunciadas" + ANNOUNCEMENT_SET);

    private final AgencyRepository agencyRepository;
    private final NamedParameterJdbcTemplate jdbc;
    private final ChangeHistoryService history;

    public AgencyServiceImpl(AgencyRepository agencyRepository, NamedParameterJdbcTemplate jdbc,
            ChangeHistoryService history) {
        this.agencyRepository = agencyRepository;
        this.jdbc = jdbc;
        this.history = history;
    }

    @Override
    public List<AgencyResponse> list() {
        return jdbc.query(SELECT + " ORDER BY a.id", (rs, i) -> new AgencyResponse(rs.getLong("id"),
                rs.getString("nombre"), rs.getBoolean("has_control_record"), rs.getString("prefijo"),
                rs.getString("prefijo_punto")));
    }

    @Override
    @Transactional
    public AgencyResponse create(AgencyRequest request) {
        String name = request.name().trim();
        if (agencyRepository.existsByNameIgnoreCase(name)) {
            throw new BusinessRuleException("Ya existe una agencia con ese nombre");
        }
        Agency agency = new Agency();
        agency.setName(name);
        agency.setActive(true);
        Long id = agencyRepository.saveAndFlush(agency).getId();
        history.record(Entity.AGENCIA, id, Action.CREAR, id, null, Map.of("name", name));
        return new AgencyResponse(id, name, false, null, null);
    }

    /**
     * 7-dic: el prefijo del punto (1 a 5 letras, en mayusculas). Las compras guardan el anuncio con el prefijo
     * ("YA4556"): se reescriben con el nuevo para que los cupos sigan sumando sus kilos. Las remisiones ya hechas
     * conservan su numero.
     */
    @Override
    @Transactional
    public AgencyResponse updatePointPrefix(Long id, AgencyPointPrefixRequest request) {
        String prefix = request.pointPrefix().trim().toUpperCase(Locale.ROOT);
        if (!prefix.matches("[A-ZÑ]{1,5}")) {
            throw new BusinessRuleException("El prefijo del punto lleva de 1 a 5 letras, sin números (ej. YA)");
        }
        Agency agency = agencyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Agencia no encontrada"));
        String before = agency.getPointPrefix();
        agency.setPointPrefix(prefix);
        agencyRepository.saveAndFlush(agency);
        Map<String, Object> params = Map.of("prefix", prefix, "id", id);
        ANNOUNCEMENT_UPDATES.forEach(sql -> jdbc.update(sql, params));
        history.record(Entity.AGENCIA, id, Action.MODIFICAR, id,
                before == null ? Map.of() : Map.of("pointPrefix", before), Map.of("pointPrefix", prefix));
        return list().stream().filter(a -> a.id().equals(id)).findFirst()
                .orElse(new AgencyResponse(id, agency.getName(), false, null, prefix));
    }
}
