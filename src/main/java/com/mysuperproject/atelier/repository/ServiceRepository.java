package com.mysuperproject.atelier.repository;

import com.mysuperproject.atelier.entity.Service;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ServiceRepository implements Dao<Integer, Service> {

  private final String dbUrl = com.mysuperproject.atelier.util.DbConfig.getDbUrl();

  @Override
  public boolean delete(Integer id) {
    String sql = "DELETE FROM services WHERE id = ?";
    try (Connection conn = DriverManager.getConnection(dbUrl);
        PreparedStatement pstmt = conn.prepareStatement(sql)) {
      pstmt.setInt(1, id);
      return pstmt.executeUpdate() > 0;
    } catch (SQLException e) {
      return false;
    }
  }

  @Override
  public Service save(Service service) {
    String sql = "INSERT INTO services(service_name, description, base_price) VALUES(?,?,?)";
    try (Connection conn = DriverManager.getConnection(dbUrl);
        PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
      pstmt.setString(1, service.getServiceName());
      pstmt.setString(2, service.getDescription());
      pstmt.setBigDecimal(3, service.getBasePrice());
      pstmt.executeUpdate();
      try (ResultSet rs = pstmt.getGeneratedKeys()) {
        if (rs.next()) {
          service.setId(rs.getInt(1));
        }
      }
    } catch (SQLException e) {
    }
    return service;
  }

  @Override
  public boolean update(Service service) {
    String sql = "UPDATE services SET service_name=?, description=?, base_price=? WHERE id=?";
    try (Connection conn = DriverManager.getConnection(dbUrl);
        PreparedStatement pstmt = conn.prepareStatement(sql)) {
      pstmt.setString(1, service.getServiceName());
      pstmt.setString(2, service.getDescription());
      pstmt.setBigDecimal(3, service.getBasePrice());
      pstmt.setInt(4, service.getId());
      pstmt.executeUpdate();
    } catch (SQLException e) {
    }
    return false;
  }

  @Override
  public Optional<Service> findById(Integer id) {
    String sql = "SELECT * FROM services WHERE id = ?";
    try (Connection conn = DriverManager.getConnection(dbUrl);
        PreparedStatement pstmt = conn.prepareStatement(sql)) {
      pstmt.setInt(1, id);
      try (ResultSet rs = pstmt.executeQuery()) {
        if (rs.next()) {
          return Optional.of(mapRow(rs));
        }
      }
    } catch (SQLException e) {
    }
    return Optional.empty();
  }

  @Override
  public List<Service> findAll() {
    List<Service> list = new ArrayList<>();
    String sql = "SELECT * FROM services";
    try (Connection conn = DriverManager.getConnection(dbUrl);
        Statement stmt = conn.createStatement();
        ResultSet rs = stmt.executeQuery(sql)) {
      while (rs.next()) {
        list.add(mapRow(rs));
      }
    } catch (SQLException e) {
    }
    return list;
  }

  private Service mapRow(ResultSet rs) throws SQLException {
    return Service.builder()
        .id(rs.getInt("id"))
        .serviceName(rs.getString("service_name"))
        .description(rs.getString("description"))
        .basePrice(rs.getBigDecimal("base_price"))
        .build();
  }
}
