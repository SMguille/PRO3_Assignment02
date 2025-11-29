package via.pro3.repositories;

import via.pro3.model.Animal;
import org.springframework.stereotype.Repository;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Repository
public class AnimalRepository {

    public void save(Animal animal) throws SQLException {
        // CORRECTED: Removed 'registration_number' from INSERT.
        // The database will auto-generate it because it is defined as SERIAL.
        String sql = "INSERT INTO animals (date, weight, origin) VALUES (?, ?, ?)";

        try (Connection conn = DBConnection.openConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            // We start setting parameters from index 1
            stmt.setDate(1, Date.valueOf(animal.getDate()));
            stmt.setDouble(2, animal.getWeight());
            stmt.setString(3, animal.getOrigin());
            stmt.executeUpdate();
        }
    }

    public Animal getByRegistrationNumber(int regNumber) throws SQLException {
        // CORRECTED: Column name is registration_number
        String sql = "SELECT * FROM animals WHERE registration_number = ?";
        try (Connection conn = DBConnection.openConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, regNumber);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToAnimal(rs);
                }
            }
        }
        return null;
    }

    public List<Animal> getByDate(LocalDate date) throws SQLException {
        List<Animal> animals = new ArrayList<>();
        String sql = "SELECT * FROM animals WHERE date = ?";
        try (Connection conn = DBConnection.openConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setDate(1, Date.valueOf(date));
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    animals.add(mapResultSetToAnimal(rs));
                }
            }
        }
        return animals;
    }

    public List<Animal> getByOrigin(String origin) throws SQLException {
        List<Animal> animals = new ArrayList<>();
        String sql = "SELECT * FROM animals WHERE origin = ?";
        try (Connection conn = DBConnection.openConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, origin);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    animals.add(mapResultSetToAnimal(rs));
                }
            }
        }
        return animals;
    }

    private Animal mapResultSetToAnimal(ResultSet rs) throws SQLException {
        return new Animal(
                rs.getInt("registration_number"), // CORRECTED: Column name matches DB
                rs.getDate("date").toLocalDate(),
                rs.getDouble("weight"),
                rs.getString("origin")
        );
    }

    public List<Integer> getAnimalsByProductId(int productId) throws SQLException {
        List<Integer> animalIds = new ArrayList<>();
        // CORRECTED SQL:
        // 1. SELECT a.registration_number (not a.id)
        // 2. JOIN ON pa.animal_registration_number (not pa.animal_id)
        // 3. JOIN equals a.registration_number (not a.id)
        String sql = """
            SELECT a.registration_number
            FROM animals a
            JOIN product_animal_link pa ON pa.animal_registration_number = a.registration_number
            WHERE pa.product_id = ?
            """;

        try (Connection conn = DBConnection.openConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, productId);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    // CORRECTED: Get the correct column
                    animalIds.add(rs.getInt("registration_number"));
                }
            }
        }
        return animalIds;
    }
}