package com.school.classroom.room;

import com.school.classroom.schoolclass.SchoolClassRepository;
import com.school.common.dto.PageResponse;
import com.school.common.exception.BadRequestException;
import com.school.common.exception.ResourceNotFoundException;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * សេវាកម្មគ្រប់គ្រងបន្ទប់រៀន (Room Service)
 */
@Service
public class RoomService {

    private final RoomRepository roomRepository;
    private final SchoolClassRepository schoolClassRepository;

    public RoomService(RoomRepository roomRepository, @Lazy SchoolClassRepository schoolClassRepository) {
        this.roomRepository = roomRepository;
        this.schoolClassRepository = schoolClassRepository;
    }

    @Transactional(readOnly = true)
    public PageResponse<RoomDto> searchRooms(String keyword, String type, Long branchId, Pageable pageable) {
        Page<Room> page = roomRepository.searchRooms(keyword, type, branchId, pageable);
        List<RoomDto> dtoList = page.getContent().stream()
                .map(RoomDto::fromEntity)
                .toList();
        return PageResponse.of(dtoList, page);
    }

    @Transactional(readOnly = true)
    public List<RoomDto> getAllActiveRooms(Long branchId) {
        List<Room> list;
        if (branchId != null) {
            list = roomRepository.findAllByBranchIdAndIsDeletedAndIsActiveOrderByNameAsc(branchId, 0, 1);
        } else {
            list = roomRepository.findAllByIsDeletedAndIsActiveOrderByNameAsc(0, 1);
        }
        return list.stream().map(RoomDto::fromEntity).toList();
    }

    @Transactional(readOnly = true)
    public RoomDto getRoomById(Long id) {
        Room room = roomRepository.findByIdAndIsDeleted(id, 0)
                .orElseThrow(() -> new ResourceNotFoundException("រកមិនឃើញបន្ទប់ដែលមានលេខសម្គាល់ " + id));
        return RoomDto.fromEntity(room);
    }

    @Transactional
    public RoomDto createRoom(CreateRoomRequest request) {
        if (request.getCapacity() <= 0) {
            throw new BadRequestException("ចំណុះបន្ទប់ត្រូវតែធំជាង 0!");
        }

        Long branchId = request.getBranchId() != null ? request.getBranchId() : 1L;
        if (roomRepository.existsByNameIgnoreCaseAndBranchIdAndIsDeleted(request.getName().trim(), branchId, 0)) {
            throw new BadRequestException("ឈ្មោះបន្ទប់ '" + request.getName() + "' នេះមានរួចហើយនៅក្នុងសាខានេះ!");
        }

        Room room = new Room();
        room.setName(request.getName().trim());
        room.setCapacity(request.getCapacity());
        room.setType(request.getType() != null ? request.getType() : "CLASSROOM");
        room.setBranchId(branchId);
        room.setIsActive(request.getIsActive() != null ? request.getIsActive() : 1);

        Room saved = roomRepository.save(room);
        return RoomDto.fromEntity(saved);
    }

    @Transactional
    public RoomDto updateRoom(Long id, UpdateRoomRequest request) {
        Room room = roomRepository.findByIdAndIsDeleted(id, 0)
                .orElseThrow(() -> new ResourceNotFoundException("រកមិនឃើញបន្ទប់ដែលមានលេខសម្គាល់ " + id));

        if (request.getCapacity() <= 0) {
            throw new BadRequestException("ចំណុះបន្ទប់ត្រូវតែធំជាង 0!");
        }

        Long branchId = request.getBranchId() != null ? request.getBranchId() : room.getBranchId();
        if (roomRepository.existsByNameIgnoreCaseAndBranchIdAndIdNotAndIsDeleted(request.getName().trim(), branchId, id, 0)) {
            throw new BadRequestException("ឈ្មោះបន្ទប់ '" + request.getName() + "' នេះមានរួចហើយនៅក្នុងសាខានេះ!");
        }

        room.setName(request.getName().trim());
        room.setCapacity(request.getCapacity());
        if (request.getType() != null) {
            room.setType(request.getType());
        }
        room.setBranchId(branchId);
        if (request.getIsActive() != null) {
            room.setIsActive(request.getIsActive());
        }

        Room updated = roomRepository.save(room);
        return RoomDto.fromEntity(updated);
    }

    @Transactional
    public void deleteRoom(Long id) {
        Room room = roomRepository.findByIdAndIsDeleted(id, 0)
                .orElseThrow(() -> new ResourceNotFoundException("រកមិនឃើញបន្ទប់ដែលមានលេខសម្គាល់ " + id));

        if (schoolClassRepository.existsByRoomIdAndIsDeleted(id, 0)) {
            throw new BadRequestException("មិនអាចលុបបន្ទប់រៀននេះបានឡើយ ព្រោះកំពុងត្រូវបានប្រើប្រាស់ដោយថ្នាក់រៀន!");
        }

        room.setIsDeleted(1);
        roomRepository.save(room);
    }
}
