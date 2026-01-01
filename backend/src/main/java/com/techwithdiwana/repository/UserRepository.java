
package com.techwithdiwana.repository;

import com.techwithdiwana.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {
}
