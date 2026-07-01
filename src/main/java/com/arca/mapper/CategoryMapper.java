package com.arca.mapper;

import com.arca.domain.Category;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface CategoryMapper {
    List<Category> findByChannelId(@Param("channelId") Long channelId);
    int insert(Category category);
    int deleteById(@Param("id") Long id);
}
