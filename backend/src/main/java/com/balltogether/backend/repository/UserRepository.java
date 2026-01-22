/** Clasa pentru UserRepository
 * @author Avram Sorin-Alexandru
 * @version 10 January 2026
 */
package com.balltogether.backend.repository;

import com.balltogether.backend.entity.Users;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<Users, Long> {

    // ============ SELECT QUERIES (SQL NATIVE) ============

    // Query simplu cu parametru variabil
    @Query(value = "SELECT * FROM users WHERE email = :email", nativeQuery = true)
    Optional<Users> findByEmailNative(@Param("email") String email);

    // Query cu toate coloanele - SELECT
    @Query(value = "SELECT * FROM users", nativeQuery = true)
    List<Users> findAllNative();

    // Query cu parametru variabil - SELECT by ID
    @Query(value = "SELECT * FROM users WHERE user_id = :id", nativeQuery = true)
    Optional<Users> findByIdNative(@Param("id") Long id);

    // Query cu LIKE pentru cautare dupa nume
    @Query(value = "SELECT * FROM users WHERE full_name LIKE CONCAT('%', :name, '%')", nativeQuery = true)
    List<Users> findByNameContainingNative(@Param("name") String name);

    // Query cu filtru dupa rol
    @Query(value = "SELECT * FROM users WHERE role = :role", nativeQuery = true)
    List<Users> findByRoleNative(@Param("role") String role);

    // ============ INSERT QUERY (SQL NATIVE) ============

    @Modifying
    @Transactional
    @Query(value = "INSERT INTO users (full_name, email, password_hash, role) " +
                   "VALUES (:fullName, :email, :passwordHash, :role)", nativeQuery = true)
    void insertUserNative(@Param("fullName") String fullName,
                          @Param("email") String email,
                          @Param("passwordHash") String passwordHash,
                          @Param("role") String role);

    // ============ UPDATE QUERIES (SQL NATIVE) ============

    @Modifying
    @Transactional
    @Query(value = "UPDATE users SET role = :role WHERE user_id = :id", nativeQuery = true)
    void updateUserRoleNative(@Param("id") Long id, @Param("role") String role);

    @Modifying
    @Transactional
    @Query(value = "UPDATE users SET full_name = :fullName, email = :email WHERE user_id = :id", nativeQuery = true)
    void updateUserNative(@Param("id") Long id, 
                          @Param("fullName") String fullName, 
                          @Param("email") String email);

    // ============ DELETE QUERY (SQL NATIVE) ============

    @Modifying
    @Transactional
    @Query(value = "DELETE FROM users WHERE user_id = :id", nativeQuery = true)
    void deleteByIdNative(@Param("id") Long id);

    // ============ COMPLEX QUERIES ============

    // Query cu COUNT - numara utilizatorii pe rol
    @Query(value = "SELECT role, COUNT(*) as count FROM users GROUP BY role", nativeQuery = true)
    List<Object[]> countUsersByRole();

    // Query cu HAVING - roluri cu mai mult de N utilizatori
    @Query(value = "SELECT role, COUNT(*) as count FROM users " +
                   "GROUP BY role HAVING COUNT(*) >= :minCount", nativeQuery = true)
    List<Object[]> findRolesWithMinUsers(@Param("minCount") int minCount);

    // Metoda ORM pentru compatibilitate (pastreaza findByEmail pentru login existent)
    Optional<Users> findByEmail(String email);
}