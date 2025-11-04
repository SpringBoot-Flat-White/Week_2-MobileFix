package com.example.mobileFix.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.env.Environment;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.example.mobileFix.model.Device;
import com.example.mobileFix.model.RepairOrder;
import com.example.mobileFix.model.User;
import com.example.mobileFix.model.enums.OrderStatus;
import com.example.mobileFix.model.enums.Role;
import com.example.mobileFix.repository.DeviceRepository;
import com.example.mobileFix.repository.OrderRepository;
import com.example.mobileFix.repository.UserRepository;

/**
 * Data loader for initializing test data on application startup.
 */
@Component
public class DataLoader implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private DeviceRepository deviceRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private Environment environment;

    @Override
    public void run(String... args) throws Exception {
        // Skip data loading for test profile
        String[] profiles = environment.getActiveProfiles();
        for (String profile : profiles) {
            if ("test".equals(profile)) {
                return;
            }
        }

        // Check if data already exists
        if (userRepository.count() > 0) {
            return;
        }

        // Create users
        User customerUser = new User();
        customerUser.setUsername("user");
        customerUser.setPassword(passwordEncoder.encode("user123"));
        customerUser.setRole(Role.USER);
        customerUser.setFullName("John Smith");
        customerUser.setEmail("john.smith@example.com");
        customerUser.setEnabled(true);
        customerUser = userRepository.save(customerUser);

        User technician = new User();
        technician.setUsername("tech");
        technician.setPassword(passwordEncoder.encode("tech123"));
        technician.setRole(Role.TECH);
        technician.setFullName("Jane Doe");
        technician.setEmail("jane.doe@example.com");
        technician.setEnabled(true);
        technician = userRepository.save(technician);

        User admin = new User();
        admin.setUsername("admin");
        admin.setPassword(passwordEncoder.encode("admin123"));
        admin.setRole(Role.ADMIN);
        admin.setFullName("Bob Johnson");
        admin.setEmail("bob.johnson@example.com");
        admin.setEnabled(true);
        admin = userRepository.save(admin);

        // Create devices
        Device device1 = new Device("Apple", "iPhone 14 Pro", "SN001");
        device1 = deviceRepository.save(device1);

        Device device2 = new Device("Samsung", "Galaxy S23", "SN002");
        device2 = deviceRepository.save(device2);

        Device device3 = new Device("Google", "Pixel 7", "SN003");
        device3 = deviceRepository.save(device3);

        // Create orders
        RepairOrder order1 = new RepairOrder(customerUser, device1, "Screen is cracked and display is not working properly");
        order1.setStatus(OrderStatus.PENDING);
        order1 = orderRepository.save(order1);

        RepairOrder order2 = new RepairOrder(customerUser, device2, "Battery drains quickly and phone overheats during use");
        order2.setStatus(OrderStatus.IN_PROGRESS);
        order2.setAssignedTech(technician);
        order2.setTechNotes("Battery replacement in progress");
        order2 = orderRepository.save(order2);

        RepairOrder order3 = new RepairOrder(customerUser, device3, "Microphone is not working during calls");
        order3.setStatus(OrderStatus.READY);
        order3.setAssignedTech(technician);
        order3.setTechNotes("Microphone replaced successfully");
        order3 = orderRepository.save(order3);
    }
}
