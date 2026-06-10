package com.amarnath.electrical.service;

import com.amarnath.electrical.model.Customer;
import com.amarnath.electrical.model.ContactMessage;
import com.amarnath.electrical.repository.CustomerRepository;
import com.amarnath.electrical.repository.ContactMessageRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ContactMessageService {

    @Autowired
    private ContactMessageRepository contactMessageRepository;

    @Autowired
    private CustomerRepository customerRepository;

    @Transactional
    public ContactMessage saveMessage(ContactMessage message) {
        // Automatically check/create Customer from message details
        if (customerRepository.findByEmail(message.getEmail()).isEmpty() &&
            customerRepository.findByMobile(message.getMobile()).isEmpty()) {
            Customer newCustomer = new Customer(
                message.getName(),
                message.getEmail(),
                message.getMobile(),
                "Lead from Contact Form"
            );
            customerRepository.save(newCustomer);
        }
        
        return contactMessageRepository.save(message);
    }

    public List<ContactMessage> getAllMessages() {
        return contactMessageRepository.findAllByOrderByCreatedAtDesc();
    }

    @Transactional
    public ContactMessage updateMessageStatus(Long id, String status) {
        ContactMessage message = contactMessageRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Message not found with ID: " + id));
        message.setStatus(status);
        return contactMessageRepository.save(message);
    }

    @Transactional
    public void deleteMessage(Long id) {
        contactMessageRepository.deleteById(id);
    }
}
