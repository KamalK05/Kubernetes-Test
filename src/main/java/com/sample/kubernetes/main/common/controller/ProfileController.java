package com.sample.kubernetes.main.common.controller;

import com.sample.kubernetes.main.common.controller.resource.User;
import lombok.AllArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@AllArgsConstructor
@Log4j2
public class ProfileController {

  @GetMapping("/v1/getProfile")
  public User getProfile() {
    log.info("/v1/getProfile is executed");
    return new User("Kubernetes", "30", "kubernetes30@gmail.com");
  }
}
