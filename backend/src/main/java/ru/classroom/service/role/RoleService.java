package ru.classroom.service.role;

import org.springframework.stereotype.Service;
import ru.classroom.constant.RoleCode;
import ru.classroom.entity.Role;
import ru.classroom.repository.RoleRepository;

@Service
public class RoleService {

    private final RoleRepository roleRepository;

    public RoleService(RoleRepository roleRepository) {
        this.roleRepository = roleRepository;
    }

    /**
     * Находит роль по её коду.
     * @param code код роли
     * @return найденная роль
     * @throws IllegalStateException если роль с указанным кодом не найдена
     */
    public Role getRoleByCode (RoleCode code) {
        String codeName = code.getCode();
        return roleRepository.findByCode(codeName)
                .orElseThrow(() -> new IllegalStateException(
                        String.format("Роль %s не найдена", codeName)
                ));
    }
}
