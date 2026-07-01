package com.arca.service;

import com.arca.domain.UserFace;
import com.arca.mapper.FaceMapper;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class FaceService {

    private final FaceMapper faceMapper;
    private final ObjectMapper objectMapper;

    /** 일치 판정 임계값 (face-api 디스크립터 유클리드 거리, 작을수록 엄격) */
    private static final double THRESHOLD = 0.55;

    public boolean hasFace(Long userId) {
        return faceMapper.countByUserId(userId) > 0;
    }

    /** 현재 사용자 얼굴 등록 (기존 것 대체) */
    @Transactional
    public void register(Long userId, List<Double> descriptor) {
        if (descriptor == null || descriptor.size() != 128) {
            throw new IllegalArgumentException("올바른 얼굴 데이터가 아닙니다.");
        }
        try {
            String json = objectMapper.writeValueAsString(descriptor);
            faceMapper.deleteByUserId(userId);   // 1인 1얼굴: 재등록 시 교체
            UserFace face = new UserFace();
            face.setUserId(userId);
            face.setDescriptor(json);
            faceMapper.insert(face);
        } catch (Exception e) {
            throw new RuntimeException("얼굴 등록 실패: " + e.getMessage(), e);
        }
    }

    /**
     * 입력 디스크립터와 가장 가까운 등록 얼굴을 찾아 그 userId 반환.
     * 임계값을 넘으면 null.
     */
    public Long match(List<Double> input) {
        if (input == null || input.size() != 128) return null;
        double[] in = toArray(input);

        Long bestUser = null;
        double bestDist = Double.MAX_VALUE;

        for (UserFace face : faceMapper.findAll()) {
            double[] stored = parse(face.getDescriptor());
            if (stored == null) continue;
            double dist = euclidean(in, stored);
            if (dist < bestDist) {
                bestDist = dist;
                bestUser = face.getUserId();
            }
        }
        return (bestDist <= THRESHOLD) ? bestUser : null;
    }

    private double[] parse(String json) {
        try {
            List<Double> list = objectMapper.readValue(json, new TypeReference<List<Double>>() {});
            return (list.size() == 128) ? toArray(list) : null;
        } catch (Exception e) {
            return null;
        }
    }

    private double[] toArray(List<Double> list) {
        double[] a = new double[list.size()];
        for (int i = 0; i < a.length; i++) a[i] = list.get(i);
        return a;
    }

    private double euclidean(double[] a, double[] b) {
        double sum = 0;
        for (int i = 0; i < a.length; i++) {
            double d = a[i] - b[i];
            sum += d * d;
        }
        return Math.sqrt(sum);
    }
}
