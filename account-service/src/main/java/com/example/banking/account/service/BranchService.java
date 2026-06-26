package com.example.banking.account.service;

import com.example.banking.account.dto.BranchDto;
import com.example.banking.account.dto.CreateBranchRequest;
import com.example.banking.account.entity.Branch;
import com.example.banking.account.repository.BranchRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import static org.springframework.http.HttpStatus.NOT_FOUND;

/**
 * Contains the main business workflow for branch operations and coordinates persistence, messaging, and validation steps.
 */

@Service
public class BranchService {
    private final BranchRepository branchRepository;

    /**
    * Creates the component with the collaborators or configuration values it needs to do its job.
    */

    public BranchService(BranchRepository branchRepository) {
        this.branchRepository = branchRepository;
    }

    /**
    * Creates a new record by validating inputs and coordinating the required downstream operations.
    */

    @Transactional
    @CacheEvict(cacheNames = {"branchById", "branchByCode"}, allEntries = true)
    public BranchDto create(CreateBranchRequest request) {
        Branch branch = new Branch();
        branch.setCode(request.code());
        branch.setName(request.name());
        return toDto(branchRepository.save(branch));
    }

    /**
    * Retrieves by id and returns the result in the format expected by the caller.
    */

    @Transactional(readOnly = true)
    @Cacheable(cacheNames = "branchById", key = "#id")
    public BranchDto getById(Long id) {
        Branch branch = branchRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Branch not found"));
        return toDto(branch);
    }

    /**
    * Retrieves by code and returns the result in the format expected by the caller.
    */

    @Transactional(readOnly = true)
    @Cacheable(cacheNames = "branchByCode", key = "#code")
    public BranchDto getByCode(String code) {
        Branch branch = branchRepository.findByCode(code)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Branch not found"));
        return toDto(branch);
    }

    private BranchDto toDto(Branch branch) {
        return new BranchDto(branch.getId(), branch.getCode(), branch.getName());
    }
}
