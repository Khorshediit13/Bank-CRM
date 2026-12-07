package com.bankcrm.security;

import java.util.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RoleService {

  private final JdbcTemplate jdbc;

  public RoleService(JdbcTemplate jdbc) {
    this.jdbc = jdbc;
  }

  public Set<String> permissions(String role) {
    return new HashSet<>(
        jdbc.queryForList(
            "select p.name from permissions p join role_permissions rp on rp.permission_id=p.id"
                + " join roles r on r.id=rp.role_id where r.name=?",
            String.class,
            role));
  }

  @Transactional
  public void assign(long user, String role) {
    jdbc.update("delete from user_roles where user_id=?", user);
    jdbc.update(
        "insert into user_roles(user_id,role_id) select ?,id from roles where name=?", user, role);
  }
}
