package com.bloodbank.bloodbankdonormanagementsystem.service;

import com.bloodbank.bloodbankdonormanagementsystem.dto.BloodRequestCreateDto;
import com.bloodbank.bloodbankdonormanagementsystem.dto.BloodRequestResponseDto;
import com.bloodbank.bloodbankdonormanagementsystem.persistence.entity.BloodRequestJpaEntity;
import com.bloodbank.bloodbankdonormanagementsystem.persistence.jpa.SpringDataBloodRequestRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import com.bloodbank.bloodbankdonormanagementsystem.persistence.entity.UnitIssuanceJpaEntity;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BloodRequestServiceTest {

    @Mock
    private SpringDataBloodRequestRepository requestRepository;

    private BloodRequestService service;
    private Instant fixedNow;

    @BeforeEach
    void setUp() {
        fixedNow = Instant.parse("2026-12-29T00:00:00Z");
        Clock fixedClock = Clock.fixed(fixedNow, ZoneOffset.UTC);
        service = new BloodRequestService(requestRepository, fixedClock);
    }

    private BloodRequestCreateDto sampleDto() {
        return new BloodRequestCreateDto("City Hospital", "O+", "RBC", 2, "HIGH");
    }

    private BloodRequestJpaEntity sampleEntity(String id, String status) {
        return new BloodRequestJpaEntity(id, "City Hospital", "O+", "RBC", 2, "HIGH", status, fixedNow);
    }

    @Test
    void createSavesAndReturnsOpenRequest() {
        when(requestRepository.existsById(anyString())).thenReturn(false);
        when(requestRepository.save(any(BloodRequestJpaEntity.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        BloodRequestResponseDto response = service.create(sampleDto());

        assertEquals("City Hospital", response.hospitalName());
        assertEquals("OPEN", response.status());
        verify(requestRepository).save(any(BloodRequestJpaEntity.class));
    }

    @Test
    void findAllWithValidSortReturnsMappedPage() {
        Pageable pageable = PageRequest.of(0, 10, Sort.by("urgency").descending());
        BloodRequestJpaEntity entity = sampleEntity("REQ-1", "OPEN");
        when(requestRepository.findAll(pageable)).thenReturn(new PageImpl<>(List.of(entity)));

        Page<BloodRequestResponseDto> page = service.findAll(pageable);

        assertEquals(1, page.getTotalElements());
        assertEquals("REQ-1", page.getContent().get(0).requestId());
    }

    @Test
    void findAllWithInvalidSortThrowsIllegalArgument() {
        Pageable invalid = PageRequest.of(0, 10, Sort.by("hospitalName"));
        assertThrows(IllegalArgumentException.class, () -> service.findAll(invalid));
    }

    @Test
    void findByIdReturnsExistingAndThrowsWhenMissing() {
        BloodRequestJpaEntity entity = sampleEntity("REQ-2", "OPEN");
        when(requestRepository.findById("REQ-2")).thenReturn(Optional.of(entity));
        when(requestRepository.findById("REQ-MISSING")).thenReturn(Optional.empty());

        assertEquals("REQ-2", service.findById("REQ-2").requestId());
        assertThrows(NoSuchElementException.class, () -> service.findById("REQ-MISSING"));
    }

    @Test
    void updateSucceedsWhenOpenAndNoIssuances() {
        BloodRequestJpaEntity entity = sampleEntity("REQ-3", "OPEN");
        when(requestRepository.findById("REQ-3")).thenReturn(Optional.of(entity));
        when(requestRepository.save(entity)).thenReturn(entity);

        BloodRequestResponseDto updated = service.update("REQ-3", sampleDto());
        assertEquals("REQ-3", updated.requestId());
    }

    @Test
    void updateFailsWhenClosedOrAlreadyIssued() {
        BloodRequestJpaEntity closed = sampleEntity("REQ-4", "CANCELLED");
        when(requestRepository.findById("REQ-4")).thenReturn(Optional.of(closed));
        assertThrows(IllegalStateException.class, () -> service.update("REQ-4", sampleDto()));

        BloodRequestJpaEntity issued = mock(BloodRequestJpaEntity.class);
        lenient().when(issued.getRequestId()).thenReturn("REQ-5");
        when(issued.getStatus()).thenReturn("OPEN");
        when(issued.getIssuances()).thenReturn(List.of(mock(UnitIssuanceJpaEntity.class)));
        when(requestRepository.findById("REQ-5")).thenReturn(Optional.of(issued));
        assertThrows(IllegalStateException.class, () -> service.update("REQ-5", sampleDto()));
    }

    @Test
    void cancelUpdatesStatusToCancelled() {
        BloodRequestJpaEntity entity = sampleEntity("REQ-6", "OPEN");
        when(requestRepository.findById("REQ-6")).thenReturn(Optional.of(entity));
        when(requestRepository.save(entity)).thenReturn(entity);

        BloodRequestResponseDto cancelled = service.cancel("REQ-6");
        assertEquals("CANCELLED", cancelled.status());
    }
}