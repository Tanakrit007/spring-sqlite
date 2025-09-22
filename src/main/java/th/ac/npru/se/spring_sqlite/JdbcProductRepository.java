package th.ac.npru.se.spring_sqlite;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

@Repository
public class JdbcProductRepository implements ProductRepository {

    private final JdbcTemplate jdbcTemplate;

    // ใช้ Constructor Injection เพื่อ inject JdbcTemplate
    public JdbcProductRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // RowMapper ทำหน้าที่แปลงแต่ละแถวของ ResultSet ไปเป็น Java object
    private final RowMapper<Product> productRowMapper = (rs, rowNum) -> new Product(
            rs.getLong("id"),
            rs.getString("name"),
            rs.getDouble("price")
    );

    
    @Override
    public List<Product> findAll() {
        String sql = "SELECT * FROM products";
        return jdbcTemplate.query(sql, productRowMapper);
    }

    @Override
    public Optional<Product> findById(Long id) {
        String sql = "SELECT * FROM products WHERE id = ?";
        // queryForObject อาจจะโยน EmptyResultDataAccessException ถ้าไม่พบข้อมูล
        // เราจึงใช้ try-catch เพื่อจัดการและคืนค่า Optional.empty()
        try {
            Product product = jdbcTemplate.queryForObject(sql, new Object[]{id}, productRowMapper);
            return Optional.ofNullable(product);
        } catch (Exception e) {
            return Optional.empty();
        }
    }

    @Override
    public Product save(Product product) {
        if (product.id() == null) {
            return create(product);
        } else {
            update(product);
            return product;
        }
    }
   
    @Override
    public Product create(Product product) {
        String sql = "INSERT INTO products (name, price) VALUES (?, ?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, product.name());
            ps.setDouble(2, product.price());
            return ps;
        }, keyHolder);

        // ดึง ID ที่ถูกสร้างขึ้นมาใหม่
        Long newId = Objects.requireNonNull(keyHolder.getKey()).longValue();
        return new Product(newId, product.name(), product.price());
    }

    @Override
    public int update(Product product) {
        String sql = "UPDATE products SET name = ?, price = ? WHERE id = ?";
        return jdbcTemplate.update(sql, product.name(), product.price(), product.id());
    }

    @Override
    public int deleteById(Long id) {
        String sql = "DELETE FROM products WHERE id = ?";
        return jdbcTemplate.update(sql, id);
    }
}
