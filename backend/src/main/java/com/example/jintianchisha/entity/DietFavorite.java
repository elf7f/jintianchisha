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
public class DietFavorite {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private Long recordId;
    private LocalDateTime createTime;
}
