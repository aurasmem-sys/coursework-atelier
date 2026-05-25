package com.mysuperproject.atelier.repository;

import com.mysuperproject.atelier.entity.MaterialUsage;
import java.sql.*;
import java.sql.DriverManager;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class MaterialUsageRepository {

    private final String dbUrl = com.mysuperproject.atelier.util.DbConfig.getDbUrl();

    public List<MaterialUsage> findByOrderId(Integer orderId) {
        List<MaterialUsage> list = new ArrayList<>();
        String sql = "SELECT * FROM material_usage WHERE order_id = ?";
        try (Connection conn = DriverManager.getConnection(dbUrl);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, orderId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                list.add(mapResultSetToMaterialUsage(rs));
            }
        } catch (SQLException e) {
            System.err.println("РџРѕРјРёР»РєР° РїРѕС€СѓРєСѓ MaterialUsage: " + e.getMessage());
        }
        return list;
    }

    public MaterialUsage save(MaterialUsage mu) {
        String sql = "INSERT INTO material_usage (order_id, material_id, quantity_used) VALUES (?, ?, ?)";
        try (Connection conn = DriverManager.getConnection(dbUrl);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, mu.getOrderId());
            pstmt.setInt(2, mu.getMaterialId());
            pstmt.setBigDecimal(3, mu.getQuantityUsed());
            
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("РџРѕРјРёР»РєР° Р·Р±РµСЂРµР¶РµРЅРЅСЏ MaterialUsage: " + e.getMessage());
        }
        return mu;
    }

    public void deleteByOrderId(Integer orderId) {
        String sql = "DELETE FROM material_usage WHERE order_id = ?";
        try (Connection conn = DriverManager.getConnection(dbUrl);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, orderId);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("РџРѕРјРёР»РєР° РІРёРґР°Р»РµРЅРЅСЏ MaterialUsage: " + e.getMessage());
        }
    }

    private MaterialUsage mapResultSetToMaterialUsage(ResultSet rs) throws SQLException {
        return MaterialUsage.builder()
                .orderId(rs.getInt("order_id"))
                .materialId(rs.getInt("material_id"))
                .quantityUsed(rs.getBigDecimal("quantity_used"))
                .build();
    }
}
