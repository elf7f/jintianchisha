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
/**
 * 历史记录服务。
 */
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

    /**
     * 分页查询当前用户自己的推荐记录，并补充“是否已收藏”标记。
     */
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

    /**
     * 详情只能查看自己的记录。
     */
    public DietRecordVO detailMine(Long userId, Long recordId) {
        DietRecommendRecord record = dietRecommendRecordMapper.selectById(recordId);
        if (record == null || !Objects.equals(record.getUserId(), userId)) {
            throw new BizException("推荐记录不存在");
        }
        boolean favorite = favoriteExists(userId, recordId);
        return toVO(record, favorite);
    }

    /**
     * 删除自己的历史记录。
     */
    public void deleteMine(Long userId, Long recordId) {
        DietRecommendRecord record = dietRecommendRecordMapper.selectById(recordId);
        if (record == null || !Objects.equals(record.getUserId(), userId)) {
            throw new BizException("推荐记录不存在");
        }
        dietRecommendRecordMapper.deleteById(recordId);
    }

    /**
     * 供其他服务复用的记录存在性检查。
     */
    public DietRecommendRecord requireRecord(Long recordId) {
        DietRecommendRecord record = dietRecommendRecordMapper.selectById(recordId);
        if (record == null) {
            throw new BizException("推荐记录不存在");
        }
        return record;
    }

    /**
     * 批量查出当前页记录里哪些已经被收藏，避免对每条记录单独查库。
     */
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

    /**
     * 查看单条记录是否已收藏，主要用于详情页。
     */
    private boolean favoriteExists(Long userId, Long recordId) {
        Long count = dietFavoriteMapper.selectCount(new LambdaQueryWrapper<DietFavorite>()
                .eq(DietFavorite::getUserId, userId)
                .eq(DietFavorite::getRecordId, recordId));
        return count != null && count > 0;
    }

    /**
     * 把数据库实体转换成前端展示对象，同时补上结构化结果。
     */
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
