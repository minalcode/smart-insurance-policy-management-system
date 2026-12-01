
package com.artificial.smart_insurance_policy.service;

import com.artificial.smart_insurance_policy.model.InsurancePolicy;
import com.artificial.smart_insurance_policy.repository.InsurancePolicyRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
public class InsurancePolicyService {

    private final InsurancePolicyRepository repository;

    public InsurancePolicyService(InsurancePolicyRepository repository) {
        this.repository = repository;
    }

    public InsurancePolicy createPolicy(InsurancePolicy policy) {

        if (policy.getCustomerName() == null || policy.getCustomerName().isBlank()) {
            throw new RuntimeException("Customer name is required");
        }

        if (policy.getEmail() == null || !policy.getEmail().contains("@")) {
            throw new RuntimeException("Valid email is required");
        }

        if (policy.getCustomerAge() < 18 || policy.getCustomerAge() > 65) {
            throw new RuntimeException("Customer age must be between 18 and 65");
        }

        if (policy.getCoverageAmount() <= 0) {
            throw new RuntimeException("Coverage amount must be greater than zero");
        }

        if (policy.getPolicyType() == null ||
                !(policy.getPolicyType().equalsIgnoreCase("HEALTH")
                        || policy.getPolicyType().equalsIgnoreCase("LIFE")
                        || policy.getPolicyType().equalsIgnoreCase("VEHICLE"))) {
            throw new RuntimeException("Invalid policy type");
        }

        if (policy.getPolicyNumber() == null || policy.getPolicyNumber().isBlank()) {
            policy.setPolicyNumber("POL-" +
                    UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        } else if (repository.existsByPolicyNumber(policy.getPolicyNumber())) {
            throw new RuntimeException("Policy number already exists");
        }

        // Premium calculation
        double rate;

        switch (policy.getPolicyType().toUpperCase()) {
            case "HEALTH" -> rate = 0.05;
            case "LIFE" -> rate = 0.03;
            case "VEHICLE" -> rate = 0.04;
            default -> throw new RuntimeException("Invalid policy type");
        }

        double premium = policy.getCoverageAmount() * rate;

        if (policy.getCustomerAge() > 50) {
            premium = premium + (premium * 0.20);
        }

        policy.setPremiumAmount(premium);

        policy.setStatus("ACTIVE");

        policy.setStartDate(LocalDate.now());

        policy.setExpiryDate(LocalDate.now().plusYears(1));

        return repository.save(policy);
    }

    public List<InsurancePolicy> getAllPolicies() {
        return repository.findAll();
    }

    public InsurancePolicy getPolicyById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Policy not found"));
    }

    public InsurancePolicy getPolicyByNumber(String policyNumber) {
        return repository.findByPolicyNumber(policyNumber)
                .orElseThrow(() -> new RuntimeException("Policy not found"));
    }

    public InsurancePolicy updatePolicy(Long id, InsurancePolicy updatedPolicy) {

        InsurancePolicy existing = getPolicyById(id);

        if (updatedPolicy.getCoverageAmount() <= 0) {
            throw new RuntimeException("Coverage amount must be greater than zero");
        }

        existing.setCustomerName(updatedPolicy.getCustomerName());
        existing.setEmail(updatedPolicy.getEmail());
        existing.setCoverageAmount(updatedPolicy.getCoverageAmount());

        double rate = switch (existing.getPolicyType().toUpperCase()) {
            case "HEALTH" -> 0.05;
            case "LIFE" -> 0.03;
            case "VEHICLE" -> 0.04;
            default -> throw new RuntimeException("Invalid policy type");
        };

        double premium = existing.getCoverageAmount() * rate;

        if (existing.getCustomerAge() > 50) {
            premium += premium * 0.20;
        }

        existing.setPremiumAmount(premium);

        return repository.save(existing);
    }

    public InsurancePolicy updatePolicyStatus(Long id, String status) {

        InsurancePolicy policy = getPolicyById(id);

        if (!List.of("ACTIVE", "PENDING", "REJECTED", "EXPIRED")
                .contains(status.toUpperCase())) {
            throw new RuntimeException("Invalid policy status");
        }

        policy.setStatus(status.toUpperCase());

        return repository.save(policy);
    }

    public void deletePolicy(Long id) {
        InsurancePolicy policy = getPolicyById(id);
        repository.delete(policy);
    }
}
