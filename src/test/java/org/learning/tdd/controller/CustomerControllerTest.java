package org.learning.tdd.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.learning.tdd.dto.CustomerDto;
import org.learning.tdd.exception.UserNotFoundException;
import org.learning.tdd.model.Customer;
import org.learning.tdd.service.CustomerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CustomerController.class)
public class CustomerControllerTest {
    private static final String BASE_URL = "/customers";

    @Autowired
    MockMvc mockMvc;

    @Autowired
    ObjectMapper objectMapper;

    @MockitoBean
    CustomerService customerService;

    // 1. GET ALL CUSTOMER

    @Test
    void getCustomers_shouldReturnListAndOk() throws Exception {
        Customer c1 = new Customer();
        c1.setFirstName("John");
        c1.setLastName("Doe");
        c1.setEmailAddress("john@example.com");

        Customer c2 = new Customer();
        c2.setFirstName("Jane");
        c2.setLastName("Smith");
        c2.setEmailAddress("jane@example.com");

        when(customerService.getAllCustomers()).thenReturn(List.of(c1, c2));

        mockMvc.perform(get(BASE_URL))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].firstName").value("John"))
                .andExpect(jsonPath("$[0].lastName").value("Doe"))
                .andExpect(jsonPath("$[1].firstName").value("Jane"))
                .andExpect(jsonPath("$[1].lastName").value("Smith"));

        verify(customerService).getAllCustomers();
    }

    // 2. GET CUSTOMER by ID

    @Test
    void getCustomer_shouldReturnCustomerAndOk() throws Exception {
        String id = "cust-123";
        Customer customer = new Customer();
        customer.setFirstName("John");
        customer.setLastName("Doe");
        customer.setEmailAddress("john@example.com");

        when(customerService.getCustomer(id)).thenReturn(customer);

        mockMvc.perform(get(BASE_URL + "/{id}", id))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.firstName").value("John"))
                .andExpect(jsonPath("$.lastName").value("Doe"))
                .andExpect(jsonPath("$.emailAddress").value("john@example.com"));

        verify(customerService).getCustomer(id);
    }

    @Test
    void getCustomer_whenNotFound_shouldReturn404() throws Exception {
        String id = "missing-id";

        when(customerService.getCustomer(id)).thenThrow(new UserNotFoundException("Customer not found"));

        mockMvc.perform(get(BASE_URL + "/{id}", id))
                .andExpect(status().isNotFound());

        verify(customerService).getCustomer(id);
    }

    // 3. CREATE CUSTOMER

    @Test
    void addCustomer_shouldReturnCreatedAndUuid() throws Exception {
        UUID generatedId = UUID.randomUUID();
        CustomerDto dto = new CustomerDto();
        dto.setFirstName("John");
        dto.setLastName("Doe");
        dto.setEmailAddress("john@example.com");

        when(customerService.addCustomer(any(CustomerDto.class))).thenReturn(generatedId);

        mockMvc.perform(post(BASE_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(content().string("\"" + generatedId + "\""));

        verify(customerService).addCustomer(dto);
    }

    @Test
    void addCustomer_whenMalformedJson_shouldReturn400() throws Exception {
        String invalidJson = "{ \"name\": \"John\", "; // broken JSON syntax

        mockMvc.perform(post(BASE_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(customerService);
    }

    // 4. UPDATE CUSTOMER

    @Test
    void updateCustomer_shouldReturnUpdatedCustomerAndOk() throws Exception {
        String id = "cust-123";
        CustomerDto dto = new CustomerDto();
        dto.setFirstName("Dave");
        dto.setLastName("Foo");
        dto.setEmailAddress("john_new@example.com");

        Customer updated = new Customer();
        updated.setFirstName("Dave");
        updated.setLastName("Foo");
        updated.setEmailAddress("john_new@example.com");

        // Note parameter order matches your controller: updateCustomer(dto, id)
        when(customerService.updateCustomer(dto, id)).thenReturn(updated);

        mockMvc.perform(put(BASE_URL + "/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("Dave"))
                .andExpect(jsonPath("$.lastName").value("Foo"))
                .andExpect(jsonPath("$.emailAddress").value("john_new@example.com"));

        verify(customerService).updateCustomer(dto, id);
    }

    @Test
    void updateCustomer_whenNotFound_shouldReturn404() throws Exception {
        String id = "missing-id";
        CustomerDto dto = new CustomerDto();

        when(customerService.updateCustomer(any(CustomerDto.class), eq(id)))
                .thenThrow(new UserNotFoundException("Customer not found"));

        mockMvc.perform(put(BASE_URL + "/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isNotFound());
    }

    // 5. DELETE CUSTOMER

    @Test
    void deleteCustomer_shouldReturnResetContent() throws Exception {
        String id = "cust-123";

        mockMvc.perform(delete(BASE_URL + "/{id}", id))
                .andExpect(status().isResetContent())
                .andExpect(content().string(""));

        verify(customerService).deleteCustomer(id);
    }

    @Test
    void deleteCustomer_whenNotFound_shouldReturn404() throws Exception {
        String id = "missing-id";

        doThrow(new UserNotFoundException("Customer not found"))
                .when(customerService).deleteCustomer(id);

        mockMvc.perform(delete(BASE_URL + "/{id}", id))
                .andExpect(status().isNotFound());
    }
}
