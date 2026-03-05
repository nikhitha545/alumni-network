package com.alumni.network;

import com.alumni.network.config.PasswordUtil;
import com.alumni.network.model.Admin;
import com.alumni.network.repository.AdminRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class AlumniNetworkApplication implements CommandLineRunner {
    
    @Autowired
    private AdminRepository adminRepository;
    
    public static void main(String[] args) {
        SpringApplication.run(AlumniNetworkApplication.class, args);
    }
    
    @Override
    public void run(String... args) throws Exception {
        // Create default admin if not exists
        if (adminRepository.findByEmail("admin@cek.ac.in").isEmpty()) {
            Admin admin = new Admin();
            admin.setName("CEK Admin");
            admin.setEmail("admin@cek.ac.in");
            admin.setPasswordHash(PasswordUtil.hashPassword("admin123"));
            admin.setRole("ADMIN");
            admin.setDepartment("Administration");
            adminRepository.save(admin);
            System.out.println("Default admin created: admin@cek.ac.in / admin123");
        }
    }
}
