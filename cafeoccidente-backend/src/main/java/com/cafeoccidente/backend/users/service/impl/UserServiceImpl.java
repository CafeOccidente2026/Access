package com.cafeoccidente.backend.users.service.impl;

import com.cafeoccidente.backend.common.security.LoginThrottle;
import com.cafeoccidente.backend.common.exception.BusinessRuleException;
import com.cafeoccidente.backend.common.exception.ResourceNotFoundException;
import com.cafeoccidente.backend.common.security.Roles;
import com.cafeoccidente.backend.history.service.ChangeHistoryService;
import com.cafeoccidente.backend.history.service.ChangeHistoryService.Action;
import com.cafeoccidente.backend.history.service.ChangeHistoryService.Entity;
import com.cafeoccidente.backend.history.service.Snapshots;
import com.cafeoccidente.backend.permissions.dto.PermissionResponse;
import com.cafeoccidente.backend.permissions.service.PermissionService;
import com.cafeoccidente.backend.purchases.shared.entity.Agency;
import com.cafeoccidente.backend.purchases.shared.entity.Grower;
import com.cafeoccidente.backend.purchases.shared.repository.AgencyRepository;
import com.cafeoccidente.backend.purchases.shared.repository.GrowerRepository;
import com.cafeoccidente.backend.users.dto.UserRequest;
import com.cafeoccidente.backend.users.dto.UserResponse;
import com.cafeoccidente.backend.users.dto.UserUpdateRequest;
import com.cafeoccidente.backend.users.entity.Role;
import com.cafeoccidente.backend.users.entity.User;
import com.cafeoccidente.backend.users.mapper.UserMapper;
import com.cafeoccidente.backend.users.repository.UserActivityRepository;
import com.cafeoccidente.backend.users.repository.RoleRepository;
import com.cafeoccidente.backend.users.repository.UserRepository;
import com.cafeoccidente.backend.users.service.UserService;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserServiceImpl implements UserService {

    static final String SELF_CHANGE = "No puede desactivarse ni quitarse el rol de Administrador a si mismo";
    static final String LAST_ADMIN = "Debe quedar al menos un Administrador activo";
    static final String DUPLICATE_ID_NUMBER = "Ya existe un usuario con esa cedula";
    static final String DUPLICATE_USERNAME = "Ya existe un usuario con ese nombre de usuario";
    static final String SELF_DELETE = "No puede eliminarse a si mismo";
    static final String HAS_ACTIVITY = "Este usuario tiene registros; desactívelo en lugar de eliminarlo";
    static final String FIRST_NAME_REQUIRED = "Digite el primer nombre";
    /** Tipo del tercero que se crea para un usuario: no asociado (fase 3, C5; confirmado por Operaciones). */
    static final String USER_GROWER_TYPE = "C";
    private static final String NO_DATA = "-";
    /** En el historial solo consta que la contrasena cambio, nunca su valor. */
    static final String PASSWORD_FIELD = "password";
    static final String PASSWORD_CHANGED = "cambiada";

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final AgencyRepository agencyRepository;
    private final GrowerRepository growerRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserMapper userMapper;
    private final ChangeHistoryService history;
    private final LoginThrottle loginThrottle;
    private final PasswordPolicy passwordPolicy;
    private final UserActivityRepository activityRepository;
    private final PermissionService permissionService;

    public UserServiceImpl(
            UserRepository userRepository,
            RoleRepository roleRepository,
            AgencyRepository agencyRepository,
            GrowerRepository growerRepository,
            PasswordEncoder passwordEncoder,
            UserMapper userMapper,
            ChangeHistoryService history,
            LoginThrottle loginThrottle,
            PasswordPolicy passwordPolicy,
            UserActivityRepository activityRepository,
            PermissionService permissionService) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.agencyRepository = agencyRepository;
        this.growerRepository = growerRepository;
        this.passwordEncoder = passwordEncoder;
        this.userMapper = userMapper;
        this.history = history;
        this.loginThrottle = loginThrottle;
        this.passwordPolicy = passwordPolicy;
        this.activityRepository = activityRepository;
        this.permissionService = permissionService;
    }

    @Override
    public void unlock(Long id) {
        loginThrottle.unlock(find(id).getUsername());
    }

    @Override
    public List<UserResponse> list() {
        List<User> all = userRepository.findAll();
        Map<String, Grower> growers = growerRepository.findByIdNumberIn(all.stream().map(User::getIdNumber)
                        .filter(Objects::nonNull).toList()).stream()
                .collect(Collectors.toMap(Grower::getIdNumber, g -> g, (a, b) -> a));
        return all.stream().map(u -> userMapper.toResponse(u, growers.get(u.getIdNumber()))).toList();
    }

    @Override
    @Transactional
    public UserResponse create(UserRequest request) {
        if (userRepository.existsByUsernameIgnoreCase(request.username())) {
            throw new BusinessRuleException(DUPLICATE_USERNAME);
        }
        if (userRepository.existsByIdNumber(request.idNumber())) {
            throw new BusinessRuleException(DUPLICATE_ID_NUMBER);
        }
        passwordPolicy.check(request.password(), request.username(), request.idNumber(), null);
        User user = new User();
        user.setUsername(request.username());
        user.setIdNumber(request.idNumber());
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        Role role = role(request.roleId());
        Agency agency = agency(request.agencyId());
        user.setRole(role);
        user.setAgency(agency);
        user.setAllowedAgencies(allowedAgencies(role, agency, request.allowedAgencyIds()));
        user.setActive(true);
        Grower grower = ensureGrower(user);
        UserResponse created = userMapper.toResponse(userRepository.save(user), grower);
        history.record(Entity.USUARIO, created.id(), Action.CREAR, created.agencyId(), null, snapshot(created));
        return created;
    }

    @Override
    @Transactional
    public UserResponse update(Long id, UserUpdateRequest request, Long currentUserId) {
        List<User> activeAdmins = userRepository.lockActiveByRole(Roles.ADMINISTRADOR);
        User user = find(id);
        Role role = role(request.roleId());
        boolean staysActiveAdmin = request.active() && Roles.ADMINISTRADOR.equals(role.getName());
        if (!staysActiveAdmin && id.equals(currentUserId)) {
            throw new BusinessRuleException(SELF_CHANGE);
        }
        checkNotLastAdmin(activeAdmins, id, staysActiveAdmin);
        String username = request.username().trim();
        String idNumber = isBlank(request.idNumber()) ? user.getIdNumber() : request.idNumber();
        if (userRepository.existsByUsernameIgnoreCaseAndIdNot(username, id)) {
            throw new BusinessRuleException(DUPLICATE_USERNAME);
        }
        if (idNumber != null && userRepository.existsByIdNumberAndIdNot(idNumber, id)) {
            throw new BusinessRuleException(DUPLICATE_ID_NUMBER);
        }
        boolean passwordChanged = !isBlank(request.password());
        if (passwordChanged) {
            passwordPolicy.check(request.password(), username, idNumber, user.getPasswordHash());
        }
        UserResponse before = userMapper.toResponse(user, grower(user.getIdNumber()));
        Agency agency = agency(request.agencyId());
        Set<Agency> allowed = allowedAgencies(role, agency, request.allowedAgencyIds() != null
                ? request.allowedAgencyIds() : before.allowedAgencyIds());
        boolean allowedChanged = !ids(allowed).equals(user.allowedAgencyIds());
        // S6 y pedido del 3-dic: cambiar lo que identifica al usuario (nombre de usuario, cedula, rol, agencia, clave),
        // o desactivarlo, cierra sus sesiones abiertas. Los nombres son del tercero y no las cierran.
        if (passwordChanged || !username.equals(user.getUsername()) || !Objects.equals(idNumber, user.getIdNumber())
                || !role.getId().equals(user.getRole().getId()) || !agency.getId().equals(user.getAgency().getId())
                || allowedChanged
                || (user.isActive() && !request.active())) {
            user.setTokenVersion(user.getTokenVersion() + 1);
        }
        user.setUsername(username);
        user.setIdNumber(idNumber);
        user.setRole(role);
        user.setAgency(agency);
        user.getAllowedAgencies().clear();
        user.getAllowedAgencies().addAll(allowed);
        user.setActive(request.active());
        if (passwordChanged) {
            user.setPasswordHash(passwordEncoder.encode(request.password()));
        }
        User saved = userRepository.save(user);
        // La cedula nueva sin tercero recibe uno, como al crear; el tercero de la cedula anterior queda como estaba.
        Grower grower = idNumber == null ? null : ensureGrower(saved);
        if (grower != null && request.firstName() != null) {
            updateNames(grower, request);
        }
        UserResponse after = userMapper.toResponse(saved, grower);
        Map<String, String> afterValues = snapshot(after);
        if (passwordChanged) {
            afterValues.put(PASSWORD_FIELD, PASSWORD_CHANGED);
        }
        history.record(Entity.USUARIO, id, action(before, after), after.agencyId(), snapshot(before), afterValues);
        return after;
    }

    @Override
    @Transactional
    public void delete(Long id, Long currentUserId) {
        if (id.equals(currentUserId)) {
            throw new BusinessRuleException(SELF_DELETE);
        }
        List<User> activeAdmins = userRepository.lockActiveByRole(Roles.ADMINISTRADOR);
        User user = find(id);
        checkNotLastAdmin(activeAdmins, id, false);
        if (activityRepository.hasActivity(id, user.getIdNumber())) {
            throw new BusinessRuleException(HAS_ACTIVITY);
        }
        // Los permisos que recibio no son actividad suya: se retiran (cada uno queda en el historial). Su tercero se queda.
        for (PermissionResponse permission : permissionService.list(id)) {
            permissionService.revoke(id, permission.screen());
        }
        UserResponse before = userMapper.toResponse(user, grower(user.getIdNumber()));
        userRepository.delete(user);
        // El historial guarda lo que cambio: despues de eliminar, cada campo queda vacio.
        Map<String, String> gone = new LinkedHashMap<>();
        snapshot(before).keySet().forEach(field -> gone.put(field, null));
        history.record(Entity.USUARIO, id, Action.ELIMINAR, before.agencyId(), snapshot(before), gone);
    }

    private User find(Long id) {
        return userRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado"));
    }

    private static void checkNotLastAdmin(List<User> activeAdmins, Long id, boolean staysActiveAdmin) {
        boolean isActiveAdmin = activeAdmins.stream().anyMatch(a -> a.getId().equals(id));
        if (!staysActiveAdmin && isActiveAdmin && activeAdmins.size() == 1) {
            throw new BusinessRuleException(LAST_ADMIN);
        }
    }

    /** Opcion a) del 3-dic: los nombres se editan en el tercero de su cedula, con su propio historial (TERCERO). */
    private void updateNames(Grower grower, UserUpdateRequest request) {
        if (isBlank(request.firstName())) {
            throw new BusinessRuleException(FIRST_NAME_REQUIRED);
        }
        Map<String, String> before = names(grower);
        grower.setFirstName(blankToNull(request.firstName()));
        grower.setSecondName(blankToNull(request.secondName()));
        grower.setLastName(blankToNull(request.lastName()));
        grower.setSecondLastName(blankToNull(request.secondLastName()));
        Map<String, String> after = names(grower);
        if (after.equals(before)) {
            return;
        }
        grower.setUpdatedAt(Instant.now());
        growerRepository.save(grower);
        history.record(Entity.TERCERO, grower.getId(), Action.MODIFICAR,
                grower.getAgency() == null ? null : grower.getAgency().getId(), before, after);
    }

    /** Como quedan guardados (el convertidor los pasa a mayusculas), para comparar antes y despues. */
    private static Map<String, String> names(Grower grower) {
        Map<String, String> names = new LinkedHashMap<>();
        names.put("firstName", upper(grower.getFirstName()));
        names.put("secondName", upper(grower.getSecondName()));
        names.put("lastName", upper(grower.getLastName()));
        names.put("secondLastName", upper(grower.getSecondLastName()));
        return names;
    }

    private static String upper(String value) {
        return value == null ? null : value.trim().toUpperCase(Locale.ROOT);
    }

    private static String blankToNull(String value) {
        return isBlank(value) ? null : value.trim();
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    /**
     * Agencias en que puede trabajar (3-dic): la asignada y las marcadas. El Administrador trabaja con su boton Agencias,
     * asi que solo queda la asignada.
     */
    private Set<Agency> allowedAgencies(Role role, Agency assigned, List<Long> others) {
        Set<Agency> allowed = new LinkedHashSet<>();
        allowed.add(assigned);
        if (others != null && !Roles.ADMINISTRADOR.equals(role.getName())) {
            others.stream().filter(id -> !id.equals(assigned.getId())).distinct().forEach(id -> allowed.add(agency(id)));
        }
        return allowed;
    }

    private static Set<Long> ids(Set<Agency> agencies) {
        return agencies.stream().map(Agency::getId).collect(Collectors.toCollection(TreeSet::new));
    }

    private Grower grower(String idNumber) {
        return idNumber == null ? null : growerRepository.findByIdNumber(idNumber).orElse(null);
    }

    /** La accion que mejor describe el cambio: activar/desactivar, reasignar agencia o modificar. */
    private static Action action(UserResponse before, UserResponse after) {
        if (before.active() != after.active()) {
            return after.active() ? Action.ACTIVAR : Action.DESACTIVAR;
        }
        return before.agencyId().equals(after.agencyId()) ? Action.MODIFICAR : Action.REASIGNAR;
    }

    /** Los nombres van en el historial del tercero, no en el del usuario. */
    private static Map<String, String> snapshot(UserResponse user) {
        return Snapshots.of(user, "id", "roleId", "agencyId", "firstName", "secondName", "lastName", "secondLastName",
                "allowedAgencyIds");
    }

    /**
     * RN-07.5 (fase 3, C5): si la cedula ya es un tercero (por ejemplo un asociado) esa fila no se toca;
     * si no, se crea con lo minimo, Tipo 'C' y la agencia del usuario.
     */
    private Grower ensureGrower(User user) {
        Grower existing = grower(user.getIdNumber());
        if (existing != null) {
            return existing;
        }
        Grower grower = new Grower();
        grower.setIdNumber(user.getIdNumber());
        grower.setFirstName(user.getUsername());
        grower.setAddress(NO_DATA);
        grower.setPhone(NO_DATA);
        grower.setGrowerType(USER_GROWER_TYPE);
        grower.setAgency(user.getAgency());
        grower.setExported(false);
        return growerRepository.save(grower);
    }

    private Role role(Long roleId) {
        return roleRepository.findById(roleId).orElseThrow(() -> new ResourceNotFoundException("Rol no encontrado"));
    }

    private Agency agency(Long agencyId) {
        return agencyRepository.findById(agencyId)
                .orElseThrow(() -> new ResourceNotFoundException("Agencia no encontrada"));
    }
}
