package com.mysuperproject.atelier.repository;

import com.mysuperproject.atelier.entity.Order;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class OrderRepository implements Dao<Integer, Order> {

  private final String dbUrl = com.mysuperproject.atelier.util.DbConfig.getDbUrl();

  @Override
  public boolean delete(Integer id) {
    String sql = "DELETE FROM orders WHERE id = ?";
    try (Connection conn = DriverManager.getConnection(dbUrl);
        PreparedStatement pstmt = conn.prepareStatement(sql)) {
      pstmt.setInt(1, id);
      return pstmt.executeUpdate() > 0;
    } catch (SQLException e) {
      return false;
    }
  }

  @Override
  public Order save(Order order) {
    String sql = "INSERT INTO orders(client_id, assigned_master_id, order_date, status, total_price, notes) VALUES(?,?,?,?,?,?)";
    try (Connection conn = DriverManager.getConnection(dbUrl);
        PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
      pstmt.setInt(1, order.getClientId());
      if (order.getAssignedMasterId() != null) {
        pstmt.setInt(2, order.getAssignedMasterId());
      } else {
        pstmt.setNull(2, java.sql.Types.INTEGER);
      }
      pstmt.setString(3, order.getOrderDate() != null ? order.getOrderDate().toString()
          : java.time.LocalDateTime.now().toString());
      pstmt.setString(4, order.getStatus());
      pstmt.setBigDecimal(5, order.getTotalPrice());
      pstmt.setString(6, order.getNotes());
      pstmt.executeUpdate();
      try (ResultSet rs = pstmt.getGeneratedKeys()) {
        if (rs.next()) {
          order.setId(rs.getInt(1));
        }
      }
    } catch (SQLException e) {
      e.printStackTrace();
    }
    return order;
  }

  @Override
  public boolean update(Order order) {
    String sql = "UPDATE orders SET client_id=?, assigned_master_id=?, status=?, total_price=?, notes=? WHERE id=?";
    try (Connection conn = DriverManager.getConnection(dbUrl);
        PreparedStatement pstmt = conn.prepareStatement(sql)) {
      pstmt.setInt(1, order.getClientId());
      if (order.getAssignedMasterId() != null) {
        pstmt.setInt(2, order.getAssignedMasterId());
      } else {
        pstmt.setNull(2, java.sql.Types.INTEGER);
      }
      pstmt.setString(3, order.getStatus());
      pstmt.setBigDecimal(4, order.getTotalPrice());
      pstmt.setString(5, order.getNotes());
      pstmt.setInt(6, order.getId());
      pstmt.executeUpdate();
    } catch (SQLException e) {
    }
    return false;
  }

  @Override
  public Optional<Order> findById(Integer id) {
    String sql = "SELECT * FROM orders WHERE id = ?";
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
  public List<Order> findAll() {
    List<Order> list = new ArrayList<>();
    String sql = "SELECT * FROM orders";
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

  private Order mapRow(ResultSet rs) throws SQLException {
    return Order.builder()
        .id(rs.getInt("id"))
        .clientId(rs.getInt("client_id"))
        .assignedMasterId(rs.getInt("assigned_master_id"))
        .orderDate(rs.getString("order_date") != null ? java.time.LocalDateTime.parse(
            rs.getString("order_date").replace(" ", "T")) : null)
        .status(rs.getString("status"))
        .totalPrice(rs.getBigDecimal("total_price"))
        .notes(rs.getString("notes"))
        .build();
  }
}
