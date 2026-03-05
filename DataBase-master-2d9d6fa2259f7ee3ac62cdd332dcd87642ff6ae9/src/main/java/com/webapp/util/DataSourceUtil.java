package com.webapp.util;

import com.alibaba.druid.pool.DruidDataSource;
import javax.sql.DataSource;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Properties;

/**
 * 数据库连接池工具类
 */
public class DataSourceUtil {
    private static DruidDataSource dataSource;

    // 静态初始化块，加载配置并创建连接池
    static {
        try {
            initDataSource();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * 初始化数据源
     */
    private static void initDataSource() throws IOException {
        // 加载 db.properties 配置文件
        Properties props = new Properties();
        InputStream input = DataSourceUtil.class.getClassLoader()
                .getResourceAsStream("db.properties");
        props.load(input);

        // 初始化 Druid 连接池
        dataSource = new DruidDataSource();
        dataSource.setDriverClassName(props.getProperty("driverClassName"));
        dataSource.setUrl(props.getProperty("url"));
        dataSource.setUsername(props.getProperty("username"));
        dataSource.setPassword(props.getProperty("password"));

        // 设置连接池参数
        dataSource.setInitialSize(Integer.parseInt(props.getProperty("initialSize")));
        dataSource.setMaxActive(Integer.parseInt(props.getProperty("maxActive")));
        dataSource.setMaxWait(Long.parseLong(props.getProperty("maxWait")));
    }

    /**
     * 获取数据源
     */
    public static DataSource getDataSource() {
        return dataSource;
    }

    /**
     * 获取数据库连接
     */
    public static Connection getConnection() throws SQLException {
        return dataSource.getConnection();
    }
}