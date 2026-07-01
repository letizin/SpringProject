package com.arca.mapper;

import com.arca.domain.Channel;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface ChannelMapper {
    Channel findByCode(@Param("code") String code);
    Channel findById(@Param("id") Long id);
    List<Channel> findAll();
    List<Channel> searchByName(@Param("keyword") String keyword);
    int insert(Channel channel);
}
