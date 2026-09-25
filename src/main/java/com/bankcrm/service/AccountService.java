package com.bankcrm.service;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import com.bankcrm.entity.Account;
import com.bankcrm.entity.Customer;
import com.bankcrm.repository.AccountRepository;
import com.bankcrm.repository.CustomerRepository;

@Service
public class AccountService {
    private final AccountRepository accountRepository;
    private final CustomerRepository customerRepository;

    public AccountService(AccountRepository accountRepository, CustomerRepository customerRepository) {
        this.accountRepository = accountRepository;
        this.customerRepository = customerRepository;
    }

    public List<Account> getAllAccounts() {
        return accountRepository.findAll();
    }

    public List<Account> getAccountsByCustomerId(Long customerId) {
        return accountRepository.findByCustomerId(customerId);
    }

    public Account createAccount(Long customerId, Account account) {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Customer not found."));
        if (account.getAccountNumber() == null || !account.getAccountNumber().matches("[A-Za-z0-9-]{4,30}")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Account number must contain 4–30 letters, digits or hyphens.");
        }
        if (!"Savings".equals(account.getAccountType()) && !"Current".equals(account.getAccountType())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Choose Savings or Current.");
        }
        if (account.getBalance() == null || !Double.isFinite(account.getBalance()) || account.getBalance() < 0 || account.getBalance() > 999999999.99) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Enter a balance between 0 and 999999999.99.");
        }
        account.setId(null);
        account.setCustomer(customer);
        return accountRepository.save(account);
    }

    public void deleteAccount(Long id) {
        if (!accountRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Account not found.");
        }
        accountRepository.deleteById(id);
    }
}
