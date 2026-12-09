package com.wiremit.transfers.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class HealthControllerTest {

    private DataSource dataSource;
    private Connection connection;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {

        dataSource = mock(DataSource.class);
        connection = mock(Connection.class);

        HealthController controller =
                new HealthController(dataSource);

        mockMvc = MockMvcBuilders
                .standaloneSetup(controller)
                .build();
    }

    @Test
    void shouldReturnOkWhenDatabaseIsAvailable()
            throws Exception {

        when(dataSource.getConnection())
                .thenReturn(connection);

        when(connection.isValid(2))
                .thenReturn(true);

        mockMvc.perform(get("/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ok"));

        verify(connection).close();
    }

    @Test
    void shouldReturn503WhenDatabaseIsUnavailable()
            throws Exception {

        when(dataSource.getConnection())
                .thenThrow(new SQLException(
                        "Database connection failed"));

        mockMvc.perform(get("/health"))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.status").value("error"))
                .andExpect(jsonPath("$.message")
                        .value("Database unavailable"));
    }

    @Test
    void shouldReturn503WhenConnectionIsInvalid()
            throws Exception {

        when(dataSource.getConnection())
                .thenReturn(connection);

        when(connection.isValid(2))
                .thenReturn(false);

        mockMvc.perform(get("/health"))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.status").value("error"))
                .andExpect(jsonPath("$.message")
                        .value("Database unavailable"));

        verify(connection).close();
    }
}