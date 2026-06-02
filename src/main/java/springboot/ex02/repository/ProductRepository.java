package springboot.ex02.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import springboot.ex02.entity.Product;

public interface ProductRepository extends JpaRepository<Product, Long> {
}

