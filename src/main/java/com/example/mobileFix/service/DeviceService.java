package com.example.mobileFix.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.mobileFix.dto.DeviceDTO;
import com.example.mobileFix.exception.BusinessException;
import com.example.mobileFix.exception.ResourceNotFoundException;
import com.example.mobileFix.model.Device;
import com.example.mobileFix.repository.DeviceRepository;

/**
 * Service layer for Device management.
 * Contains business logic for device operations.
 */
@Service
@Transactional
public class DeviceService {

    @Autowired
    private DeviceRepository deviceRepository;

    /**
     * Retrieve all devices with pagination.
     */
    public Page<DeviceDTO> getAllDevices(Pageable pageable) {
        return deviceRepository.findAll(pageable)
                .map(this::convertToDTO);
    }

    /**
     * Get device by ID.
     * 
     * @param id Device ID
     * @return DeviceDTO
     * @throws ResourceNotFoundException if device not found
     */
    public DeviceDTO getDeviceById(Long id) {
        Device device = deviceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Device not found with ID: " + id));
        return convertToDTO(device);
    }

    /**
     * Create a new device.
     * 
     * @param deviceDTO Device data
     * @return Created DeviceDTO
     * @throws BusinessException if serial number already exists
     */
    public DeviceDTO createDevice(DeviceDTO deviceDTO) {
        // Check for duplicate serial number
        if (deviceDTO.getSerialNumber() != null && !deviceDTO.getSerialNumber().isEmpty()) {
            deviceRepository.findBySerialNumber(deviceDTO.getSerialNumber())
                    .ifPresent(device -> {
                        throw new BusinessException("Device with serial number already exists: " + deviceDTO.getSerialNumber());
                    });
        }

        Device device = new Device();
        device.setBrand(deviceDTO.getBrand());
        device.setModel(deviceDTO.getModel());
        device.setSerialNumber(deviceDTO.getSerialNumber());

        try {
            Device savedDevice = deviceRepository.save(device);
            return convertToDTO(savedDevice);
        } catch (DataIntegrityViolationException e) {
            if (e.getMessage().contains("serial_number") || e.getMessage().contains("SERIAL_NUMBER")) {
                throw new BusinessException("Device with serial number already exists: " + deviceDTO.getSerialNumber());
            }
            throw e;
        }
    }

    /**
     * Update an existing device.
     * 
     * @param id Device ID
     * @param deviceDTO Updated device data
     * @return Updated DeviceDTO
     * @throws ResourceNotFoundException if device not found
     */
    public DeviceDTO updateDevice(Long id, DeviceDTO deviceDTO) {
        Device device = deviceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Device not found with ID: " + id));

        // Check for duplicate serial number (if serial number is being changed)
        if (deviceDTO.getSerialNumber() != null && 
            !deviceDTO.getSerialNumber().isEmpty() &&
            !deviceDTO.getSerialNumber().equals(device.getSerialNumber())) {
            deviceRepository.findBySerialNumber(deviceDTO.getSerialNumber())
                    .ifPresent(d -> {
                        throw new BusinessException("Device with serial number already exists: " + deviceDTO.getSerialNumber());
                    });
        }

        device.setBrand(deviceDTO.getBrand());
        device.setModel(deviceDTO.getModel());
        device.setSerialNumber(deviceDTO.getSerialNumber());

        try {
            Device updatedDevice = deviceRepository.save(device);
            return convertToDTO(updatedDevice);
        } catch (DataIntegrityViolationException e) {
            if (e.getMessage().contains("serial_number") || e.getMessage().contains("SERIAL_NUMBER")) {
                throw new BusinessException("Device with serial number already exists: " + deviceDTO.getSerialNumber());
            }
            throw e;
        }
    }

    /**
     * Delete a device.
     * 
     * @param id Device ID
     * @throws ResourceNotFoundException if device not found
     */
    public void deleteDevice(Long id) {
        Device device = deviceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Device not found with ID: " + id));
        deviceRepository.delete(device);
    }

    /**
     * Convert Device entity to DeviceDTO.
     */
    private DeviceDTO convertToDTO(Device device) {
        return new DeviceDTO(
                device.getId(),
                device.getBrand(),
                device.getModel(),
                device.getSerialNumber()
        );
    }
}
