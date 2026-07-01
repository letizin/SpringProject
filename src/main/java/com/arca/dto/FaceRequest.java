package com.arca.dto;

import java.util.List;
import lombok.Data;

@Data
public class FaceRequest {
    private List<Double> descriptor;   // 길이 128
}
