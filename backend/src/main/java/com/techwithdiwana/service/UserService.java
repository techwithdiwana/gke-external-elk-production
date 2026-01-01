
package com.techwithdiwana.service;

import com.techwithdiwana.entity.User;
import com.techwithdiwana.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserService {

  private final UserRepository repo;

  public UserService(UserRepository repo) {
    this.repo = repo;
  }

  public List<User> getAllUsers() {
    return repo.findAll();
  }
}
