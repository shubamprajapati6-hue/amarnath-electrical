package com.amarnath.electrical.service;

import com.amarnath.electrical.model.Customer;
import com.amarnath.electrical.model.QuoteRequest;
import com.amarnath.electrical.repository.CustomerRepository;
import com.amarnath.electrical.repository.QuoteRequestRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.UUID;

@Service
public class QuoteRequestService {

    @Autowired
    private QuoteRequestRepository quoteRequestRepository;

    @Autowired
    private CustomerRepository customerRepository;

    @Value("${upload.path}")
    private String uploadPath;

    @Transactional
    public QuoteRequest saveQuoteRequest(QuoteRequest quoteRequest, MultipartFile file) throws IOException {
        // Automatically check/create Customer from quote request details
        if (customerRepository.findByEmail(quoteRequest.getEmail()).isEmpty() &&
            customerRepository.findByMobile(quoteRequest.getMobile()).isEmpty()) {
            Customer newCustomer = new Customer(
                quoteRequest.getName(),
                quoteRequest.getEmail(),
                quoteRequest.getMobile(),
                quoteRequest.getLocation()
            );
            customerRepository.save(newCustomer);
        }

        // Handle file upload
        if (file != null && !file.isEmpty()) {
            Path uploadDir = Paths.get(uploadPath);
            if (!Files.exists(uploadDir)) {
                Files.createDirectories(uploadDir);
            }

            String originalFileName = file.getOriginalFilename();
            String extension = "";
            if (originalFileName != null && originalFileName.contains(".")) {
                extension = originalFileName.substring(originalFileName.lastIndexOf("."));
            }
            String fileName = UUID.randomUUID().toString() + extension;
            Path filePath = uploadDir.resolve(fileName);

            Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

            quoteRequest.setPlanFilePath("/uploads/" + fileName);
        }

        return quoteRequestRepository.save(quoteRequest);
    }

    public List<QuoteRequest> getAllQuoteRequests() {
        return quoteRequestRepository.findAllByOrderByCreatedAtDesc();
    }

    @Transactional
    public QuoteRequest updateQuoteRequestStatus(Long id, String status) {
        QuoteRequest quoteRequest = quoteRequestRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Quote request not found with ID: " + id));
        quoteRequest.setStatus(status);
        return quoteRequestRepository.save(quoteRequest);
    }

    @Transactional
    public void deleteQuoteRequest(Long id) {
        quoteRequestRepository.deleteById(id);
    }
}
