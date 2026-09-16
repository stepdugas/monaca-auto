package com.dealership.api.controller;

import com.dealership.api.dto.ContactRequest;
import com.dealership.api.model.Car;
import com.dealership.api.model.ContactSubmission;
import com.dealership.api.repository.CarRepository;
import com.dealership.api.service.ContactService;
import com.dealership.api.service.DealershipConfigService;
import com.dealership.api.service.EmailService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.text.NumberFormat;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * REST controller for contact form submissions and client intake.
 *
 * Public:  POST /api/contact                    (vehicle inquiry)
 * Public:  POST /api/client-intake              (client intake form)
 * Public:  GET  /api/public/settings            (site config for frontend)
 * Admin:   GET  /api/admin/contacts             (view submissions)
 */
@RestController
public class ContactController {

    private final ContactService contactService;
    private final EmailService emailService;
    private final DealershipConfigService configService;
    private final CarRepository carRepository;

    @Value("${dealership.site.url}")
    private String siteUrl;

    public ContactController(ContactService contactService, EmailService emailService,
                             DealershipConfigService configService, CarRepository carRepository) {
        this.contactService = contactService;
        this.emailService = emailService;
        this.configService = configService;
        this.carRepository = carRepository;
    }

    /** Keys that must never be exposed on the public settings endpoint. */
    private static final Set<String> SENSITIVE_KEYS = Set.of(
        "admin_password", "manager_password", "notification_email"
    );

    /**
     * GET /api/public/settings — returns dealership config for the frontend,
     * with sensitive keys filtered out.
     * No authentication required.
     */
    @GetMapping("/api/public/settings")
    public ResponseEntity<Map<String, String>> getPublicSettings() {
        Map<String, String> all = configService.getAll();
        Map<String, String> safe = new HashMap<>(all);
        SENSITIVE_KEYS.forEach(safe::remove);
        return ResponseEntity.ok(safe);
    }

    /**
     * POST /api/contact — submit a contact form (public, vehicle inquiry)
     */
    @PostMapping("/api/contact")
    public ResponseEntity<ContactSubmission> submit(@Valid @RequestBody ContactRequest req) {
        ContactSubmission saved = contactService.save(req);
        String notificationEmail = configService.get("notification_email");
        if (notificationEmail != null && !notificationEmail.isBlank()) {
            Car car = saved.getCarId() != null
                ? carRepository.findById(saved.getCarId()).orElse(null)
                : null;
            String subjectLine = buildSubjectLine(car, req.getSubject());
            String contextBlock = buildContextBlock(car, saved.getCarId(), req.getSubject());
            emailService.sendContactFormEmail(
                notificationEmail, subjectLine,
                saved.getName(), saved.getEmail(), saved.getPhone(),
                saved.getMessage(), contextBlock);
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    /** Format a Car as "2019 Ford F-150 XLT" (trim omitted if blank). */
    private static String carHeadline(Car car) {
        StringBuilder s = new StringBuilder();
        s.append(car.getYear()).append(' ').append(car.getMake()).append(' ').append(car.getModel());
        if (car.getTrim() != null && !car.getTrim().isBlank()) s.append(' ').append(car.getTrim());
        return s.toString();
    }

    private String buildSubjectLine(Car car, String customerSubject) {
        if (car != null) return "New Inquiry: " + carHeadline(car);
        if (customerSubject != null && !customerSubject.isBlank()) return "New Inquiry: " + customerSubject;
        return "New Website Inquiry";
    }

    /** Multi-line block placed above the customer's message in the email body. */
    private String buildContextBlock(Car car, Long carId, String customerSubject) {
        if (car != null) {
            StringBuilder b = new StringBuilder("Vehicle: ").append(carHeadline(car));
            if (car.getPrice() != null) {
                b.append(" — ").append(NumberFormat.getCurrencyInstance(Locale.US).format(car.getPrice()));
            }
            if (car.getVin() != null && !car.getVin().isBlank()) b.append("\nVIN:     ").append(car.getVin());
            b.append("\nLink:    ").append(siteUrl).append("/inventory/").append(car.getId());
            return b.toString();
        }
        // Car was referenced but no longer exists — surface the stale ID rather than swallowing it.
        if (carId != null) return "Vehicle: (car #" + carId + " no longer in inventory)";
        if (customerSubject != null && !customerSubject.isBlank()) return "Subject: " + customerSubject;
        return null;
    }

    /**
     * POST /api/financing-application — built-in financing application form (public)
     * Emails the dealer's notification_email with the applicant's info.
     */
    @PostMapping("/api/financing-application")
    public ResponseEntity<Map<String, String>> submitFinancingApplication(@RequestBody Map<String, String> body) {
        String notificationEmail = configService.get("notification_email");
        if (notificationEmail == null || notificationEmail.isBlank()) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(Map.of("error", "Dealer notification email is not configured."));
        }
        emailService.sendFinancingApplicationEmail(
            notificationEmail,
            body.get("name"),
            body.get("email"),
            body.get("phone"),
            body.get("employment"),
            body.get("monthlyIncome"),
            body.get("notes")
        );
        return ResponseEntity.ok(Map.of("message", "Application submitted successfully."));
    }

    /**
     * POST /api/schedule-service — service appointment request (public)
     */
    @PostMapping("/api/schedule-service")
    public ResponseEntity<Map<String, String>> scheduleService(@RequestBody Map<String, String> body) {
        String notificationEmail = configService.get("notification_email");
        if (notificationEmail == null || notificationEmail.isBlank()) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(Map.of("error", "Dealer notification email is not configured."));
        }
        emailService.sendServiceAppointmentEmail(notificationEmail, body);
        return ResponseEntity.ok(Map.of("message", "Appointment request submitted successfully."));
    }

    /**
     * GET /api/admin/contacts — list all submissions (admin only)
     */
    @GetMapping("/api/admin/contacts")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<ContactSubmission>> getAll() {
        return ResponseEntity.ok(contactService.findAll());
    }

    /**
     * GET /api/admin/dashboard — summary stats for the admin dashboard home page.
     */
    @GetMapping("/api/admin/dashboard")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> getDashboard() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("carsAvailable", carRepository.countByStatus("available"));
        stats.put("carsPending",   carRepository.countByStatus("pending"));
        stats.put("carsSold",      carRepository.countByStatus("sold"));
        stats.put("totalContacts", contactService.findAll().size());
        // Most recent 5 contacts
        List<ContactSubmission> recent = contactService.findAll();
        stats.put("recentContacts", recent.subList(0, Math.min(5, recent.size())));
        return ResponseEntity.ok(stats);
    }
}
