import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;

/**
 * 本地开发辅助：在便携 PostgreSQL 上创建 / 重置 campuswork 数据库（可重复执行）。
 * 用法：java -cp <postgresql 驱动 jar> scripts/InitDb.java [reset]
 *   不带参数：仅确保数据库存在
 *   带 reset：先断开连接并删除数据库（后端需先停止），再重建
 */
public class InitDb {
    public static void main(String[] args) throws Exception {
        boolean reset = args.length > 0 && "reset".equalsIgnoreCase(args[0]);
        String url = System.getenv().getOrDefault("CW_PG_ADMIN_URL", "jdbc:postgresql://127.0.0.1:5432/postgres");
        String user = System.getenv().getOrDefault("CW_PG_USER", "campuswork");
        try (Connection conn = DriverManager.getConnection(url, user, "");
             Statement st = conn.createStatement()) {
            if (reset) {
                st.execute("select pg_terminate_backend(pid) from pg_stat_activity where datname = 'campuswork' and pid <> pg_backend_pid()");
                st.execute("drop database if exists campuswork");
                System.out.println("database campuswork dropped");
            }
            try (ResultSet rs = st.executeQuery("select 1 from pg_database where datname = 'campuswork'")) {
                if (rs.next()) {
                    System.out.println("database campuswork already exists");
                } else {
                    st.execute("create database campuswork");
                    System.out.println("database campuswork created");
                }
            }
        }
    }
}
