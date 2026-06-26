package com.example.banking.account.fetch;

import com.example.banking.account.dto.AccountDetailsDto;
import com.example.banking.account.entity.Account;
import com.example.banking.account.entity.Branch;
import com.example.banking.account.entity.Customer;
import com.example.banking.account.repository.AccountRepository;
import com.example.banking.account.repository.BranchRepository;
import com.example.banking.account.repository.CustomerRepository;
import com.example.banking.account.service.AccountService;
import jakarta.persistence.EntityManagerFactory;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.TestPropertySource;

import java.math.BigDecimal;
import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@TestPropertySource(properties = {
        "eureka.client.enabled=false",
        "spring.jpa.properties.hibernate.generate_statistics=true"
})
class AccountFetchGraphIT {
    @Autowired
    private AccountService accountService;

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private BranchRepository branchRepository;

    @Autowired
    private EntityManagerFactory entityManagerFactory;

    private Statistics statistics;

    @BeforeEach
    void setUp() {
        statistics = entityManagerFactory.unwrap(SessionFactory.class).getStatistics();
        statistics.clear();
        accountRepository.deleteAll();
        customerRepository.deleteAll();
        branchRepository.deleteAll();
    }

    @Test
    void fetchesDetailedAccountsWithoutNPlusOneSelects() {
        Branch branchA = branchRepository.save(branch("HQ", "Headquarters"));
        Branch branchB = branchRepository.save(branch("SUB1", "Sub Branch"));
        Customer customerA = customerRepository.save(customer("Alex Doe", "alex@example.com"));
        Customer customerB = customerRepository.save(customer("Sam Lee", "sam@example.com"));

        accountRepository.save(account(customerA.getId(), branchA.getId(), "1500.00"));
        accountRepository.save(account(customerB.getId(), branchB.getId(), "2500.00"));
        statistics.clear();

        Page<AccountDetailsDto> page = accountService.getAccountDetailsByStatus("ACTIVE", PageRequest.of(0, 10));

        assertThat(page.getContent()).hasSize(2);
        assertThat(page.getContent())
                .extracting(AccountDetailsDto::customerName)
                .containsExactlyInAnyOrder("Alex Doe", "Sam Lee");
        assertThat(page.getContent())
                .extracting(AccountDetailsDto::branchCode)
                .containsExactlyInAnyOrder("HQ", "SUB1");
        assertThat(statistics.getPrepareStatementCount()).isLessThanOrEqualTo(2);
    }

    private Account account(Long customerId, Long branchId, String balance) {
        Account account = new Account();
        account.setCustomerId(customerId);
        account.setBranchId(branchId);
        account.setBalance(new BigDecimal(balance));
        account.setStatus("ACTIVE");
        account.setCreatedAt(Instant.now());
        return account;
    }

    private Customer customer(String fullName, String email) {
        Customer customer = new Customer();
        customer.setFullName(fullName);
        customer.setEmail(email);
        return customer;
    }

    private Branch branch(String code, String name) {
        Branch branch = new Branch();
        branch.setCode(code);
        branch.setName(name);
        return branch;
    }
}
