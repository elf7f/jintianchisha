package com.example.jintianchisha.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.jintianchisha.ai.DietResultCodec;
import com.example.jintianchisha.common.PageResponse;
import com.example.jintianchisha.entity.DietFavorite;
import com.example.jintianchisha.entity.DietRecommendRecord;
import com.example.jintianchisha.exception.BizException;
import com.example.jintianchisha.mapper.DietFavoriteMapper;
import com.example.jintianchisha.mapper.DietRecommendRecordMapper;
import com.example.jintianchisha.vo.DietRecordVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Service
/**
 * 收藏业务服务。
 */
public class FavoriteService {

    private final DietResultCodec dietResultCodec;
    private final DietFavoriteMapper dietFavoriteMapper;
    private final DietRecommendRecordMapper dietRecommendRecordMapper;
    private final RecordService recordService;

    public FavoriteService(DietResultCodec dietResultCodec,
                           DietFavoriteMapper dietFavoriteMapper,
                           DietRecommendRecordMapper dietRecommendRecordMapper,
                           RecordService recordService) {
        this.dietResultCodec = dietResultCodec;
        this.dietFavoriteMapper = dietFavoriteMapper;
        this.dietRecommendRecordMapper = dietRecommendRecordMapper;
        this.recordService = recordService;
    }

    @Transactional
    /**
     * 只允许收藏自己的推荐记录，并且禁止重复收藏。
     */
    public void add(Long userId, Long recordId) {
        DietRecommendRecord record = recordService.requireRecord(recordId);
        if (!Objects.equals(record.getUserId(), userId)) {
            throw new BizException("只能收藏自己的推荐记录");
        }
        Long count = dietFavoriteMapper.selectCount(new LambdaQueryWrapper<DietFavorite>()
                .eq(DietFavorite::getUserId, userId)
                .eq(DietFavorite::getRecordId, recordId));
        if (count != null && count > 0) {
            throw new BizException("该推荐记录已收藏");
        }
        DietFavorite favorite = new DietFavorite();
        favorite.setUserId(userId);
        favorite.setRecordId(recordId);
        favorite.setCreateTime(LocalDateTime.now());
        dietFavoriteMapper.insert(favorite);
    }

    @Transactional
    /**
     * 取消收藏。
     */
    public void remove(Long userId, Long recordId) {
        int deleted = dietFavoriteMapper.delete(new LambdaQueryWrapper<DietFavorite>()
                .eq(DietFavorite::getUserId, userId)
                .eq(DietFavorite::getRecordId, recordId));
        if (deleted == 0) {
            throw new BizException("收藏记录不存在");
        }
    }

    /**
     * 收藏列表返回的仍然是推荐记录视图，只是数据来源先经过收藏表筛选。
     */
    public PageResponse<DietRecordVO> pageMine(Long userId, long current, long size) {
        Page<DietFavorite> page = dietFavoriteMapper.selectPage(
                new Page<>(current, size),
                new LambdaQueryWrapper<DietFavorite>()
                        .eq(DietFavorite::getUserId, userId)
                        .orderByDesc(DietFavorite::getCreateTime)
        );
        List<Long> recordIds = page.getRecords().stream().map(DietFavorite::getRecordId).toList();
        if (recordIds.isEmpty()) {
            return new PageResponse<>(page.getTotal(), List.of());
        }
        List<DietRecommendRecord> records = dietRecommendRecordMapper.selectList(new LambdaQueryWrapper<DietRecommendRecord>()
                .in(DietRecommendRecord::getId, recordIds));
        Map<Long, DietRecommendRecord> recordMap = new HashMap<>();
        records.forEach(record -> recordMap.put(record.getId(), record));
        // 按收藏表的顺序回填记录，避免数据库 in 查询打乱原本的收藏顺序。
        List<DietRecordVO> result = page.getRecords().stream()
                .map(DietFavorite::getRecordId)
                .map(recordMap::get)
                .filter(Objects::nonNull)
                .map(this::toVO)
                .toList();
        return new PageResponse<>(page.getTotal(), result);
    }

    private DietRecordVO toVO(DietRecommendRecord record) {
        return new DietRecordVO(
                record.getId(),
                record.getMealType(),
                record.getPeopleCount(),
                record.getBudgetAmount(),
                record.getTastePreference(),
                record.getTabooInfo(),
                record.getIngredientInfo(),
                record.getDiningMode(),
                record.getHealthGoal(),
                record.getAiResult(),
                dietResultCodec.parse(record.getAiResult()),
                record.getCreateTime(),
                true
        );
    }
}
