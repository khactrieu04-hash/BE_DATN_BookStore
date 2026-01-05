package com.devsoga.BookStore_V2.services;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.devsoga.BookStore_V2.enties.EmployeeEntity;
import com.devsoga.BookStore_V2.enties.AccountEntity;
import com.devsoga.BookStore_V2.enties.RoleEntity;
import com.devsoga.BookStore_V2.repositories.EmployeeRepository;
import com.devsoga.BookStore_V2.repositories.AccountRepository;
import com.devsoga.BookStore_V2.repositories.RoleRepository;
import com.devsoga.BookStore_V2.services.EmployeeService;
import org.springframework.security.crypto.password.PasswordEncoder;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class EmployeeServiceImpl implements EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final AccountRepository accountRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public EmployeeEntity create(EmployeeEntity employee) {
        // resolve accountEntity if client passed an accountCode to avoid transient exception
        if (employee.getAccountEntity() != null && employee.getAccountEntity().getAccountCode() != null) {
            String acctCode = employee.getAccountEntity().getAccountCode();
            var opt = accountRepository.findByAccountCode(acctCode);
            if (opt.isPresent()) {
                employee.setAccountEntity(opt.get());
            } else {
                // Create new account if not found
                AccountEntity newAccount = new AccountEntity();
                newAccount.setAccountCode(acctCode);
                
                // Generate username from employee name or use accountCode
                String username = employee.getEmployeeName() != null ? 
                    employee.getEmployeeName().replaceAll("\\s+", "").toLowerCase() + "_" + System.currentTimeMillis() % 10000 :
                    acctCode.toLowerCase();
                newAccount.setUsername(username);
                
                // Set default password (encoded)
                newAccount.setPassword(passwordEncoder.encode("123456")); // default password
                
                // Set default role (ADMIN for employees, can be changed)
                RoleEntity defaultRole = roleRepository.findByRoleCode("ADMIN").orElse(null);
                newAccount.setRoleEntity(defaultRole);
                
                // Set status to active
                newAccount.setStatus(true);
                
                // Save account first
                AccountEntity savedAccount = accountRepository.save(newAccount);
                employee.setAccountEntity(savedAccount);
            }
        } else {
            employee.setAccountEntity(null);
        }

        return employeeRepository.save(employee);
    }

    @Override
    public EmployeeEntity update(Integer id, EmployeeEntity employee) {
        EmployeeEntity existing = employeeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Employee not found with id: " + id));

        existing.setEmployeeCode(employee.getEmployeeCode());
        existing.setEmployeeName(employee.getEmployeeName());
        existing.setBirthDate(employee.getBirthDate());
        existing.setGender(employee.getGender());
        if (employee.getAccountEntity() != null && employee.getAccountEntity().getAccountCode() != null) {
            String acctCode = employee.getAccountEntity().getAccountCode();
            var opt = accountRepository.findByAccountCode(acctCode);
            if (opt.isPresent()) {
                existing.setAccountEntity(opt.get());
            } else {
                throw new RuntimeException("Account not found with code: " + acctCode);
            }
        } else {
            existing.setAccountEntity(null);
        }

        return employeeRepository.save(existing);
    }

    @Override
    public void delete(Integer id) {
        if (!employeeRepository.existsById(id)) {
            throw new RuntimeException("Employee not found with id: " + id);
        }
        employeeRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public EmployeeEntity getById(Integer id) {
        return employeeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Employee not found with id: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<EmployeeEntity> getAll() {
        return employeeRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public EmployeeEntity getByCode(String employeeCode) {
        return employeeRepository.findByEmployeeCode(employeeCode)
                .orElseThrow(() -> new RuntimeException("Employee not found with code: " + employeeCode));
    }

    @Override
    @Transactional(readOnly = true)
    public List<EmployeeEntity> searchByName(String nameKeyword) {
        return employeeRepository.findByEmployeeNameContainingIgnoreCase(nameKeyword);
    }
}
