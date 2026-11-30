package com.school.classroom;

import com.school.classroom.room.*;
import com.school.classroom.schoolclass.SchoolClassRepository;
import com.school.common.exception.BadRequestException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RoomServiceTest {

    @Mock
    private RoomRepository roomRepository;

    @Mock
    private SchoolClassRepository schoolClassRepository;

    @InjectMocks
    private RoomService roomService;

    @Test
    @DisplayName("បង្កើតបន្ទប់រៀនថ្មីជោគជ័យ")
    void testCreateRoom_Success() {
        CreateRoomRequest req = new CreateRoomRequest();
        req.setName("បន្ទប់ ១០១");
        req.setCapacity(45);
        req.setType("CLASSROOM");
        req.setBranchId(1L);

        when(roomRepository.existsByNameIgnoreCaseAndBranchIdAndIsDeleted("បន្ទប់ ១០១", 1L, 0)).thenReturn(false);

        Room saved = new Room("បន្ទប់ ១០១", 45, "CLASSROOM", 1L);
        saved.setId(1L);
        when(roomRepository.save(any(Room.class))).thenReturn(saved);

        RoomDto dto = roomService.createRoom(req);
        assertNotNull(dto);
        assertEquals("បន្ទប់ ១០១", dto.getName());
        assertEquals(45, dto.getCapacity());
    }

    @Test
    @DisplayName("បង្កើតបន្ទប់ដែលមានចំណុះ <= 0 ត្រូវបដិសេធ")
    void testCreateRoom_InvalidCapacity_ThrowsException() {
        CreateRoomRequest req = new CreateRoomRequest();
        req.setName("បន្ទប់ ១០១");
        req.setCapacity(0);
        req.setType("CLASSROOM");

        assertThrows(BadRequestException.class, () -> roomService.createRoom(req));
    }

    @Test
    @DisplayName("បង្កើតបន្ទប់ដែលមានឈ្មោះជាន់គ្នា ត្រូវបដិសេធ")
    void testCreateRoom_DuplicateName_ThrowsException() {
        CreateRoomRequest req = new CreateRoomRequest();
        req.setName("បន្ទប់ ១០១");
        req.setCapacity(40);
        req.setType("CLASSROOM");
        req.setBranchId(1L);

        when(roomRepository.existsByNameIgnoreCaseAndBranchIdAndIsDeleted("បន្ទប់ ១០១", 1L, 0)).thenReturn(true);

        assertThrows(BadRequestException.class, () -> roomService.createRoom(req));
    }

    @Test
    @DisplayName("លុបបន្ទប់ដែលកំពុងត្រូវបានប្រើប្រាស់ដោយថ្នាក់រៀន ត្រូវបដិសេធ")
    void testDeleteRoom_InUse_ThrowsException() {
        Room r = new Room("បន្ទប់ ១០១", 45, "CLASSROOM", 1L);
        r.setId(1L);
        when(roomRepository.findByIdAndIsDeleted(1L, 0)).thenReturn(Optional.of(r));
        when(schoolClassRepository.existsByRoomIdAndIsDeleted(1L, 0)).thenReturn(true);

        assertThrows(BadRequestException.class, () -> roomService.deleteRoom(1L));
    }
}
