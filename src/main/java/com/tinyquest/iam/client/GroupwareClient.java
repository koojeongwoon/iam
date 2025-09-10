package com.tinyquest.iam.client;

import com.tinyquest.iam.dto.EmployeeData;

import java.util.List;

public interface GroupwareClient {

    /**
     * Fetches new or updated employee data from the groupware system.
     * @return A list of employee data.
     */
    List<EmployeeData> fetchNewEmployees();
}
