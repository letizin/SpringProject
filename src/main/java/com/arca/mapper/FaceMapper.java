package com.arca.mapper;

import com.arca.domain.UserFace;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface FaceMapper {
    int insert(UserFace face);
    List<UserFace> findAll();
    int countByUserId(@Param("userId") Long userId);
    int deleteByUserId(@Param("userId") Long userId);
}
