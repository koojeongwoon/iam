package com.tinyquest.iam.dto;

/**
 * A record to represent immutable employee data fetched from an external source.
 * @param name the employee's name
 * @param email the employee's email
 */
public record EmployeeData(String name, String email) {
}
