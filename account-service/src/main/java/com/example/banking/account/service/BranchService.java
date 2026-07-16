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

@Service
public class BranchService {
    private final BranchRepository branchRepository;

    public BranchService(BranchRepository branchRepository) {
        this.branchRepository = branchRepository;
    }

    @Transactional
    @CacheEvict(cacheNames = {"branchById", "branchByCode"}, allEntries = true)
    public BranchDto create(CreateBranchRequest request) {
        Branch branch = new Branch();
        branch.setCode(request.code());
        branch.setName(request.name());
        return toDto(branchRepository.save(branch));
    }

    @Transactional(readOnly = true)
    @Cacheable(cacheNames = "branchById", key = "#id")
    public BranchDto getById(Long id) {
        Branch branch = branchRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Branch not found"));
        return toDto(branch);
    }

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
