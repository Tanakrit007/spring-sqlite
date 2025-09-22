package th.ac.npru.se.spring_sqlite;

import java.util.List;
import java.util.Optional;

public interface ProductRepository {

    // คืนค่ารายการสินค้าทั้งหมด
    List<Product> findAll();

    // คืนค่าสินค้าตาม id ที่ระบุ
    Optional<Product> findById(Long id);

    // บันทึกสินค้าใหม่ (ไม่มี id) หรืออัปเดตสินค้าเดิม (มี id)
    Product save(Product product);
   
    // สร้างสินค้าใหม่และคืนค่า id ที่ถูกสร้าง
    Product create(Product product);

    // อัปเดตข้อมูลสินค้า
    int update(Product product);

    // ลบสินค้าตาม id
    int deleteById(Long id);
}
