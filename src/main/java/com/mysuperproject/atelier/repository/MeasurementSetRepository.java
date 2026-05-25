package com.mysuperproject.atelier.repository;

import com.mysuperproject.atelier.entity.MeasurementSet;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class MeasurementSetRepository implements Dao<Integer, MeasurementSet> {

  private final String dbUrl = com.mysuperproject.atelier.util.DbConfig.getDbUrl();

  @Override
  public Optional<MeasurementSet> findById(Integer id) {
    String sql = "SELECT * FROM measurement_sets WHERE id = ?";
    try (Connection conn = DriverManager.getConnection(dbUrl);
        PreparedStatement pstmt = conn.prepareStatement(sql)) {
      pstmt.setInt(1, id);
      ResultSet rs = pstmt.executeQuery();
      if (rs.next()) {
        return Optional.of(mapResultSetToMeasurementSet(rs));
      }
    } catch (SQLException e) {
      System.err.println("РџРѕРјРёР»РєР° РїРѕС€СѓРєСѓ РјС–СЂРѕРє Р·Р° ID: " + e.getMessage());
    }
    return Optional.empty();
  }

  public Optional<MeasurementSet> findByClientId(Integer clientId) {
    String sql = "SELECT * FROM measurement_sets WHERE client_id = ? ORDER BY id DESC LIMIT 1";
    try (Connection conn = DriverManager.getConnection(dbUrl);
        PreparedStatement pstmt = conn.prepareStatement(sql)) {
      pstmt.setInt(1, clientId);
      ResultSet rs = pstmt.executeQuery();
      if (rs.next()) {
        return Optional.of(mapResultSetToMeasurementSet(rs));
      }
    } catch (SQLException e) {
      System.err.println("РџРѕРјРёР»РєР° РїРѕС€СѓРєСѓ РјС–СЂРѕРє Р·Р° ClientID: " + e.getMessage());
    }
    return Optional.empty();
  }

  @Override
  public List<MeasurementSet> findAll() {
    List<MeasurementSet> list = new ArrayList<>();
    String sql = "SELECT * FROM measurement_sets";
    try (Connection conn = DriverManager.getConnection(dbUrl);
        Statement stmt = conn.createStatement();
        ResultSet rs = stmt.executeQuery(sql)) {
      while (rs.next()) {
        list.add(mapResultSetToMeasurementSet(rs));
      }
    } catch (SQLException e) {
      System.err.println("РџРѕРјРёР»РєР° РѕС‚СЂРёРјР°РЅРЅСЏ СЃРїРёСЃРєСѓ РјС–СЂРѕРє: " + e.getMessage());
    }
    return list;
  }

  @Override
  public MeasurementSet save(MeasurementSet ms) {
    String sql = "INSERT INTO measurement_sets (client_id, height, chest, waist, hips, notes, created_at) VALUES (?, ?, ?, ?, ?, ?, ?)";
    try (Connection conn = DriverManager.getConnection(dbUrl);
        PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

      pstmt.setInt(1, ms.getClientId());
      pstmt.setBigDecimal(2, ms.getHeight());
      pstmt.setBigDecimal(3, ms.getChest());
      pstmt.setBigDecimal(4, ms.getWaist());
      pstmt.setBigDecimal(5, ms.getHips());
      pstmt.setString(6, ms.getNotes());
      if (ms.getMeasurementDate() != null) {
        pstmt.setString(7, ms.getMeasurementDate().toString());
      } else {
        pstmt.setString(7, LocalDateTime.now().toString());
      }

      int affectedRows = pstmt.executeUpdate();
      if (affectedRows > 0) {
        try (ResultSet rs = pstmt.getGeneratedKeys()) {
          if (rs.next()) {
            ms.setId(rs.getInt(1));
          }
        }
      }
    } catch (SQLException e) {
      System.err.println("РџРѕРјРёР»РєР° Р·Р±РµСЂРµР¶РµРЅРЅСЏ РјС–СЂРѕРє: " + e.getMessage());
    }
    return ms;
  }

  @Override
  public boolean update(MeasurementSet ms) {
    String sql = "UPDATE measurement_sets SET height = ?, chest = ?, waist = ?, hips = ?, notes = ? WHERE id = ?";
    try (Connection conn = DriverManager.getConnection(dbUrl);
        PreparedStatement pstmt = conn.prepareStatement(sql)) {

      pstmt.setBigDecimal(1, ms.getHeight());
      pstmt.setBigDecimal(2, ms.getChest());
      pstmt.setBigDecimal(3, ms.getWaist());
      pstmt.setBigDecimal(4, ms.getHips());
      pstmt.setString(5, ms.getNotes());
      pstmt.setInt(6, ms.getId());

      return pstmt.executeUpdate() > 0;
    } catch (SQLException e) {
      System.err.println("РџРѕРјРёР»РєР° РѕРЅРѕРІР»РµРЅРЅСЏ РјС–СЂРѕРє: " + e.getMessage());
    }
    return false;
  }

  @Override
  public boolean delete(Integer id) {
    String sql = "DELETE FROM measurement_sets WHERE id = ?";
    try (Connection conn = DriverManager.getConnection(dbUrl);
        PreparedStatement pstmt = conn.prepareStatement(sql)) {
      pstmt.setInt(1, id);
      return pstmt.executeUpdate() > 0;
    } catch (SQLException e) {
      System.err.println("РџРѕРјРёР»РєР° РІРёРґР°Р»РµРЅРЅСЏ РјС–СЂРѕРє: " + e.getMessage());
    }
    return false;
  }

  private MeasurementSet mapResultSetToMeasurementSet(ResultSet rs) throws SQLException {
    LocalDateTime dt = null;
    if (rs.getString("created_at") != null) {
      try {
        dt = LocalDateTime.parse(rs.getString("created_at"));
      } catch (Exception e) {
        // Ignore parse errors for old sqlite dates
      }
    }

    return MeasurementSet.builder()
        .id(rs.getInt("id"))
        .clientId(rs.getInt("client_id"))
        .height(rs.getBigDecimal("height"))
        .chest(rs.getBigDecimal("chest"))
        .waist(rs.getBigDecimal("waist"))
        .hips(rs.getBigDecimal("hips"))
        .notes(rs.getString("notes"))
        .measurementDate(dt)
        .build();
  }
}
