package io.github.afsalpc.migrationguard;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.mockito.Mockito.*;

import java.math.BigInteger;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

import io.github.afsalpc.migrationguard.config.Settings;
import io.github.afsalpc.migrationguard.discovery.MigrationDiscovery.Plan;
import io.github.afsalpc.migrationguard.discovery.MigrationDiscovery.Script;
import io.github.afsalpc.migrationguard.executor.MigrationExecutor;
import org.junit.jupiter.api.Test;

class TransactionTest {
    private final Connection connection = mock(Connection.class);
    private final Statement statement = mock(Statement.class);
    private final MigrationExecutor executor = new MigrationExecutor(connection, new Settings("16", 10, false, false));
    private final Plan plan = new Plan(null, List.of(new Script("V1__a.sql", BigInteger.ONE, "SELECT 1")));

    @Test
    void retainsOriginalErrorWhenRecoveryFails() throws Exception {
        when(connection.createStatement()).thenReturn(statement);
        var original = new SQLException("failed", "23505");
        var recovery = new SQLException("connection lost", "08006");
        when(statement.execute("SELECT 1")).thenThrow(original);
        doThrow(recovery).when(connection).rollback();
        assertThat(catchThrowable(() -> executor.validate(plan))).isSameAs(original).hasSuppressedException(recovery);
        verify(connection, never()).commit();
    }

    @Test
    void propagatesBrokenConnectionsAsInfrastructureFailures() throws Exception {
        var lost = new SQLException("lost", "08006");
        when(connection.createStatement()).thenThrow(lost);
        assertThat(catchThrowable(() -> executor.validate(plan))).isSameAs(lost);
        verify(connection, never()).commit();
    }

    @Test
    void rollsBackDeferredConstraintErrorsOnCommit() throws Exception {
        when(connection.createStatement()).thenReturn(statement);
        doThrow(new SQLException("deferred", "23503")).when(connection).commit();
        var result = executor.validate(plan);
        assertThat(result.migrations().getFirst().failure().sqlState()).isEqualTo("23503");
        verify(connection).rollback();
    }
}
