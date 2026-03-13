package com.example.jintianchisha.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName("diet_favorite")
/**
 * 收藏表实体。
 *
 * <p>收藏本质上是“用户 - 推荐记录”的关联关系。</p>
 */
public class DietFavorite {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private Long recordId;
    private LocalDateTime createTime;
}
