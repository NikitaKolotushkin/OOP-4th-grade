package ru.kolotushkin.northline.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.kolotushkin.northline.exception.BusinessRuleException;
import ru.kolotushkin.northline.exception.RoomTypeNotFoundException;
import ru.kolotushkin.northline.model.dto.RoomTypeRequest;
import ru.kolotushkin.northline.model.dto.RoomTypeResponse;
import ru.kolotushkin.northline.model.entity.RoomType;
import ru.kolotushkin.northline.repository.RoomRepository;
import ru.kolotushkin.northline.repository.RoomTypeRepository;

import java.util.Comparator;
import java.util.List;

@Service
@Transactional
public class RoomTypeService {
    private final RoomTypeRepository roomTypeRepository;
    private final RoomRepository roomRepository;

    public RoomTypeService(RoomTypeRepository roomTypeRepository, RoomRepository roomRepository) {
        this.roomTypeRepository = roomTypeRepository;
        this.roomRepository = roomRepository;
    }

    @Transactional(readOnly = true)
    public List<RoomTypeResponse> findAll() {
        return roomTypeRepository.findAll().stream()
                .sorted(Comparator.comparing(RoomType::getName))
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public RoomTypeResponse getById(Long id) {
        return toResponse(findEntity(id));
    }

    public RoomTypeResponse create(RoomTypeRequest request) {
        if (roomTypeRepository.existsByNameIgnoreCase(request.name().trim())) {
            throw new BusinessRuleException("Такой тип номера уже существует");
        }
        return toResponse(roomTypeRepository.save(new RoomType(request.name(), request.description())));
    }

    public RoomTypeResponse update(Long id, RoomTypeRequest request) {
        RoomType type = findEntity(id);
        if (roomTypeRepository.existsByNameIgnoreCaseAndIdNot(request.name().trim(), id)) {
            throw new BusinessRuleException("Тип номера с таким названием уже существует");
        }
        type.updateDetails(request.name(), request.description());
        return toResponse(roomTypeRepository.save(type));
    }

    public void delete(Long id) {
        RoomType type = findEntity(id);
        if (roomRepository.existsByRoomType_Id(id)) {
            throw new BusinessRuleException("Сначала переназначьте или удалите номера этого типа");
        }
        roomTypeRepository.delete(type);
    }

    private RoomType findEntity(Long id) {
        return roomTypeRepository.findById(id).orElseThrow(() -> new RoomTypeNotFoundException(id));
    }

    private RoomTypeResponse toResponse(RoomType type) {
        return new RoomTypeResponse(type.getId(), type.getName(), type.getDescription());
    }
}
