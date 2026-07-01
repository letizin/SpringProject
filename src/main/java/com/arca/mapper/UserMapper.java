package com.arca.mapper;

import com.arca.domain.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface UserMapper {
    User findByLoginId(@Param("loginId") String loginId);
    User findById(@Param("id") Long id);
    java.util.List<User> findAll();
    int countAll();
    int updateRole(@Param("id") Long id, @Param("role") String role);
    int countByLoginId(@Param("loginId") String loginId);
    int countByNickname(@Param("nickname") String nickname);
    int insert(User user);
}
