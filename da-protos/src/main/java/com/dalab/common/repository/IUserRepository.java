package com.dalab.common.repository;

import com.dalab.common.model.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Spring Data JPA repository for the {@link User} entity.
 * 
 * Provides standard CRUD operations and custom query methods for user management.
 * 
 * @author DALab Team
 * @version 1.0
 * @since 1.0
 */
@Repository
public interface IUserRepository extends JpaRepository<User, UUID> {

    /**
     * Find user by Keycloak subject ID
     * 
     * @param keycloakSubjectId the Keycloak subject ID
     * @return optional user
     */
    Optional<User> findByKeycloakSubjectId(String keycloakSubjectId);

    /**
     * Find user by email address
     * 
     * @param email the email address
     * @return optional user
     */
    Optional<User> findByEmail(String email);

    /**
     * Find users by role
     * 
     * @param role the role to search for
     * @param pageable pagination information
     * @return page of users with the specified role
     */
    @Query("SELECT u FROM User u WHERE :role MEMBER OF u.roles")
    Page<User> findByRole(@Param("role") String role, Pageable pageable);

    /**
     * Find users by department
     * 
     * @param department the department
     * @param pageable pagination information
     * @return page of users in the specified department
     */
    Page<User> findByDepartment(String department, Pageable pageable);

    /**
     * Find users by job title
     * 
     * @param jobTitle the job title
     * @param pageable pagination information
     * @return page of users with the specified job title
     */
    Page<User> findByJobTitle(String jobTitle, Pageable pageable);

    /**
     * Search users by full name containing the given text (case-insensitive)
     * 
     * @param namePattern the pattern to search for
     * @param pageable pagination information
     * @return page of users matching the name pattern
     */
    Page<User> findByFullNameContainingIgnoreCase(String namePattern, Pageable pageable);

    /**
     * Find all admin users
     * 
     * @return list of admin users
     */
    @Query("SELECT u FROM User u WHERE 'ADMIN' MEMBER OF u.roles")
    List<User> findAllAdmins();

    /**
     * Find all data engineers
     * 
     * @return list of data engineer users
     */
    @Query("SELECT u FROM User u WHERE 'DATA_ENGINEER' MEMBER OF u.roles")
    List<User> findAllDataEngineers();

    /**
     * Check if user exists by Keycloak subject ID
     * 
     * @param keycloakSubjectId the Keycloak subject ID
     * @return true if user exists, false otherwise
     */
    boolean existsByKeycloakSubjectId(String keycloakSubjectId);

    /**
     * Check if user exists by email
     * 
     * @param email the email address
     * @return true if user exists, false otherwise
     */
    boolean existsByEmail(String email);

    /**
     * Count users by role
     * 
     * @param role the role to count
     * @return number of users with the specified role
     */
    @Query("SELECT COUNT(u) FROM User u WHERE :role MEMBER OF u.roles")
    long countByRole(@Param("role") String role);
} 