package com.mysuperproject.atelier.repository;

import com.mysuperproject.atelier.entity.User;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class UserRepository implements Dao<Integer, User> {

  private final String dbUrl = com.mysuperproject.atelier.util.DbConfig.getDbUrl();

  @Override
  public boolean delete(Integer id) {
    String sql = "DELETE FROM users WHERE id = ?";
    try (Connection conn = DriverManager.getConnection(dbUrl);
        PreparedStatement pstmt = conn.prepareStatement(sql)) {
      pstmt.setInt(1, id);
      return pstmt.executeUpdate() > 0;
    } catch (SQLException e) {
      e.printStackTrace();
      return false;
    }
  }

  @Override
  public User save(User user) {
    String sql = "INSERT INTO users(first_name, last_name, email, password, role, is_email_verified) VALUES(?,?,?,?,?,?)";
    try (Connection conn = DriverManager.getConnection(dbUrl);
        PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
      pstmt.setString(1, user.getFirstName());
      pstmt.setString(2, user.getLastName());
      pstmt.setString(3, user.getEmail());
      pstmt.setString(4, user.getPassword());
      pstmt.setString(5, user.getRole());
      pstmt.setBoolean(6, user.isEmailVerified());
      pstmt.executeUpdate();
      try (ResultSet rs = pstmt.getGeneratedKeys()) {
        if (rs.next()) {
          user.setId(rs.getInt(1));
        }
      }
    } catch (SQLException e) {
      e.printStackTrace();
    }
    return user;
  }

  @Override
  public boolean update(User user) {
    String sql = "UPDATE users SET first_name=?, last_name=?, email=?, password=?, role=?, is_email_verified=? WHERE id=?";
    try (Connection conn = DriverManager.getConnection(dbUrl);
        PreparedStatement pstmt = conn.prepareStatement(sql)) {
      pstmt.setString(1, user.getFirstName());
      pstmt.setString(2, user.getLastName());
      pstmt.setString(3, user.getEmail());
      pstmt.setString(4, user.getPassword());
      pstmt.setString(5, user.getRole());
      pstmt.setBoolean(6, user.isEmailVerified());
      pstmt.setInt(7, user.getId());
      pstmt.executeUpdate();
    } catch (SQLException e) {
      e.printStackTrace();
    }
    return false;
  }

  @Override
  public Optional<User> findById(Integer id) {
    String sql = "SELECT * FROM users WHERE id = ?";
    try (Connection conn = DriverManager.getConnection(dbUrl);
        PreparedStatement pstmt = conn.prepareStatement(sql)) {
      pstmt.setInt(1, id);
      try (ResultSet rs = pstmt.executeQuery()) {
        if (rs.next()) {
          return Optional.of(mapResultSetToUser(rs));
        }
      }
    } catch (SQLException e) {
      e.printStackTrace();
    }
    return Optional.empty();
  }

  @Override
  public List<User> findAll() {
    List<User> list = new ArrayList<>();
    String sql = "SELECT * FROM users";
    try (Connection conn = DriverManager.getConnection(dbUrl);
        Statement stmt = conn.createStatement();
        ResultSet rs = stmt.executeQuery(sql)) {
      while (rs.next()) {
        list.add(mapResultSetToUser(rs));
      }
    } catch (SQLException e) {
      e.printStackTrace();
    }
    return list;
  }

  public Optional<User> findByEmail(String email) {
    String sql = "SELECT * FROM users WHERE email = ?";
    try (Connection conn = DriverManager.getConnection(dbUrl);
        PreparedStatement pstmt = conn.prepareStatement(sql)) {
      pstmt.setString(1, email);
      try (ResultSet rs = pstmt.executeQuery()) {
        if (rs.next()) {
          return Optional.of(mapResultSetToUser(rs));
        }
      }
    } catch (SQLException e) {
      e.printStackTrace();
    }
    return Optional.empty();
  }

  private User mapResultSetToUser(ResultSet rs) throws SQLException {
    return User.builder()
        .id(rs.getInt("id"))
        .firstName(rs.getString("first_name"))
        .lastName(rs.getString("last_name"))
        .email(rs.getString("email"))
        .password(rs.getString("password"))
        .role(rs.getString("role"))
        .isEmailVerified(rs.getBoolean("is_email_verified"))
        .build();
  }
}
