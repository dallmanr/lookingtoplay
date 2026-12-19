package com.dallman.lookingtoplay.repository;

import com.dallman.lookingtoplay.authority.Authority;
import org.springframework.data.jpa.repository.JpaRepository;

/** Defines database access for permission assignments attached to accounts. */
public interface AuthorityRepository extends JpaRepository<Authority, Integer> {
    Authority findByAuthority(String authority);
}
