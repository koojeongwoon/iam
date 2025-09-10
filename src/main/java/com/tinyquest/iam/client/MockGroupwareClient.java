package com.tinyquest.iam.client;

import com.tinyquest.iam.dto.EmployeeData;
import org.springframework.stereotype.Component;

import java.util.List;

@Component // Default implementation
public class MockGroupwareClient implements GroupwareClient {

    @Override
    public List<EmployeeData> fetchNewEmployees() {
        // This mock logic was previously in GroupwareService
        // In a real scenario, this would involve an API call to a specific groupware.
        EmployeeData mockEmployee1 = new EmployeeData("Mock User 1", "mock.user1@example.com");
        EmployeeData mockEmployee2 = new EmployeeData("Mock User 2", "mock.user2@example.com");

        return List.of(mockEmployee1, mockEmployee2);
    }
}
