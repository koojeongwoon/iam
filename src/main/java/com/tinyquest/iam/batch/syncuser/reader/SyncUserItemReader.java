package com.tinyquest.iam.batch.syncuser.reader;

import com.tinyquest.iam.client.GroupwareClient;
import com.tinyquest.iam.dto.EmployeeData;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.ItemReader;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class SyncUserItemReader implements ItemReader<EmployeeData> {

    private static final Logger log = LoggerFactory.getLogger(SyncUserItemReader.class);
    private final GroupwareClient groupwareClient;
    private List<EmployeeData> employeeDataList;
    private int nextEmployeeIndex;

    public SyncUserItemReader(GroupwareClient groupwareClient) {
        this.groupwareClient = groupwareClient;
    }

    @Override
    public EmployeeData read() {
        if (employeeDataList == null) {
            log.info("Fetching new employee data from groupware client...");
            employeeDataList = groupwareClient.fetchNewEmployees();
            nextEmployeeIndex = 0;
        }

        EmployeeData nextEmployee = null;
        if (nextEmployeeIndex < employeeDataList.size()) {
            nextEmployee = employeeDataList.get(nextEmployeeIndex);
            nextEmployeeIndex++;
        } else {
            employeeDataList = null;
            nextEmployeeIndex = 0;
        }
        return nextEmployee;
    }
}
