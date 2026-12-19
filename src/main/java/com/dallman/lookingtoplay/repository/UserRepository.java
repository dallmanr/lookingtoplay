package com.dallman.lookingtoplay.repository;

import com.dallman.lookingtoplay.user.User;
import org.springframework.data.jpa.repository.JpaRepository;


/** Defines account lookups used by enrollment and authentication workflows. */
public interface UserRepository extends JpaRepository<User, Integer> {

    User findByUsername(String username);

    User findByUsernameIgnoreCase(String username);

    User findById(int id);
}
