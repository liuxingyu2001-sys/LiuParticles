package cn.liuxingyu.liuparticles.manager;

import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Savepoint;
import java.util.List;
import java.util.UUID;

/** Replaces a complete group or removes it when rows is null. */
final class ParticleGroupStore {
    private ParticleGroupStore() {}

    static final class Row {
        private final int id;
        private final String effect, style, item, block;
        private final int note, red, green, blue, alpha, endRed, endGreen, endBlue, duration;

        Row(int id, String effect, String style, String item, String block, int note,
            int red, int green, int blue, int alpha, int endRed, int endGreen, int endBlue, int duration) {
            this.id = id;
            this.effect = effect;
            this.style = style;
            this.item = item;
            this.block = block;
            this.note = note;
            this.red = red;
            this.green = green;
            this.blue = blue;
            this.alpha = alpha;
            this.endRed = endRed;
            this.endGreen = endGreen;
            this.endBlue = endBlue;
            this.duration = duration;
        }

        void bind(PreparedStatement statement, String groupId) throws SQLException {
            statement.setString(1, UUID.randomUUID().toString());
            statement.setString(2, groupId);
            statement.setInt(3, this.id);
            statement.setString(4, this.effect);
            statement.setString(5, this.style);
            statement.setString(6, this.item);
            statement.setString(7, this.block);
            statement.setInt(8, this.note);
            statement.setInt(9, this.red);
            statement.setInt(10, this.green);
            statement.setInt(11, this.blue);
            statement.setInt(12, this.alpha);
            statement.setInt(13, this.endRed);
            statement.setInt(14, this.endGreen);
            statement.setInt(15, this.endBlue);
            statement.setInt(16, this.duration);
        }
    }

    static boolean clearParticles(Connection connection, String prefix, UUID owner, String name) throws SQLException {
        try (OwnerLock ignored = OwnerLock.acquire(connection, prefix, owner)) {
            return clearUnlocked(connection, prefix, owner, name);
        }
    }

    private static boolean clearUnlocked(Connection connection, String prefix, UUID owner, String name) throws SQLException {
        String sql = "DELETE FROM " + prefix + "particle WHERE group_uuid IN (SELECT uuid FROM "
                + prefix + "group WHERE owner_uuid = ? AND name = ?)";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, owner.toString());
            statement.setString(2, name);
            return statement.executeUpdate() > 0;
        }
    }

    static void replace(Connection connection, String prefix, UUID owner, String name, List<Row> rows) throws SQLException {
        try (OwnerLock ignored = OwnerLock.acquire(connection, prefix, owner)) {
            replaceUnlocked(connection, prefix, owner, name, rows);
        }
    }

    // The original schema only has a UUID PK. Two first saves otherwise both insert
    // a random group ID for the same owner/name. Keep old rows and IDs untouched.
    private static final class OwnerLock implements AutoCloseable {
        private final Connection connection;
        private final String name;

        private OwnerLock(Connection connection, String name) {
            this.connection = connection;
            this.name = name;
        }

        static OwnerLock acquire(Connection connection, String prefix, UUID owner) throws SQLException {
            String product = connection.getMetaData().getDatabaseProductName();
            if (!"MySQL".equalsIgnoreCase(product) && !"MariaDB".equalsIgnoreCase(product)) return null;
            String key = connection.getCatalog() + ":" + prefix + ":" + owner;
            String name = "LiuParticles:" + UUID.nameUUIDFromBytes(key.getBytes(StandardCharsets.UTF_8));
            try (PreparedStatement statement = connection.prepareStatement("SELECT GET_LOCK(?, 5)")) {
                statement.setString(1, name);
                try (ResultSet result = statement.executeQuery()) {
                    if (!result.next() || result.getInt(1) != 1) {
                        throw new SQLException("Particle group lock unavailable for " + owner);
                    }
                }
            }
            return new OwnerLock(connection, name);
        }

        @Override
        public void close() throws SQLException {
            try (PreparedStatement statement = this.connection.prepareStatement("SELECT RELEASE_LOCK(?)")) {
                statement.setString(1, this.name);
                try (ResultSet result = statement.executeQuery()) {
                    if (!result.next() || result.getInt(1) != 1) {
                        throw new SQLException("Particle group lock release failed");
                    }
                }
            } catch (SQLException failure) {
                // A pooled connection must not retain a session lock.
                try {
                    this.connection.abort(Runnable::run);
                } catch (SQLException abort) {
                    failure.addSuppressed(abort);
                }
                throw failure;
            }
        }
    }

    private static void replaceUnlocked(Connection connection, String prefix, UUID owner, String name, List<Row> rows) throws SQLException {
        // RoseGarden owns the SQLite transaction. Use a savepoint without committing unrelated changes.
        boolean local = connection.getAutoCommit();
        if (local) connection.setAutoCommit(false);
        Savepoint savepoint = local ? null : connection.setSavepoint();
        try {
            write(connection, prefix, owner, name, rows);
            if (local) connection.commit();
            else connection.releaseSavepoint(savepoint);
        } catch (SQLException | RuntimeException | Error error) {
            try {
                if (local) connection.rollback();
                else {
                    connection.rollback(savepoint);
                    connection.releaseSavepoint(savepoint);
                }
            } catch (SQLException rollback) {
                error.addSuppressed(rollback);
                // Changing auto-commit after a failed rollback could commit a partial group.
                throw error;
            }
            if (local) connection.setAutoCommit(true);
            throw error;
        }
        if (local) connection.setAutoCommit(true);
    }

    private static void write(Connection connection, String prefix, UUID owner, String name, List<Row> rows) throws SQLException {
        String groupId = null;
        String select = "SELECT uuid FROM " + prefix + "group WHERE owner_uuid = ? AND name = ?";
        try (PreparedStatement statement = connection.prepareStatement(select)) {
            statement.setString(1, owner.toString());
            statement.setString(2, name);
            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) groupId = result.getString(1);
            }
        }
        if (groupId == null) {
            if (rows == null) return;
            groupId = UUID.randomUUID().toString();
            try (PreparedStatement statement = connection.prepareStatement(
                    "INSERT INTO " + prefix + "group (uuid, owner_uuid, name) VALUES (?, ?, ?)")) {
                statement.setString(1, groupId);
                statement.setString(2, owner.toString());
                statement.setString(3, name);
                statement.executeUpdate();
            }
        } else {
            try (PreparedStatement statement = connection.prepareStatement(
                    "DELETE FROM " + prefix + "particle WHERE group_uuid = ?")) {
                statement.setString(1, groupId);
                statement.executeUpdate();
            }
            if (rows == null) {
                try (PreparedStatement statement = connection.prepareStatement(
                        "DELETE FROM " + prefix + "group WHERE uuid = ?")) {
                    statement.setString(1, groupId);
                    statement.executeUpdate();
                }
                return;
            }
        }
        if (rows.isEmpty()) return;
        String insert = "INSERT INTO " + prefix + "particle (uuid, group_uuid, id, effect, style, item_material, "
                + "block_material, note, r, g, b, a, r_end, g_end, b_end, duration) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(insert)) {
            for (Row row : rows) {
                row.bind(statement, groupId);
                statement.addBatch();
            }
            statement.executeBatch();
        }
    }
}
