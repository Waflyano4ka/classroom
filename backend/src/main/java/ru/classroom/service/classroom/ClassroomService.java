package ru.classroom.service.classroom;


import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.classroom.constant.RoleCode;
import ru.classroom.dto.ClassroomWithCreatorProjection;
import ru.classroom.dto.classroom.*;
import ru.classroom.dto.classroommembership.NameClassroomResponse;
import ru.classroom.entity.*;
import ru.classroom.exception.ConflictException;
import ru.classroom.exception.NotFoundException;
import ru.classroom.exception.UserNotFoundException;
import ru.classroom.repository.ClassroomColorRepository;
import ru.classroom.repository.ClassroomMembershipRepository;
import ru.classroom.repository.ClassroomRepository;
import ru.classroom.service.role.RoleService;
import ru.classroom.service.user.UserService;
import ru.classroom.util.ClassroomCodeGenerator;
import ru.classroom.util.IdGenerator;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ClassroomService {

    private static final String CLASSROOM_ID_PREFIX = "class-";
    private static final String CLASSROOM_MEMBERSHIP_ID_PREFIX = "member-";

    private final ClassroomMembershipAccessService classroomMembershipAccessService;
    private final ClassroomMembershipRepository classroomMembershipRepository;
    private final ClassroomColorRepository classroomColorRepository;
    private final ClassroomCodeGenerator classroomCodeGenerator;
    private final ClassroomRepository classroomRepository;
    private final RoleService roleService;
    private final UserService userService;
    private final IdGenerator idGenerator;

    public ClassroomService(
            ClassroomMembershipAccessService classroomMembershipAccessService,
            ClassroomMembershipRepository classroomMembershipRepository,
            ClassroomColorRepository classroomColorRepository,
            ClassroomCodeGenerator classroomCodeGenerator,
            ClassroomRepository classroomRepository,
            RoleService roleService,
            UserService userService,
            IdGenerator idGenerator
    ) {
        this.classroomMembershipAccessService = classroomMembershipAccessService;
        this.classroomMembershipRepository = classroomMembershipRepository;
        this.classroomColorRepository = classroomColorRepository;
        this.classroomCodeGenerator = classroomCodeGenerator;
        this.classroomRepository = classroomRepository;
        this.roleService = roleService;
        this.userService = userService;
        this.idGenerator = idGenerator;
    }

    /**
     * Создаёт класс и добавляет текущего пользователя в качестве создателя.
     * @param request данные для создания класса
     * @return данные созданного класса для отображения карточки
     * @throws IllegalStateException     если авторизованный пользователь не найден
     * @throws IllegalStateException     если роль создателя не найдена
     * @throws ConflictException         Код приглашения уже используется
     */
    @Transactional
    public NameClassroomResponse createClassroom(CreateClassroomRequest request) {
        User user = userService.getCurrentUser();

        ClassroomColor color = classroomColorRepository.findById(request.getColorId())
                .orElseGet(() -> classroomColorRepository.findAll()
                        .stream()
                        .findFirst()
                        .orElseThrow(() -> new IllegalStateException(
                                "В системе отсутствуют доступные цвета классов"
                        )));

        Role creatorRole = roleService.getRoleByCode(RoleCode.CREATOR);

        if (classroomRepository.existsByInviteCode(request.getInviteCode())) {
            throw new ConflictException("Этот код уже используется");
        }

        String classroomId = generateClassroomId();
        Classroom classroom = new Classroom(
                classroomId,
                request.getName(),
                color,
                request.getInviteCode()
        );

        Classroom savedClassroom = classroomRepository.save(classroom);

        String classroomMembershipId = generateClassroomMembershipId();
        ClassroomMembership membership = new ClassroomMembership(
                classroomMembershipId,
                savedClassroom,
                user,
                creatorRole
        );

        return new NameClassroomResponse(savedClassroom.getName());
    }

    /**
     * Получает список учебных классов текущего пользователя с пагинацией,
     * фильтрацией и сортировкой.
     * @param page номер страницы (начиная с 0)
     * @param size количество элементов на странице
     * @param isHidden фильтр по скрытым классам
     * @param isMyProjects фильтр по созданным классам
     * @return страница с карточками учебных классов
     */
    @Transactional(readOnly = true)
    public Page<ClassroomCardResponse> getClassrooms(
            int page,
            int size,
            boolean isHidden,
            boolean isMyProjects,
            String search
    ) {
        User user = userService.getCurrentUser();

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(
                        Sort.Order.desc("favorite"),
                        Sort.Order.asc("classroom.name")
                )
        );

        String normalizedSearch = search == null ? "" : search.trim();
        return classroomMembershipRepository.findAllByUserId(
                        user.getId(),
                        isHidden,
                        isMyProjects,
                        RoleCode.CREATOR.getCode(),
                        normalizedSearch,
                        pageable
                )
                .map(this::toClassroomCardResponse);
    }

    /**
     * Получает подробную информацию о классе для текущего пользователя.
     * @param classroomId идентификатор класса
     * @return подробная информация о классе
     * @throws UserNotFoundException если авторизованный пользователь не найден
     * @throws NotFoundException если класс не найден или пользователь не является его участником
     */
    @Transactional(readOnly = true)
    public DetailedClassroomResponse getDetailedClassroom(String classroomId) {
        User user = userService.getCurrentUser();

        return classroomMembershipRepository.findByClassroomIdAndUserId(
                        classroomId,
                        user.getId(),
                        RoleCode.CREATOR.getCode()
                )
                .map(this::toDetailedClassroomResponse)
                .orElseThrow(() -> new NotFoundException(
                        "Класс не найден"
                ));
    }

    /**
     * Получает подробную информацию об участниках класса с группировкой по ролям.
     * Заблокированные участники не отображаются создателю и преподавателям класса.
     * @param classroomId идентификатор класса
     * @return участники класса, сгруппированные по ролям
     * @throws UserNotFoundException если авторизованный пользователь не найден
     * @throws NotFoundException если класс не найден или пользователь не является его участником
     */
    @Transactional(readOnly = true)
    public DetailedClassroomMembersResponse getDetailedClassroomMembers(String classroomId) {

        List<ClassroomMembership> memberships = classroomMembershipRepository.findAllActiveMembersByClassroomId(classroomId);

        String currentRole = getMemberByUserFromMemberships(
                memberships,
                userService.getCurrentUser().getId()
        ).getRole().getCode();

        boolean canViewBlockedMembers =
                RoleCode.CREATOR.getCode().equals(currentRole)
                        || RoleCode.TEACHER.getCode().equals(currentRole);

        Map<RoleCode, List<ClassroomMemberResponse>> members = memberships.stream()
                .filter(membership ->
                        !canViewBlockedMembers || !membership.isBlocked()
                )
                .collect(Collectors.groupingBy(
                        membership -> RoleCode.valueOf(membership.getRole().getCode()),
                        () -> new EnumMap<>(RoleCode.class),
                        Collectors.mapping(
                                this::toClassroomMemberResponse,
                                Collectors.toList()
                        )
                ));

        return new DetailedClassroomMembersResponse(members);
    }

    /**
     * Генерирует уникальный код приглашения, проверяя его отсутствие в базе данных.
     * @return уникальный код приглашения
     */
    public String generateInviteCode() {
        String inviteCode;

        do {
            inviteCode = classroomCodeGenerator.generate();
        } while (classroomRepository.existsByInviteCode(inviteCode));

        return inviteCode;
    }

    /**
     * Генерирует уникальный идентификатор участия пользователя в классе.
     * @return уникальный идентификатор участия пользователя
     */
    public String generateClassroomMembershipId() {
        String classroomMembershipId;
        do {
            classroomMembershipId = CLASSROOM_MEMBERSHIP_ID_PREFIX + idGenerator.generate();
        } while (classroomMembershipRepository.existsById(classroomMembershipId));

        return classroomMembershipId;
    }

    /**
     * Обновляет статус архивации класса.
     * @param classroomMembershipId идентификатор членства в классе
     * @param isArchived признак архивации класса
     * @return название класса
     * @throws AccessDeniedException если участник не является создателем класса
     */
    @Transactional
    public NameClassroomResponse updateArchiveClassroom(String classroomMembershipId, boolean isArchived) {
        ClassroomMembership membership = classroomMembershipAccessService.getClassroomMembershipRole(
                classroomMembershipId,
                RoleCode.CREATOR.getCode()
        );

        Classroom classroom = membership.getClassroom();
        classroom.setArchived(isArchived);

        return new NameClassroomResponse(classroom.getName());
    }

    /**
     * Преобразует сущность класса в DTO класса.
     * @param classroomWithCreatorProjection сущность участия пользователя в классе и создателя
     * @return DTO карточки класса
     */
    private DetailedClassroomResponse toDetailedClassroomResponse(ClassroomWithCreatorProjection classroomWithCreatorProjection) {
        ClassroomMembership membership = classroomWithCreatorProjection.membership();
        Classroom classroom = membership.getClassroom();
        Role role = membership.getRole();
        User creator = classroomWithCreatorProjection.creator();
        return new DetailedClassroomResponse(
                membership.getId(),
                classroom.getName(),
                classroom.getDescription(),
                classroom.getColor().getId(),
                classroom.getColor().getHexCode(),
                classroom.getColor().getTextHexCode(),
                classroom.getInviteCode(),
                role.getCode(),
                creator.getLastName(),
                creator.getFirstName(),
                creator.getMiddleName(),
                creator.getUsername(),
                membership.isFavorite(),
                membership.isHidden(),
                classroom.isArchived()
        );
    }

    /**
     * Преобразует сущность класса в DTO карточки класса.
     * @param classroomWithCreatorProjection сущность участия пользователя в классе и создателя
     * @return DTO карточки класса
     */
    private ClassroomCardResponse toClassroomCardResponse(ClassroomWithCreatorProjection classroomWithCreatorProjection) {
        ClassroomMembership membership = classroomWithCreatorProjection.membership();
        Classroom classroom = membership.getClassroom();
        Role role = membership.getRole();
        User creator = classroomWithCreatorProjection.creator();
        return new ClassroomCardResponse(
                membership.getId(),
                classroom.getId(),
                classroom.getName(),
                classroom.getColor().getHexCode(),
                classroom.getColor().getTextHexCode(),
                role.getCode(),
                creator.getLastName(),
                creator.getFirstName(),
                creator.getMiddleName(),
                creator.getUsername(),
                membership.isFavorite(),
                membership.isHidden(),
                classroom.isArchived()
        );
    }

    /**
     * Преобразует сущность участника класса в DTO.
     * @param membership участник класса
     * @return DTO с информацией об участнике
     */
    private ClassroomMemberResponse toClassroomMemberResponse(ClassroomMembership membership) {
        User user = membership.getUser();
        return new ClassroomMemberResponse(
                membership.getId(),
                user.getId(),
                user.getUsername(),
                user.getLastName(),
                user.getFirstName(),
                user.getMiddleName()
        );
    }

    /**
     * Генерирует уникальный идентификатор класса с заданным префиксом.
     * @return уникальный идентификатор класса
     */
    private String generateClassroomId() {
        String classroomId;
        do {
            classroomId = CLASSROOM_ID_PREFIX + idGenerator.generate();
        } while (classroomRepository.existsById(classroomId));

        return classroomId;
    }

    /**
     * Находит участника класса по идентификатору пользователя среди переданных участников.
     *
     * @param memberships список участников класса
     * @param userId идентификатор пользователя
     * @return найденная сущность участника класса
     * @throws NotFoundException если пользователь не является участником класса
     */
    private ClassroomMembership getMemberByUserFromMemberships(
            List<ClassroomMembership> memberships,
            String userId
    ) {
        return memberships.stream()
                .filter(membership -> membership.getUser().getId().equals(userId))
                .findAny()
                .orElseThrow(() -> new NotFoundException("Класс не найден"));
    }
}
