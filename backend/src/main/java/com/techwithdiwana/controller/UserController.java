
package com.techwithdiwana.controller;

import com.techwithdiwana.entity.User;
import com.techwithdiwana.service.UserService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {

  private final UserService service;

  public UserController(UserService service) {
    this.service = service;
  }

  @GetMapping
  public List<User> users() {
    return service.getAllUsers();
  }
}
