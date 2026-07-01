package com.arca.controller;

import com.arca.domain.Channel;
import com.arca.dto.Pagination;
import com.arca.dto.PostSearch;
import com.arca.service.ChannelService;
import com.arca.service.PostService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequiredArgsConstructor
public class ChannelController {

    private final ChannelService channelService;
    private final PostService postService;

    /** 채널 검색: /channels?q=... */
    @GetMapping("/channels")
    public String search(@RequestParam(value = "q", required = false) String q, Model model) {
        model.addAttribute("results", channelService.search(q));
        model.addAttribute("q", q);
        return "channel/search";
    }

    /** 채널 게시글 목록: /b/{code} */
    @GetMapping("/b/{code}")
    public String list(@PathVariable String code,
                       @ModelAttribute PostSearch search,
                       Model model) {
        Channel channel = channelService.getByCode(code);
        search.setChannelId(channel.getId());

        Pagination pagination = postService.getPagination(search);

        model.addAttribute("channel", channel);
        model.addAttribute("categories", channelService.getCategories(channel.getId()));
        model.addAttribute("posts", postService.getList(search));
        model.addAttribute("pagination", pagination);
        model.addAttribute("search", search);
        return "post/list";
    }
}
