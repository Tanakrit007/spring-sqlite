package th.ac.npru.se.spring_sqlite;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductRepository productRepository;

    // ใช้ Constructor Injection เพื่อ inject ProductRepository
    public ProductController(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    // GET /api/products - ดึงข้อมูลสินค้าทั้งหมด
    @GetMapping
    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    // GET /api/products/{id} - ดึงข้อมูลสินค้าตาม ID
    @GetMapping("/{id}")
    public ResponseEntity<Product> getProductById(@PathVariable Long id) {
        return productRepository.findById(id)
                .map(ResponseEntity::ok) // ถ้าเจอข้อมูล, ส่ง 200 OK พร้อมข้อมูล
                .orElse(ResponseEntity.notFound().build()); // ถ้าไม่เจอ, ส่ง 404 Not Found
    }

    // POST /api/products - สร้างสินค้าใหม่
    @PostMapping
    public ResponseEntity<Product> createProduct(@RequestBody Product product) {
        // สร้าง Product ใหม่และคืนค่าพร้อม status 201 Created
        Product createdProduct = productRepository.create(product);
        return new ResponseEntity<>(createdProduct, HttpStatus.CREATED);
    }

    // PUT /api/products/{id} - อัปเดตข้อมูลสินค้า
    @PutMapping("/{id}")
    public ResponseEntity<Product> updateProduct(@PathVariable Long id, @RequestBody Product productDetails) {
        // ตรวจสอบว่ามีสินค้านี้อยู่จริงหรือไม่
        return productRepository.findById(id)
                .map(existingProduct -> {
                    // สร้าง object ใหม่พร้อม id เดิมและข้อมูลใหม่
                    Product updatedProduct = new Product(id, productDetails.name(), productDetails.price());
                    productRepository.update(updatedProduct);
                    return ResponseEntity.ok(updatedProduct);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    // DELETE /api/products/{id} - ลบข้อมูลสินค้า
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable Long id) {
        int rowsAffected = productRepository.deleteById(id);
        if (rowsAffected > 0) {
            return ResponseEntity.noContent().build(); // ถ้าลบสำเร็จ, ส่ง 204 No Content
        } else {
            return ResponseEntity.notFound().build(); // ถ้าไม่เจอ ID ที่จะลบ, ส่ง 404 Not Found
        }
    }
}