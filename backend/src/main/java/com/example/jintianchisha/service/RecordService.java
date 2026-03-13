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

import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

@Service
public class RecordService {

    private final DietResultCodec dietResultCodec;
    private final DietRecommendRecordMapper dietRecommendRecordMapper;
    private final DietFavoriteMapper dietFavoriteMapper;

    public RecordService(DietResultCodec dietResultCodec,
                         DietRecommendRecordMapper dietRecommendRecordMapper,
                         DietFavoriteMapper dietFavoriteMapper) {
        this.dietResultCodec = dietResultCodec;
        this.dietRecommendRecordMapper = dietRecommendRecordMapper;
        this.dietFavoriteMapper = dietFavoriteMapper;
    }

    public PageResponse<DietRecordVO> pageMine(Long userId, long current, long size) {
        Page<DietRecommendRecord> page = dietRecommendRecordMapper.selectPage(
                new Page<>(current, size),
                new LambdaQueryWrapper<DietRecommendRecord>()
                        .eq(DietRecommendRecord::getUserId, userId)
                        .orderByDesc(DietRecommendRecord::getCreateTime)
        );
        Set<Long> favoriteRecordIds = loadFavoriteRecordIds(userId, page.getRecords());
        List<DietRecordVO> records = page.getRecords().stream()
                .map(record -> toVO(record, favoriteRecordIds.contains(record.getId())))
                .toList();
        return new PageResponse<>(page.getTotal(), records);
    }

    public DietRecordVO detailMine(Long userId, Long recordId) {
        DietRecommendRecord record = dietRecommendRecordMapper.selectById(recordId);
        if (record == null || !Objects.equals(record.getUserId(), userId)) {
            throw new BizException("推荐记录不存在");
        }
        boolean favorite = favoriteExists(userId, recordId);
        return toVO(record, favorite);
    }

    public void deleteMine(Long userId, Long recordId) {
        DietRecommendRecord record = dietRecommendRecordMapper.selectById(recordId);
        if (record == null || !Objects.equals(record.getUserId(), userId)) {
            throw new BizException("推荐记录不存在");
        }
        dietRecommendRecordMapper.deleteById(recordId);
    }

    public DietRecommendRecord requireRecord(Long recordId) {
        DietRecommendRecord record = dietRecommendRecordMapper.selectById(recordId);
        if (record == null) {
            throw new BizException("推荐记录不存在");
        }
        return record;
    }

    private Set<Long> loadFavoriteRecordIds(Long userId, List<DietRecommendRecord> records) {
        if (records.isEmpty()) {
            return Set.of();
        }
        List<Long> recordIds = records.stream().map(DietRecommendRecord::getId).toList();
        List<DietFavorite> favorites = dietFavoriteMapper.selectList(new LambdaQueryWrapper<DietFavorite>()
                .eq(DietFavorite::getUserId, userId)
                .in(DietFavorite::getRecordId, recordIds));
        Set<Long> favoriteRecordIds = new HashSet<>();
        favorites.forEach(item -> favoriteRecordIds.add(item.getRecordId()));
        return favoriteRecordIds;
    }

    private boolean favoriteExists(Long userId, Long recordId) {
        Long count = dietFavoriteMapper.selectCount(new LambdaQueryWrapper<DietFavorite>()
                .eq(DietFavorite::getUserId, userId)
                .eq(DietFavorite::getRecordId, recordId));
        return count != null && count > 0;
    }

    private DietRecordVO toVO(DietRecommendRecord record, boolean favorite) {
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
                favorite
        );
    }
}
