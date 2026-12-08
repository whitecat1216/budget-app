package com.example.budget.security;

import org.apache.ibatis.binding.MapperMethod;
import org.apache.ibatis.executor.Executor;
import org.apache.ibatis.mapping.MappedStatement;
import org.apache.ibatis.plugin.Invocation;
import org.apache.ibatis.transaction.Transaction;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;
import java.sql.Connection;
import java.sql.PreparedStatement;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class TenantRlsInterceptorTest {
    @Test
    void globalBootstrapAdminDoesNotRequireTenantIdParameter() throws Throwable {
        Connection connection = mock(Connection.class);
        when(connection.getAutoCommit()).thenReturn(true);
        when(connection.prepareStatement(anyString())).thenReturn(mock(PreparedStatement.class));
        Transaction transaction = mock(Transaction.class);
        when(transaction.getConnection()).thenReturn(connection);
        Executor executor = mock(Executor.class);
        when(executor.getTransaction()).thenReturn(transaction);
        MappedStatement statement = mock(MappedStatement.class);
        when(statement.getId()).thenReturn("com.example.budget.mapper.UserMapper.createBootstrapAdmin");
        MapperMethod.ParamMap<Object> parameters = new MapperMethod.ParamMap<>();
        parameters.put("email", "admin@example.com");
        parameters.put("passwordHash", "hash");
        Method method = Executor.class.getMethod("update", MappedStatement.class, Object.class);
        Invocation invocation = new Invocation(executor, method, new Object[]{statement, parameters});

        assertDoesNotThrow(() -> new TenantRlsInterceptor().intercept(invocation));
    }
}