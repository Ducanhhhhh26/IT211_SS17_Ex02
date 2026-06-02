package springboot.ex02.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import springboot.ex02.entity.User;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);
}

