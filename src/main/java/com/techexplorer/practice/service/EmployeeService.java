
package com.techexplorer.practice.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.techexplorer.practice.entity.Employee;
import com.techexplorer.practice.repository.EmployeeRepository;

@Service
public class EmployeeService {

	private final EmployeeRepository employeeRepository;

	public EmployeeService(EmployeeRepository employeeRepository) {
		this.employeeRepository = employeeRepository;
	}

	// Insert employee
	public Employee saveEmployee(Employee employee) {
		return employeeRepository.save(employee);
	}

	// Get all employees
	public List<Employee> getAllEmployees() {
		return employeeRepository.findAll();
	}

	// Get employee by ID
	public Employee getEmployeeById(int id) {
		return employeeRepository.findById(id)
				.orElseThrow(() -> new RuntimeException("Employee not found with ID: " + id));
	}

	// Update employee
	public Employee updateEmployee(int id, Employee employee) {

		Employee existingEmployee = getEmployeeById(id);

		existingEmployee.setName(employee.getName());
		existingEmployee.setSalary(employee.getSalary());
		existingEmployee.setDept(employee.getDept());

		return employeeRepository.save(existingEmployee);
	}

	// Delete employee
	public void deleteEmployee(int id) {

		Employee existingEmployee = getEmployeeById(id);

		employeeRepository.delete(existingEmployee);
	}
}
