package com.amarnath.electrical.config;

import com.amarnath.electrical.controller.AdminController;
import com.amarnath.electrical.model.AdminUser;
import com.amarnath.electrical.model.ContactMessage;
import com.amarnath.electrical.model.Project;
import com.amarnath.electrical.model.QuoteRequest;
import com.amarnath.electrical.model.Testimonial;
import com.amarnath.electrical.repository.AdminUserRepository;
import com.amarnath.electrical.repository.ContactMessageRepository;
import com.amarnath.electrical.repository.ProjectRepository;
import com.amarnath.electrical.repository.QuoteRequestRepository;
import com.amarnath.electrical.repository.TestimonialRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
public class DatabaseSeeder implements CommandLineRunner {

    @Autowired
    private AdminUserRepository adminUserRepository;

    @Autowired
    private ProjectRepository projectRepository;

    @Autowired
    private ContactMessageRepository contactMessageRepository;

    @Autowired
    private QuoteRequestRepository quoteRequestRepository;

    @Autowired
    private TestimonialRepository testimonialRepository;

    @Autowired
    private javax.sql.DataSource dataSource;

    @Override
    public void run(String... args) throws Exception {
        // Verify we are not connected to the 'sys' schema or an empty catalog
        try (java.sql.Connection conn = dataSource.getConnection()) {
            String catalog = conn.getCatalog();
            if (catalog == null || catalog.trim().isEmpty() || "sys".equalsIgnoreCase(catalog)) {
                System.err.println("=================================================================");
                System.err.println(" ERROR: Connected to invalid database catalog: '" + catalog + "'");
                System.err.println(" Please update SPRING_DATASOURCE_URL to include a database name.");
                System.err.println("=================================================================");
                throw new IllegalStateException("⚠️ CRITICAL: The application is connected to the default system database '" + catalog + "' or no database name was specified in SPRING_DATASOURCE_URL. Adjust your URL to point to a valid application database (e.g., /defaultdb or /test).");
            }
            System.out.println("[DatabaseSeeder] Connected successfully to database catalog: " + catalog);
        }

        // 1. Seed/Update Default Admin
        String adminUsername = System.getenv("ADMIN_USERNAME");
        String adminPassword = System.getenv("ADMIN_PASSWORD");

        if (adminUsername == null || adminUsername.trim().isEmpty()) {
            adminUsername = "admin";
        }

        boolean usingFallback = false;
        if (adminPassword == null || adminPassword.trim().isEmpty()) {
            adminPassword = "AdminPassword123!"; // Strong fallback password matching regex complexity policy
            usingFallback = true;
        }

        String adminPasswordHash = AdminController.hashPassword(adminPassword);
        java.util.Optional<AdminUser> existingAdminOpt = adminUserRepository.findByUsername(adminUsername);
        
        if (existingAdminOpt.isPresent()) {
            AdminUser existingAdmin = existingAdminOpt.get();
            existingAdmin.setPasswordHash(adminPasswordHash);
            existingAdmin.setName("Amarnath Admin");
            adminUserRepository.save(existingAdmin);
            System.out.println("[DatabaseSeeder] Successfully updated existing administrator credentials (username: " + adminUsername + ").");
        } else {
            AdminUser defaultAdmin = new AdminUser(adminUsername, adminPasswordHash, "Amarnath Admin");
            adminUserRepository.save(defaultAdmin);
            System.out.println("[DatabaseSeeder] Successfully registered new administrator (username: " + adminUsername + ").");
        }

        if (usingFallback) {
            System.out.println("=================================================================");
            System.out.println(" WARNING: ADMIN_PASSWORD environment variable was not configured!");
            System.out.println(" Fallback password 'AdminPassword123!' has been set for admin.");
            System.out.println("=================================================================");
        } else {
            System.out.println("[DatabaseSeeder] Loaded administrator credentials from environment variables.");
        }

        System.out.println("[DatabaseSeeder] Current admin users registered:");
        for (AdminUser u : adminUserRepository.findAll()) {
            System.out.println(" - ID: " + u.getId() + ", Username: " + u.getUsername() + ", Name: " + u.getName());
        }

        // 2. Seed Default Projects
        if (projectRepository.count() == 0) {
            projectRepository.save(new Project(
                "Sleek Smart Home Wiring",
                "RESIDENTIAL",
                "/images/project-residential.png",
                "Complete flat electrical wiring with smart automation panels, custom ambient light controller, and modern switchboard installations by Amarnath Electrical.",
                LocalDate.now().minusMonths(2)
            ));

            projectRepository.save(new Project(
                "Corporate Office Fitting",
                "COMMERCIAL",
                "/images/project-commercial.png",
                "Structured server room cable routing, modular workstation sockets, safety MCB cabinets, and decorative ceiling lights designed by Amarnath experts.",
                LocalDate.now().minusMonths(1)
            ));

            projectRepository.save(new Project(
                "City General Hospital Wing",
                "HOSPITAL",
                "/images/project-hospital.png",
                "Emergency backup power line wiring, double insulated safety grounding, ICU patient console systems, and modular safety switches.",
                LocalDate.now().minusDays(15)
            ));

            projectRepository.save(new Project(
                "Automobile Assembly Line Panel",
                "INDUSTRIAL",
                "/images/project-industrial.png",
                "Robust 3-phase heavy machine power connectivity, centralized control panel integration, and high-voltage circuit breakers.",
                LocalDate.now().minusMonths(3)
            ));

            System.out.println("[DatabaseSeeder] Standard projects seeded in the gallery.");
        }

        // 3. Seed Default Testimonials dynamically
        if (testimonialRepository.count() == 0) {
            testimonialRepository.save(new Testimonial(
                "Rajesh Kumar",
                "Homeowner, Duplex Apartment",
                "Amarnath Electrical did the complete wiring and switchboard fittings for our flat. Their master technicians were highly professional, neat, and completed on schedule. Absolutely clean work!",
                5
            ));

            testimonialRepository.save(new Testimonial(
                "Meera Patel",
                "Operations Director, DesignHub",
                "We contracted them for structured computer network cabling and ceiling LED paneling for our new 80-seater office layout. The execution was brilliant, with perfect server room routing.",
                5
            ));

            testimonialRepository.save(new Testimonial(
                "Dr. Anil Mehta",
                "Trustee, City General Hospital",
                "Superb experience on ICU emergency wiring! They installed backup generator line configurations and hospital safety systems. Exceptional knowledge of critical medical codes.",
                5
            ));

            System.out.println("[DatabaseSeeder] Dynamic client testimonials seeded in MySQL.");
        }

        // 4. Seed some mock contact messages for demonstration
        if (contactMessageRepository.count() == 0) {
            contactMessageRepository.save(new ContactMessage(
                "Rajesh Kumar",
                "rajesh.kumar@gmail.com",
                "9876543210",
                "House rewiring inquiry",
                "Need complete rewiring for a 3BHK duplex apartment in Bhayandar. Please call to schedule an inspection."
            ));

            contactMessageRepository.save(new ContactMessage(
                "Dr. Anil Mehta",
                "anil.mehta@cityhospital.org",
                "9821098765",
                "ICU Panel Installation",
                "Looking to set up centralized electrical switches and safety lines for our upcoming ICU extension wing."
            ));
            System.out.println("[DatabaseSeeder] Demo contact messages seeded.");
        }
        
        // 5. Seed a quote request
        if (quoteRequestRepository.count() == 0) {
            quoteRequestRepository.save(new QuoteRequest(
                "Meera Patel",
                "meera.patel@designhub.in",
                "9123456789",
                "Office Wiring",
                "Bhayandar West, Thane",
                "Need high-fidelity office cable routing for a 50-seater open workspace, including standard MCB distribution board installation.",
                null
            ));
            System.out.println("[DatabaseSeeder] Demo quote requests seeded.");
        }
    }
}
