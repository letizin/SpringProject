package com.arca.service;

import com.arca.domain.Attachment;
import com.arca.domain.Post;
import com.arca.dto.Pagination;
import com.arca.dto.PostSearch;
import com.arca.mapper.AttachmentMapper;
import com.arca.mapper.CommentMapper;
import com.arca.mapper.CommentVoteMapper;
import com.arca.mapper.PostMapper;
import com.arca.mapper.PostVoteMapper;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
public class PostService {

    private final PostMapper postMapper;
    private final AttachmentMapper attachmentMapper;
    private final CommentMapper commentMapper;
    private final CommentVoteMapper commentVoteMapper;
    private final PostVoteMapper postVoteMapper;
    private final com.arca.mapper.ReportMapper reportMapper;
    private final FileService fileService;

    public List<Post> getList(PostSearch search) {
        return postMapper.findList(search);
    }

    public Pagination getPagination(PostSearch search) {
        int total = postMapper.countList(search);
        return new Pagination(search.getPage(), search.getSize(), total);
    }

    public List<Post> getUserPosts(Long userId, int page, int size) {
        return postMapper.findByUser(userId, (page - 1) * size, size);
    }

    public Pagination getUserPostsPagination(Long userId, int page, int size) {
        return new Pagination(page, size, postMapper.countByUser(userId));
    }

    public Post get(Long id) {
        return postMapper.findById(id);
    }

    @Transactional
    public Post getDetail(Long id) {
        postMapper.increaseView(id);
        return postMapper.findById(id);
    }

    public List<Attachment> getAttachments(Long postId) {
        return attachmentMapper.findByPostId(postId);
    }

    @Transactional
    public Long write(Post post, List<MultipartFile> files) {
        if (post.getIsNotice() == null) post.setIsNotice("N");
        postMapper.insert(post);
        saveFiles(post.getId(), files);
        return post.getId();
    }

    @Transactional
    public void setNotice(Long postId, boolean notice) {
        postMapper.updateNotice(postId, notice ? "Y" : "N");
    }

    @Transactional
    public void update(Post post, List<MultipartFile> files) {
        postMapper.update(post);
        saveFiles(post.getId(), files);
    }

    private void saveFiles(Long postId, List<MultipartFile> files) {
        if (files == null) return;
        for (MultipartFile f : files) {
            if (f == null || f.isEmpty()) continue;
            Attachment att = fileService.save(f);
            att.setPostId(postId);
            attachmentMapper.insert(att);
        }
    }

    /** 게시글 삭제: 첨부/댓글/추천까지 FK 순서대로 정리 */
    @Transactional
    public void delete(Long postId) {
        // 1) 첨부파일 (디스크 + DB)
        for (Attachment att : attachmentMapper.findByPostId(postId)) {
            fileService.deleteQuietly(att.getFilePath());
        }
        attachmentMapper.deleteByPostId(postId);

        // 2) 댓글 추천 → 댓글 (깊은 답글부터)
        List<Long> commentIds = commentMapper.findIdsByPostId(postId);
        for (Long cid : commentIds) {
            commentVoteMapper.deleteByComment(cid);
            commentMapper.deleteOne(cid);
        }

        // 3) 게시글 추천 / 신고
        postVoteMapper.deleteByPostId(postId);
        reportMapper.deleteByPostId(postId);

        // 4) 게시글
        postMapper.delete(postId);
    }
}
