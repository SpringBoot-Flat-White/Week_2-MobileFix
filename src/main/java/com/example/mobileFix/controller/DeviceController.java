package com.example.mobileFix.controller;

import com.example.mobileFix.dto.DeviceDTO;
import com.example.mobileFix.service.DeviceService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * REST Controller for Device endpoints.
 */
@RestController
@RequestMapping("/api/devices")
public class DeviceController {

    @Autowired
    private DeviceService deviceService;

    /**
     * GET /api/devices - Retrieve all devices with pagination
     * All authenticated users can view devices
     */
    @GetMapping
    @PreAuthorize("hasAnyRole('USER', 'TECH', 'ADMIN')")
    public ResponseEntity<Page<DeviceDTO>> getAllDevices(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(deviceService.getAllDevices(pageable));
    }

    /**
     * GET /api/devices/{id} - Get device by ID
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('USER', 'TECH', 'ADMIN')")
    public ResponseEntity<DeviceDTO> getDeviceById(@PathVariable Long id) {
        return ResponseEntity.ok(deviceService.getDeviceById(id));
    }

    /**
     * POST /api/devices - Create a new device
     * Only ADMIN can create devices
     */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<DeviceDTO> createDevice(@Valid @RequestBody DeviceDTO deviceDTO) {
        DeviceDTO createdDevice = deviceService.createDevice(deviceDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdDevice);
    }

    /**
     * PUT /api/devices/{id} - Update device
     * Only ADMIN can update devices
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<DeviceDTO> updateDevice(
            @PathVariable Long id,
            @Valid @RequestBody DeviceDTO deviceDTO) {
        DeviceDTO updatedDevice = deviceService.updateDevice(id, deviceDTO);
        return ResponseEntity.ok(updatedDevice);
    }

    /**
     * DELETE /api/devices/{id} - Delete device
     * Only ADMIN can delete devices
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteDevice(@PathVariable Long id) {
        deviceService.deleteDevice(id);
        return ResponseEntity.noContent().build();
    }
}
