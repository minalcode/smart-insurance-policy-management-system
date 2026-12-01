
package com.artificial.smart_insurance_policy.controller;

import com.artificial.smart_insurance_policy.model.InsurancePolicy;
import com.artificial.smart_insurance_policy.service.InsurancePolicyService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/insurance")
public class InsurancePolicyController {

    private final InsurancePolicyService service;

    public InsurancePolicyController(InsurancePolicyService service) {
        this.service = service;
    }

    @PostMapping("/policies")
    public InsurancePolicy createPolicy(@RequestBody InsurancePolicy policy) {
        return service.createPolicy(policy);
    }

    @GetMapping("/policies")
    public List<InsurancePolicy> getAllPolicies() {
        return service.getAllPolicies();
    }

    @GetMapping("/policies/{id}")
    public InsurancePolicy getPolicyById(@PathVariable Long id) {
        return service.getPolicyById(id);
    }

    @GetMapping("/number/{policyNumber}")
    public InsurancePolicy getPolicyByNumber(@PathVariable String policyNumber) {
        return service.getPolicyByNumber(policyNumber);
    }

    @PutMapping("/policies/{id}")
    public InsurancePolicy updatePolicy(
            @PathVariable Long id,
            @RequestBody InsurancePolicy policy) {
        return service.updatePolicy(id, policy);
    }

    @PatchMapping("/policies/{id}/status")
    public InsurancePolicy updateStatus(
            @PathVariable Long id,
            @RequestParam String status) {
        return service.updatePolicyStatus(id, status);
    }

    @DeleteMapping("/policies/{id}")
    public String deletePolicy(@PathVariable Long id) {
        service.deletePolicy(id);
        return "Insurance policy deleted successfully";
    }
}
