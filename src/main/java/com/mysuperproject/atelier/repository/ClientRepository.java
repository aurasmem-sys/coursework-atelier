package com.mysuperproject.atelier.repository;

import com.mysuperproject.atelier.entity.Client;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ClientRepository implements Dao<Integer, Client> {

  private final String dbUrl = com.mysuperproject.atelier.util.DbConfig.getDbUrl();

  @Override
  public boolean delete(Integer id) {
    String sql = "DELETE FROM clients WHERE id = ?";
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
  public Client save(Client client) {
    String sql = "INSERT INTO clients(first_name, last_name, phone_number, email, notes) VALUES(?,?,?,?,?)";
    try (Connection conn = DriverManager.getConnection(dbUrl);
        PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
      pstmt.setString(1, client.getFirstName());
      pstmt.setString(2, client.getLastName());
      pstmt.setString(3, client.getPhoneNumber());
      pstmt.setString(4, client.getEmail());
      pstmt.setString(5, client.getNotes());
      pstmt.executeUpdate();
      try (ResultSet rs = pstmt.getGeneratedKeys()) {
        if (rs.next()) {
          client.setId(rs.getInt(1));
        }
      }
    } catch (SQLException e) {
      e.printStackTrace();
    }
    return client;
  }

  @Override
  public boolean update(Client client) {
    String sql = "UPDATE clients SET first_name=?, last_name=?, phone_number=?, email=?, notes=? WHERE id=?";
    try (Connection conn = DriverManager.getConnection(dbUrl);
        PreparedStatement pstmt = conn.prepareStatement(sql)) {
      pstmt.setString(1, client.getFirstName());
      pstmt.setString(2, client.getLastName());
      pstmt.setString(3, client.getPhoneNumber());
      pstmt.setString(4, client.getEmail());
      pstmt.setString(5, client.getNotes());
      pstmt.setInt(6, client.getId());
      pstmt.executeUpdate();
    } catch (SQLException e) {
      e.printStackTrace();
    }
    return false;
  }

  @Override
  public Optional<Client> findById(Integer id) {
    String sql = "SELECT * FROM clients WHERE id = ?";
    try (Connection conn = DriverManager.getConnection(dbUrl);
        PreparedStatement pstmt = conn.prepareStatement(sql)) {
      pstmt.setInt(1, id);
      try (ResultSet rs = pstmt.executeQuery()) {
        if (rs.next()) {
          return Optional.of(mapResultSetToClient(rs));
        }
      }
    } catch (SQLException e) {
      e.printStackTrace();
    }
    return Optional.empty();
  }

  @Override
  public List<Client> findAll() {
    List<Client> list = new ArrayList<>();
    String sql = "SELECT * FROM clients";
    try (Connection conn = DriverManager.getConnection(dbUrl);
        Statement stmt = conn.createStatement();
        ResultSet rs = stmt.executeQuery(sql)) {
      while (rs.next()) {
        list.add(mapResultSetToClient(rs));
      }
    } catch (SQLException e) {
      e.printStackTrace();
    }
    return list;
  }

  public Optional<Client> findByEmail(String email) {
    String sql = "SELECT * FROM clients WHERE email = ?";
    try (Connection conn = DriverManager.getConnection(dbUrl);
        PreparedStatement pstmt = conn.prepareStatement(sql)) {
      pstmt.setString(1, email);
      try (ResultSet rs = pstmt.executeQuery()) {
        if (rs.next()) {
          return Optional.of(mapResultSetToClient(rs));
        }
      }
    } catch (SQLException e) {
      e.printStackTrace();
    }
    return Optional.empty();
  }

  private Client mapResultSetToClient(ResultSet rs) throws SQLException {
    return Client.builder()
        .id(rs.getInt("id"))
        .firstName(rs.getString("first_name"))
        .lastName(rs.getString("last_name"))
        .phoneNumber(rs.getString("phone_number"))
        .email(rs.getString("email"))
        .notes(rs.getString("notes"))
        .build();
  }
}
