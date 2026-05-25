package com.mysuperproject.atelier.repository;

import com.mysuperproject.atelier.entity.Material;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class MaterialRepository implements Dao<Integer, Material> {

  private final String dbUrl = com.mysuperproject.atelier.util.DbConfig.getDbUrl();

  @Override
  public boolean delete(Integer id) {
    String sql = "DELETE FROM materials WHERE id = ?";
    try (Connection conn = DriverManager.getConnection(dbUrl);
        PreparedStatement pstmt = conn.prepareStatement(sql)) {
      pstmt.setInt(1, id);
      return pstmt.executeUpdate() > 0;
    } catch (SQLException e) {
      return false;
    }
  }

  @Override
  public Material save(Material material) {
    String sql = "INSERT INTO materials(material_name, unit, price_per_unit, stock_quantity) VALUES(?,?,?,?)";
    try (Connection conn = DriverManager.getConnection(dbUrl);
        PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
      pstmt.setString(1, material.getMaterialName());
      pstmt.setString(2, material.getUnit());
      pstmt.setBigDecimal(3, material.getPricePerUnit());
      pstmt.setBigDecimal(4, material.getStockQuantity());
      pstmt.executeUpdate();
      try (ResultSet rs = pstmt.getGeneratedKeys()) {
        if (rs.next()) {
          material.setId(rs.getInt(1));
        }
      }
    } catch (SQLException e) {
    }
    return material;
  }

  @Override
  public boolean update(Material material) {
    String sql = "UPDATE materials SET material_name=?, unit=?, price_per_unit=?, stock_quantity=? WHERE id=?";
    try (Connection conn = DriverManager.getConnection(dbUrl);
        PreparedStatement pstmt = conn.prepareStatement(sql)) {
      pstmt.setString(1, material.getMaterialName());
      pstmt.setString(2, material.getUnit());
      pstmt.setBigDecimal(3, material.getPricePerUnit());
      pstmt.setBigDecimal(4, material.getStockQuantity());
      pstmt.setInt(5, material.getId());
      pstmt.executeUpdate();
    } catch (SQLException e) {
    }
    return false;
  }

  @Override
  public Optional<Material> findById(Integer id) {
    String sql = "SELECT * FROM materials WHERE id = ?";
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
  public List<Material> findAll() {
    List<Material> list = new ArrayList<>();
    String sql = "SELECT * FROM materials";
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

  private Material mapRow(ResultSet rs) throws SQLException {
    return Material.builder()
        .id(rs.getInt("id"))
        .materialName(rs.getString("material_name"))
        .unit(rs.getString("unit"))
        .pricePerUnit(rs.getBigDecimal("price_per_unit"))
        .stockQuantity(rs.getBigDecimal("stock_quantity"))
        .build();
  }
}
