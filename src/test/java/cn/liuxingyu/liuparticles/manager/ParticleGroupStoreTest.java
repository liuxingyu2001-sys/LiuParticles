package cn.liuxingyu.liuparticles.manager;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import org.junit.Test;

import static org.junit.Assert.*;

public class ParticleGroupStoreTest {
    private final UUID owner = UUID.randomUUID();

    private Connection setup() throws SQLException {
        Connection db = DriverManager.getConnection("jdbc:sqlite::memory:");
        try (Statement statement = db.createStatement()) {
            statement.execute("CREATE TABLE p_group (uuid TEXT PRIMARY KEY, owner_uuid TEXT, name TEXT)");
            statement.execute("CREATE TABLE p_particle (uuid TEXT PRIMARY KEY, group_uuid TEXT, id INTEGER, effect TEXT NOT NULL, "
                    + "style TEXT, item_material TEXT, block_material TEXT, note INTEGER, r INTEGER, g INTEGER, b INTEGER, "
                    + "a INTEGER, r_end INTEGER, g_end INTEGER, b_end INTEGER, duration INTEGER)");
        }
        return db;
    }

    private static ParticleGroupStore.Row row(String effect) {
        return new ParticleGroupStore.Row(1, effect, "style", "ITEM", "BLOCK", 2, 3, 4, 5, 6, 7, 8, 9, 10);
    }

    private static int count(Connection db, String query) throws SQLException {
        try (Statement statement = db.createStatement(); ResultSet result = statement.executeQuery("SELECT count(*) FROM " + query)) {
            assertTrue(result.next());
            return result.getInt(1);
        }
    }

    @Test
    public void largeBatchTailFailureStillRollsBackAllRows() throws SQLException {
        try (Connection db = setup()) {
            List<ParticleGroupStore.Row> rows = new ArrayList<>(Collections.nCopies(3000, row("old")));
            ParticleGroupStore.replace(db, "p_", owner, "default", rows);
            rows.add(row(null));
            assertThrows(SQLException.class, () -> ParticleGroupStore.replace(db, "p_", owner, "default", rows));
            assertEquals(3000, count(db, "p_particle WHERE effect='old'"));
            assertTrue(db.getAutoCommit());
        }
    }

    @Test
    public void offlineResetReportsOnlyActualRemovalAndRetainsGroup() throws SQLException {
        try (Connection db = setup()) {
            ParticleGroupStore.replace(db, "p_", owner, "default", Collections.singletonList(row("old")));
            assertFalse(ParticleGroupStore.clearParticles(db, "p_", UUID.randomUUID(), "default"));
            assertTrue(ParticleGroupStore.clearParticles(db, "p_", owner, "default"));
            assertFalse(ParticleGroupStore.clearParticles(db, "p_", owner, "default"));
            assertEquals(1, count(db, "p_group"));
        }
    }

    @Test
    public void partialBatchFailureRetainsTheOldGroup() throws SQLException {
        try (Connection db = setup()) {
            ParticleGroupStore.replace(db, "p_", owner, "a", Collections.singletonList(row("old")));
            assertThrows(SQLException.class, () -> ParticleGroupStore.replace(db, "p_", owner, "a",
                    Arrays.asList(row("new"), row(null))));
            assertTrue(db.getAutoCommit());
            assertEquals(1, count(db, "p_particle"));
            assertEquals(1, count(db, "p_particle WHERE effect='old' AND a=6 AND duration=10"));
            ParticleGroupStore.replace(db, "p_", owner, "a", null);
            assertEquals(0, count(db, "p_particle"));
            assertEquals(0, count(db, "p_group"));
        }
    }

    @Test
    public void outerTransactionKeepsControlOfCommitAndRollback() throws SQLException {
        try (Connection db = setup()) {
            db.setAutoCommit(false);
            ParticleGroupStore.replace(db, "p_", owner, "default", Collections.emptyList());
            assertThrows(SQLException.class, () -> ParticleGroupStore.replace(db, "p_", owner, "b",
                    Collections.singletonList(row(null))));
            assertFalse(db.getAutoCommit());
            assertEquals(1, count(db, "p_group"));
            db.rollback();
            assertEquals(0, count(db, "p_group"));
        }
    }

    @Test
    public void oneWorkerDrainsInOrderAcrossFailureAndDisable() {
        List<Runnable> scheduled = new ArrayList<>();
        List<String> ran = new ArrayList<>();
        GroupWriteQueue queue = new GroupWriteQueue(scheduled::add, e -> ran.add("failure"));
        queue.submit(() -> ran.add("save"));
        queue.submit(() -> { throw new IllegalStateException(); });
        queue.submit(() -> ran.add("delete"));
        assertEquals(1, scheduled.size());
        queue.drain();
        scheduled.get(0).run();
        assertEquals(Arrays.asList("save", "failure", "delete"), ran);
    }
}
