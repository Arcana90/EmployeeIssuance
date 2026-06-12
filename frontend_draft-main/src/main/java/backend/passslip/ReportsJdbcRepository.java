package backend.passslip;

import backend.db.ConnectionPoolManager;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class ReportsJdbcRepository {

    public ReportsStats getStats() {
        Connection connection = null;

        try {
            connection = ConnectionPoolManager.getInstance().acquire();

            int totalSlips = count(connection, """
                    SELECT COUNT(*)
                    FROM pass_slips
                    """);

            int currentlyOut = count(connection, """
                    SELECT COUNT(*)
                    FROM pass_slips
                    WHERE status = 'Out'
                    """);

            int official = count(connection, """
                    SELECT COUNT(*)
                    FROM pass_slips
                    WHERE reason_for_leaving ILIKE 'Type: Official Business%'
                    """);

            int avgMinutes = averageDurationMinutes(connection);

            return new ReportsStats(
                    totalSlips,
                    currentlyOut,
                    official,
                    formatDuration(avgMinutes)
            );

        } catch (Exception e) {
            e.printStackTrace();
            return new ReportsStats(0, 0, 0, "0m");

        } finally {
            ConnectionPoolManager.getInstance().release(connection);
        }
    }

    public List<ReportDepartmentSummary> findDepartmentSummaries() {
        List<ReportDepartmentSummary> summaries = new ArrayList<>();
        Connection connection = null;

        String sql = """
                SELECT
                    e.department,
                    COUNT(*) AS total_slips,
                    COUNT(*) FILTER (
                        WHERE ps.reason_for_leaving ILIKE 'Type: Official Business%'
                    ) AS official_count,
                    COUNT(*) FILTER (
                        WHERE ps.reason_for_leaving ILIKE 'Type: Personal%'
                    ) AS personal_count,
                    COALESCE(ROUND(AVG(ps.duration_minutes)), 0) AS avg_duration_minutes
                FROM pass_slips ps
                JOIN employees e ON ps.employee_id = e.employee_id
                GROUP BY e.department
                ORDER BY total_slips DESC, e.department
                """;

        try {
            connection = ConnectionPoolManager.getInstance().acquire();

            try (PreparedStatement statement = connection.prepareStatement(sql);
                 ResultSet resultSet = statement.executeQuery()) {

                while (resultSet.next()) {
                    int avgMinutes = resultSet.getInt("avg_duration_minutes");

                    summaries.add(new ReportDepartmentSummary(
                            resultSet.getString("department"),
                            resultSet.getInt("total_slips"),
                            resultSet.getInt("official_count"),
                            resultSet.getInt("personal_count"),
                            formatDuration(avgMinutes)
                    ));
                }
            }

        } catch (Exception e) {
            e.printStackTrace();

        } finally {
            ConnectionPoolManager.getInstance().release(connection);
        }

        return summaries;
    }

    private int count(Connection connection, String sql) throws Exception {
        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            if (resultSet.next()) {
                return resultSet.getInt(1);
            }

            return 0;
        }
    }

    private int averageDurationMinutes(Connection connection) throws Exception {
        String sql = """
                SELECT COALESCE(ROUND(AVG(duration_minutes)), 0) AS avg_minutes
                FROM pass_slips
                WHERE duration_minutes IS NOT NULL
                """;

        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            if (resultSet.next()) {
                return resultSet.getInt("avg_minutes");
            }

            return 0;
        }
    }

    private String formatDuration(int minutes) {
        if (minutes <= 0) {
            return "0m";
        }

        int hours = minutes / 60;
        int remainingMinutes = minutes % 60;

        if (hours == 0) {
            return remainingMinutes + "m";
        }

        if (remainingMinutes == 0) {
            return hours + "h";
        }

        return hours + "h " + remainingMinutes + "m";
    }
}