package com.arca.service;

import com.arca.domain.PostReport;
import com.arca.mapper.ReportMapper;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ReportService {

    private final ReportMapper reportMapper;

    /** 신고 접수. 이미 신고했으면 false */
    @Transactional
    public boolean report(Long postId, Long userId, String reason) {
        if (reportMapper.existsByPostAndUser(postId, userId) > 0) {
            return false;
        }
        PostReport r = new PostReport();
        r.setPostId(postId);
        r.setUserId(userId);
        r.setReason(reason);
        reportMapper.insert(r);
        return true;
    }

    public List<PostReport> getAll() {
        return reportMapper.findAllWithInfo();
    }

    public int countAll() {
        return reportMapper.countAll();
    }

    @Transactional
    public void dismiss(Long reportId) {
        reportMapper.deleteById(reportId);
    }
}
