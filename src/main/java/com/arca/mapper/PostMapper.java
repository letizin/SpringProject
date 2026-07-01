package com.arca.mapper;

import com.arca.domain.Post;
import com.arca.dto.PostSearch;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface PostMapper {
    List<Post> findList(PostSearch search);
    int countList(PostSearch search);
    List<Post> findByUser(@Param("userId") Long userId,
                          @Param("offset") int offset, @Param("size") int size);
    int countByUser(@Param("userId") Long userId);
    int countAll();
    List<Post> findRecent(@Param("size") int size);
    Post findById(@Param("id") Long id);
    int insert(Post post);
    int update(Post post);
    int delete(@Param("id") Long id);
    int increaseView(@Param("id") Long id);
    int recalcCommentCount(@Param("id") Long id);
    int clearCategory(@Param("categoryId") Long categoryId);
    int updateNotice(@Param("id") Long id, @Param("isNotice") String isNotice);
}
