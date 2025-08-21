package org.zerock.b01.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.zerock.b01.domain.Community;
import org.zerock.b01.domain.UserBy;
import org.zerock.b01.dto.UserByDTO;

import javax.swing.text.html.Option;
import java.util.List;
import java.util.Optional;

public interface UserByRepository extends JpaRepository<UserBy, String> {

    @EntityGraph(attributePaths = "roleSet")
    @Query("select u from UserBy u where u.uId = :uId")
    Optional<UserBy> getWithRoles(@Param("uId") String uId);

    @Query("select u from UserBy u where u.uId =:uId")
    Optional<UserBy> findByUId(String uId);

    @EntityGraph(attributePaths = {"roleSet"})
    @Query("select u from UserBy u where u.uEmail =:uEmail")
    Optional<UserBy> findByUEmail(String uEmail);

    @Query("SELECT u FROM UserBy u " +
            "ORDER BY u.uId DESC")
    Page<UserBy> findAllUser(Pageable pageable);

    @Query("SELECT u FROM UserBy u " +
            "WHERE u.uId LIKE :keyword " +
            "OR u.uName LIKE :keyword " +
            "ORDER BY u.uId DESC")
    Page<UserBy> findUser(Pageable pageable, @Param("keyword") String keyword);

    @Query("select u from UserBy u where u.uId = :uId")
    Optional<UserBy> findUserByUId(@Param("uId") String uId);
}
