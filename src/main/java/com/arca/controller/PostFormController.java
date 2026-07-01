package com.arca.controller;

import com.arca.config.CustomUserDetails;
import com.arca.domain.Channel;
import com.arca.domain.Post;
import com.arca.dto.PostForm;
import com.arca.service.ChannelService;
import com.arca.service.PostService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.propertyeditors.CustomNumberEditor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
@RequiredArgsConstructor
public class PostFormController {

    private final ChannelService channelService;
    private final PostService postService;

    /** 빈 문자열("")로 들어오는 숫자 파라미터(categoryId 등)를 null로 변환 */
    @InitBinder
    public void initBinder(WebDataBinder binder) {
        binder.registerCustomEditor(Long.class, new CustomNumberEditor(Long.class, true));
    }

    private boolean isAdmin(CustomUserDetails me) {
        return me != null && "ADMIN".equals(me.getUser().getRole());
    }

    /** 글쓰기 폼 */
    @GetMapping("/b/{code}/write")
    public String writeForm(@PathVariable String code,
                            @AuthenticationPrincipal CustomUserDetails me,
                            Model model) {
        if (me == null) return "redirect:/login";
        Channel channel = channelService.getByCode(code);
        model.addAttribute("channel", channel);
        model.addAttribute("categories", channelService.getCategories(channel.getId()));
        model.addAttribute("postForm", new PostForm());
        model.addAttribute("mode", "write");
        return "post/form";
    }

    /** 글쓰기 처리 */
    @PostMapping("/b/{code}/write")
    public String write(@PathVariable String code,
                        @Valid @ModelAttribute PostForm postForm,
                        BindingResult bindingResult,
                        @AuthenticationPrincipal CustomUserDetails me,
                        Model model) {
        if (me == null) return "redirect:/login";
        Channel channel = channelService.getByCode(code);

        if (bindingResult.hasErrors()) {
            model.addAttribute("channel", channel);
            model.addAttribute("categories", channelService.getCategories(channel.getId()));
            model.addAttribute("mode", "write");
            return "post/form";
        }

        Post post = new Post();
        post.setChannelId(channel.getId());
        post.setUserId(me.getId());
        post.setCategoryId(postForm.getCategoryId());
        post.setTitle(postForm.getTitle());
        post.setContent(postForm.getContent());
        post.setIsNotice(isAdmin(me) && postForm.isNotice() ? "Y" : "N");

        Long id = postService.write(post, postForm.getFiles());
        return "redirect:/b/" + code + "/" + id;
    }

    /** 수정 폼 */
    @GetMapping("/b/{code}/{postId}/edit")
    public String editForm(@PathVariable String code,
                           @PathVariable Long postId,
                           @AuthenticationPrincipal CustomUserDetails me,
                           Model model) {
        if (me == null) return "redirect:/login";
        Channel channel = channelService.getByCode(code);
        Post post = postService.get(postId);
        if (post == null || !(post.getUserId().equals(me.getId()) || isAdmin(me))) {
            return "redirect:/b/" + code + "/" + postId;
        }

        PostForm form = new PostForm();
        form.setId(post.getId());
        form.setTitle(post.getTitle());
        form.setCategoryId(post.getCategoryId());
        form.setContent(post.getContent());
        form.setNotice("Y".equals(post.getIsNotice()));

        model.addAttribute("channel", channel);
        model.addAttribute("categories", channelService.getCategories(channel.getId()));
        model.addAttribute("postForm", form);
        model.addAttribute("attachments", postService.getAttachments(postId));
        model.addAttribute("mode", "edit");
        return "post/form";
    }

    /** 수정 처리 */
    @PostMapping("/b/{code}/{postId}/edit")
    public String edit(@PathVariable String code,
                       @PathVariable Long postId,
                       @Valid @ModelAttribute PostForm postForm,
                       BindingResult bindingResult,
                       @AuthenticationPrincipal CustomUserDetails me,
                       Model model) {
        if (me == null) return "redirect:/login";
        Channel channel = channelService.getByCode(code);
        Post post = postService.get(postId);
        if (post == null || !(post.getUserId().equals(me.getId()) || isAdmin(me))) {
            return "redirect:/b/" + code + "/" + postId;
        }

        if (bindingResult.hasErrors()) {
            model.addAttribute("channel", channel);
            model.addAttribute("categories", channelService.getCategories(channel.getId()));
            model.addAttribute("attachments", postService.getAttachments(postId));
            model.addAttribute("mode", "edit");
            return "post/form";
        }

        post.setTitle(postForm.getTitle());
        post.setContent(postForm.getContent());
        post.setCategoryId(postForm.getCategoryId());
        postService.update(post, postForm.getFiles());
        return "redirect:/b/" + code + "/" + postId;
    }

    /** 삭제 처리 */
    @PostMapping("/b/{code}/{postId}/delete")
    public String delete(@PathVariable String code,
                         @PathVariable Long postId,
                         @AuthenticationPrincipal CustomUserDetails me) {
        if (me == null) return "redirect:/login";
        Post post = postService.get(postId);
        if (post != null && (post.getUserId().equals(me.getId()) || isAdmin(me))) {
            postService.delete(postId);
        }
        return "redirect:/b/" + code;
    }
}
