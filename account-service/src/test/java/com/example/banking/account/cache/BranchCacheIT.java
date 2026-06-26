package com.example.banking.account.cache;

import com.example.banking.account.dto.CreateBranchRequest;
import com.example.banking.account.entity.Branch;
import com.example.banking.account.repository.BranchRepository;
import com.example.banking.account.service.BranchService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.SpyBean;
import org.springframework.cache.CacheManager;
import org.springframework.test.context.TestPropertySource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@SpringBootTest
@TestPropertySource(properties = {
        "eureka.client.enabled=false"
})
class BranchCacheIT {
    @Autowired
    private BranchService branchService;

    @Autowired
    private CacheManager cacheManager;

    @SpyBean
    private BranchRepository branchRepository;

    @BeforeEach
    void clearCaches() {
        cacheManager.getCache("branchById").clear();
        cacheManager.getCache("branchByCode").clear();
        branchRepository.deleteAll();
        reset(branchRepository);
    }

    @Test
    void cachesBranchLookupsByIdAndCode() {
        Branch branch = new Branch();
        branch.setCode("HQ");
        branch.setName("Headquarters");
        Branch saved = branchRepository.saveAndFlush(branch);
        reset(branchRepository);

        branchService.getById(saved.getId());
        branchService.getById(saved.getId());
        branchService.getByCode(saved.getCode());
        branchService.getByCode(saved.getCode());

        verify(branchRepository, times(1)).findById(saved.getId());
        verify(branchRepository, times(1)).findByCode(saved.getCode());
        assertThat(cacheManager.getCache("branchById").get(saved.getId())).isNotNull();
        assertThat(cacheManager.getCache("branchByCode").get(saved.getCode())).isNotNull();
    }

    @Test
    void createEvictsExistingBranchCaches() {
        Branch branch = new Branch();
        branch.setCode("HQ");
        branch.setName("Headquarters");
        Branch saved = branchRepository.saveAndFlush(branch);
        reset(branchRepository);

        branchService.getById(saved.getId());
        branchService.getByCode(saved.getCode());
        reset(branchRepository);

        branchService.create(new CreateBranchRequest("SUB1", "Sub Branch"));
        branchService.getById(saved.getId());
        branchService.getByCode(saved.getCode());

        verify(branchRepository, times(1)).findById(saved.getId());
        verify(branchRepository, times(1)).findByCode(saved.getCode());
    }
}
