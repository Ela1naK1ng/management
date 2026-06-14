package com.example.homestay.config;

import com.example.homestay.entity.Facility;
import com.example.homestay.entity.Role;
import com.example.homestay.entity.User;
import com.example.homestay.mapper.FacilityMapper;
import com.example.homestay.mapper.RoleMapper;
import com.example.homestay.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.sql.Statement;
import java.time.LocalDateTime;

@Component
public class DatabaseInitializer implements CommandLineRunner {

    @Autowired
    private DataSource dataSource;

    @Autowired
    private RoleMapper roleMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private FacilityMapper facilityMapper;

    @Override
    public void run(String... args) throws Exception {
        if (!isDatabaseInitialized()) {
            System.out.println("数据库为空，开始创建表和初始化数据...");
            createTables();
            initializeData();
            System.out.println("数据初始化完成！");
        } else {
            System.out.println("数据库已存在数据，跳过初始化");
        }
    }

    private boolean isDatabaseInitialized() {
        try (Connection connection = dataSource.getConnection()) {
            DatabaseMetaData metaData = connection.getMetaData();
            ResultSet tables = metaData.getTables(null, null, "orders", null);
            return tables.next();
        } catch (Exception e) {
            System.out.println("检查表失败，可能表不存在: " + e.getMessage());
            return false;
        }
    }

    private void createTables() throws Exception {
        try (Connection connection = dataSource.getConnection();
             Statement statement = connection.createStatement()) {
            
            // 创建角色表
            String createRoleTable = 
                "CREATE TABLE IF NOT EXISTS role (" +
                "id BIGINT AUTO_INCREMENT PRIMARY KEY, " +
                "name VARCHAR(50) NOT NULL, " +
                "description VARCHAR(200), " +
                "create_time DATETIME, " +
                "update_time DATETIME" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;";
            statement.execute(createRoleTable);

            // 创建用户表
            String createUserTable = 
                "CREATE TABLE IF NOT EXISTS user (" +
                "id BIGINT AUTO_INCREMENT PRIMARY KEY, " +
                "username VARCHAR(50) NOT NULL UNIQUE, " +
                "password VARCHAR(200) NOT NULL, " +
                "phone VARCHAR(20), " +
                "email VARCHAR(100), " +
                "nickname VARCHAR(50), " +
                "avatar VARCHAR(255), " +
                "role_id INT NOT NULL DEFAULT 2, " +
                "status INT NOT NULL DEFAULT 1, " +
                "id_card VARCHAR(50), " +
                "bank_info VARCHAR(200), " +
                "create_time DATETIME, " +
                "update_time DATETIME" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;";
            statement.execute(createUserTable);

            // 创建设施表
            String createFacilityTable = 
                "CREATE TABLE IF NOT EXISTS facility (" +
                "id BIGINT AUTO_INCREMENT PRIMARY KEY, " +
                "name VARCHAR(50) NOT NULL, " +
                "icon VARCHAR(50), " +
                "category INT, " +
                "create_time DATETIME, " +
                "update_time DATETIME" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;";
            statement.execute(createFacilityTable);

            // 创建民宿表
            String createHotelTable = 
                "CREATE TABLE IF NOT EXISTS hotel (" +
                "id BIGINT AUTO_INCREMENT PRIMARY KEY, " +
                "name VARCHAR(100) NOT NULL, " +
                "address VARCHAR(500) NOT NULL, " +
                "description TEXT, " +
                "owner_id BIGINT NOT NULL, " +
                "status INT NOT NULL DEFAULT 0, " +
                "audit_status INT NOT NULL DEFAULT 0, " +
                "cover_image VARCHAR(500), " +
                "price DECIMAL(10,2), " +
                "min_guests INT DEFAULT 1, " +
                "max_guests INT DEFAULT 4, " +
                "create_time DATETIME, " +
                "update_time DATETIME, " +
                "FOREIGN KEY (owner_id) REFERENCES user(id)" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;";
            statement.execute(createHotelTable);

            // 创建房间表
            String createRoomTable = 
                "CREATE TABLE IF NOT EXISTS room (" +
                "id BIGINT AUTO_INCREMENT PRIMARY KEY, " +
                "hotel_id BIGINT NOT NULL, " +
                "name VARCHAR(50) NOT NULL, " +
                "type VARCHAR(50), " +
                "price DECIMAL(10,2) NOT NULL, " +
                "capacity INT DEFAULT 2, " +
                "status INT NOT NULL DEFAULT 1, " +
                "description TEXT, " +
                "cover_image VARCHAR(500), " +
                "create_time DATETIME, " +
                "update_time DATETIME, " +
                "FOREIGN KEY (hotel_id) REFERENCES hotel(id)" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;";
            statement.execute(createRoomTable);

            // 创建订单表
            String createOrderTable = 
                "CREATE TABLE IF NOT EXISTS orders (" +
                "id BIGINT AUTO_INCREMENT PRIMARY KEY, " +
                "order_no VARCHAR(50) NOT NULL UNIQUE, " +
                "tenant_id BIGINT NOT NULL, " +
                "hotel_id BIGINT NOT NULL, " +
                "room_id BIGINT NOT NULL, " +
                "check_in_time DATETIME NOT NULL, " +
                "check_out_time DATETIME NOT NULL, " +
                "total_price DECIMAL(10,2) NOT NULL, " +
                "deposit DECIMAL(10,2), " +
                "status INT NOT NULL DEFAULT 0, " +
                "guest_name VARCHAR(50), " +
                "guest_phone VARCHAR(20), " +
                "guest_id_card VARCHAR(50), " +
                "notes TEXT, " +
                "create_time DATETIME, " +
                "update_time DATETIME, " +
                "FOREIGN KEY (tenant_id) REFERENCES user(id), " +
                "FOREIGN KEY (hotel_id) REFERENCES hotel(id), " +
                "FOREIGN KEY (room_id) REFERENCES room(id)" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;";
            statement.execute(createOrderTable);

            // 创建评价表
            String createReviewTable = 
                "CREATE TABLE IF NOT EXISTS review (" +
                "id BIGINT AUTO_INCREMENT PRIMARY KEY, " +
                "order_id BIGINT NOT NULL, " +
                "hotel_id BIGINT NOT NULL, " +
                "tenant_id BIGINT NOT NULL, " +
                "rating INT NOT NULL, " +
                "content TEXT, " +
                "images VARCHAR(1000), " +
                "reply TEXT, " +
                "status INT NOT NULL DEFAULT 1, " +
                "create_time DATETIME, " +
                "update_time DATETIME, " +
                "FOREIGN KEY (order_id) REFERENCES orders(id), " +
                "FOREIGN KEY (hotel_id) REFERENCES hotel(id), " +
                "FOREIGN KEY (tenant_id) REFERENCES user(id)" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;";
            statement.execute(createReviewTable);

            // 创建民宿设施关联表
            String createHotelFacilityTable = 
                "CREATE TABLE IF NOT EXISTS hotel_facility (" +
                "id BIGINT AUTO_INCREMENT PRIMARY KEY, " +
                "hotel_id BIGINT NOT NULL, " +
                "facility_id BIGINT NOT NULL, " +
                "FOREIGN KEY (hotel_id) REFERENCES hotel(id), " +
                "FOREIGN KEY (facility_id) REFERENCES facility(id)" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;";
            statement.execute(createHotelFacilityTable);

            System.out.println("所有表创建成功！");
        }
    }

    private void initializeData() {
        // 初始化角色
        Role adminRole = new Role();
        adminRole.setName("admin");
        adminRole.setDescription("系统管理员");
        adminRole.setCreateTime(LocalDateTime.now());
        adminRole.setUpdateTime(LocalDateTime.now());
        roleMapper.insert(adminRole);

        Role tenantRole = new Role();
        tenantRole.setName("tenant");
        tenantRole.setDescription("普通租客用户");
        tenantRole.setCreateTime(LocalDateTime.now());
        tenantRole.setUpdateTime(LocalDateTime.now());
        roleMapper.insert(tenantRole);

        Role ownerRole = new Role();
        ownerRole.setName("owner");
        ownerRole.setDescription("民宿房东用户");
        ownerRole.setCreateTime(LocalDateTime.now());
        ownerRole.setUpdateTime(LocalDateTime.now());
        roleMapper.insert(ownerRole);

        // 初始化管理员用户
        User admin = new User();
        admin.setUsername("admin");
        admin.setPassword("password");
        admin.setPhone("13800138000");
        admin.setEmail("admin@example.com");
        admin.setNickname("系统管理员");
        admin.setRoleId(1);
        admin.setStatus(1);
        admin.setCreateTime(LocalDateTime.now());
        admin.setUpdateTime(LocalDateTime.now());
        userMapper.insert(admin);

        // 初始化设施
        String[][] facilities = {
            {"免费WiFi", "wifi", "1"},
            {"空调", "aircon", "1"},
            {"热水器", "heater", "1"},
            {"独立卫生间", "bathroom", "1"},
            {"厨房", "kitchen", "1"},
            {"洗衣机", "washer", "1"},
            {"停车位", "parking", "2"},
            {"电梯", "elevator", "2"},
            {"门禁系统", "access", "2"},
            {"24小时前台", "reception", "2"},
            {"健身房", "gym", "3"},
            {"游泳池", "pool", "3"},
            {"餐厅", "restaurant", "3"},
            {"烧烤区", "bbq", "3"},
            {"花园", "garden", "3"}
        };

        for (String[] f : facilities) {
            Facility facility = new Facility();
            facility.setName(f[0]);
            facility.setIcon(f[1]);
            facility.setCategory(Integer.parseInt(f[2]));
            facility.setCreateTime(LocalDateTime.now());
            facility.setUpdateTime(LocalDateTime.now());
            facilityMapper.insert(facility);
        }
    }
}
