package com.xaadir.attendance.repository;

import com.xaadir.attendance.domain.entity.User;
import com.xaadir.attendance.domain.enums.UserStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    @EntityGraph(attributePaths = {"userRoles", "userRoles.role"})
    Optional<User> findByUsernameIgnoreCase(String username);

    @EntityGraph(attributePaths = {"userRoles", "userRoles.role"})
    @Query("select distinct u from User u left join u.userRoles ur left join ur.role r where lower(u.username)=lower(:login) or lower(u.email)=lower(:login)")
    Optional<User> findForAuthentication(@Param("login") String login);

    @EntityGraph(attributePaths = {"userRoles", "userRoles.role"})
    @Query("select distinct u from User u left join u.userRoles ur left join ur.role r where u.id=:id")
    Optional<User> findDetailedById(@Param("id") Long id);

    boolean existsByUsernameIgnoreCase(String username);
    boolean existsByEmailIgnoreCase(String email);

    @Query("""
        select u from User u
        where (:status is null or u.status = :status)
          and (:search is null or :search = '' or
               lower(u.fullName) like lower(concat('%', :search, '%')) or
               lower(u.username) like lower(concat('%', :search, '%')) or
               lower(u.email) like lower(concat('%', :search, '%')))
        """)
    Page<User> search(@Param("search") String search, @Param("status") UserStatus status, Pageable pageable);
}
