package com.tinyquest.iam.service;

import com.tinyquest.iam.client.GroupwareClient;
import com.tinyquest.iam.dto.EmployeeData;
import com.tinyquest.iam.entity.Employee;
import com.tinyquest.iam.entity.Solution;
import com.tinyquest.iam.entity.Subscription;
import com.tinyquest.iam.enums.SubscriptionStatus;
import com.tinyquest.iam.repository.EmployeeRepository;
import com.tinyquest.iam.repository.SolutionRepository;
import com.tinyquest.iam.repository.SubscriptionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class GroupwareService {

    private static final Logger log = LoggerFactory.getLogger(GroupwareService.class);

    private final EmployeeRepository employeeRepository;
    private final SolutionRepository solutionRepository;
    private final SubscriptionRepository subscriptionRepository;
    private final GroupwareClient groupwareClient; // Interface-based dependency

    public GroupwareService(EmployeeRepository employeeRepository,
                            SolutionRepository solutionRepository,
                            SubscriptionRepository subscriptionRepository,
                            GroupwareClient groupwareClient) { // Inject the client
        this.employeeRepository = employeeRepository;
        this.solutionRepository = solutionRepository;
        this.subscriptionRepository = subscriptionRepository;
        this.groupwareClient = groupwareClient;
    }

    @Transactional
    public void processNewEmployee(EmployeeData employeeData) {
        if (employeeRepository.findByEmployeeEmail(employeeData.email()) == null) {
            log.info("New employee found: {}", employeeData.email());

            Employee newEmployee = new Employee();
            newEmployee.setEmployeeEmail(employeeData.email());
            employeeRepository.save(newEmployee);

            List<Solution> solutions = solutionRepository.findAll();

            List<Subscription> subscriptionsToSave = solutions.stream()
                    .map(solution -> {
                        Subscription subscription = new Subscription();
                        subscription.setEmployee(newEmployee);
                        subscription.setSolution(solution);
                        subscription.setStatus(SubscriptionStatus.PENDING);
                        return subscription;
                    })
                    .toList();

            subscriptionRepository.saveAll(subscriptionsToSave);
            log.info("Created {} PENDING subscriptions for {}", subscriptionsToSave.size(), employeeData.email());

        } else {
            log.info("Employee {} already exists. No action taken.", employeeData.email());
        }
    }

        /**
     * Periodically fetches new user data from Groupware and processes it.
     */
    public void syncExternalUserData() {
        log.info("Starting external user data synchronization...");

        // 1. Fetch data using the injected client
        List<EmployeeData> newEmployees = groupwareClient.fetchNewEmployees();

        // 2. Process each new employee
        for (EmployeeData employeeData : newEmployees) {
            processNewEmployee(employeeData);
        }

        log.info("External user data synchronization finished. Processed {} users.", newEmployees.size());
    }

    @Bean
    public CommandLineRunner initSolutions(SolutionRepository repository) {
        return args -> {
            if (repository.count() == 0) {
                Solution solution1 = new Solution();
                solution1.setSolutionName("Business");
                repository.save(solution1);

                Solution solution2 = new Solution();
                solution2.setSolutionName("Sales");
                repository.save(solution2);

                Solution solution3 = new Solution();
                solution3.setSolutionName("Logistics");
                repository.save(solution3);

                log.info("Initialized 3 solutions: Business, Sales, Logistics.");
            }
        };
    }
}