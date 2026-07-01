package com.arca.service;

import com.arca.domain.Category;
import com.arca.domain.Channel;
import com.arca.mapper.CategoryMapper;
import com.arca.mapper.ChannelMapper;
import com.arca.mapper.PostMapper;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ChannelService {

    private final ChannelMapper channelMapper;
    private final CategoryMapper categoryMapper;
    private final PostMapper postMapper;

    public java.util.List<Channel> getAll() {
        return channelMapper.findAll();
    }

    public java.util.List<Channel> search(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return channelMapper.findAll();
        }
        return channelMapper.searchByName(keyword.trim());
    }

    public Channel getByCode(String code) {
        Channel channel = channelMapper.findByCode(code);
        if (channel == null) {
            throw new IllegalArgumentException("존재하지 않는 채널입니다: " + code);
        }
        return channel;
    }

    public List<Category> getCategories(Long channelId) {
        return categoryMapper.findByChannelId(channelId);
    }

    /** 채널 생성 + 기본 말머리(잡담/정보/질문) */
    @Transactional
    public void createChannel(String code, String name, String description, Long ownerId) {
        Channel ch = new Channel();
        ch.setCode(code);
        ch.setName(name);
        ch.setDescription(description);
        ch.setOwnerId(ownerId);
        channelMapper.insert(ch);

        String[] defaults = {"잡담", "정보", "질문"};
        for (int i = 0; i < defaults.length; i++) {
            Category c = new Category();
            c.setChannelId(ch.getId());
            c.setName(defaults[i]);
            c.setSortOrder(i + 1);
            categoryMapper.insert(c);
        }
    }

    /** 말머리 추가 (맨 뒤 순번) */
    @Transactional
    public void addCategory(Long channelId, String name) {
        int order = categoryMapper.findByChannelId(channelId).size() + 1;
        Category c = new Category();
        c.setChannelId(channelId);
        c.setName(name);
        c.setSortOrder(order);
        categoryMapper.insert(c);
    }

    /** 말머리 삭제 (해당 말머리를 쓰던 글은 말머리 해제) */
    @Transactional
    public void deleteCategory(Long categoryId) {
        postMapper.clearCategory(categoryId);
        categoryMapper.deleteById(categoryId);
    }
}
