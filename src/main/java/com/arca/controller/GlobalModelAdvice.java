package com.arca.controller;

import com.arca.domain.Channel;
import com.arca.service.ChannelService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/**
 * 모든 화면(헤더)에서 쓰는 채널 목록을 공통 주입.
 */
@ControllerAdvice
@RequiredArgsConstructor
public class GlobalModelAdvice {

    private final ChannelService channelService;

    @ModelAttribute("navChannels")
    public List<Channel> navChannels() {
        return channelService.getAll();
    }
}
