package com.example.jintianchisha.ai;

import com.example.jintianchisha.dto.DietRecommendRequest;
import com.example.jintianchisha.vo.AiStatusVO;

public interface AiDietService {

    String generateRecommendation(DietRecommendRequest request, String promptContent);

    AiStatusVO status();
}
