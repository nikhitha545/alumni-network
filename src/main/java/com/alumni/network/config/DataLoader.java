package com.alumni.network.config;

import com.alumni.network.model.Admin;
import com.alumni.network.repository.AdminRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataLoader implements CommandLineRunner {
    
    @Autowired
    private AdminRepository adminRepository;
    
    @Override
    public void run(String... args) throws Exception {
        // Create default admin if not exists
        if (adminRepository.findByEmail("admin@alumni.com").isEmpty()) {
            Admin admin = new Admin();
            admin.setName("System Admin");
            admin.setEmail("admin@alumni.com");
            admin.setPasswordHash(PasswordUtil.hashPassword("admin"));
            admin.setRole("ADMIN");
            admin.setDepartment("IT");
            adminRepository.save(admin);
            System.out.println("Default admin created: admin@alumni.com / admin");
        }
        
        // Print application URLs
        System.out.println("\n" + "=".repeat(80));
        System.out.println("🎓 JNTUA CEK Alumni Network Portal Started Successfully!");
        System.out.println("=".repeat(80));
        System.out.println("📱 Frontend Portal: http://localhost:7860");
        System.out.println("🔐 Admin Panel: http://localhost:7860/pages/admin_login.html");
        System.out.println("👨‍🎓 Student Login: http://localhost:7860/pages/login.html");
        System.out.println("👔 Alumni Login: http://localhost:7860/pages/alumni_login.html");
        System.out.println("📊 Admin Credentials: admin@alumni.com / admin");
        System.out.println("=".repeat(80) + "\n");
    }
}