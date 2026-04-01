package com.mzstarter.noteserver.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mzstarter.noteserver.entity.Knowledge;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 知识文档Mapper
 */
@Mapper
public interface KnowledgeMapper extends BaseMapper<Knowledge> {
    
    /**
     * 获取所有分类
     */
    @Select("SELECT DISTINCT category FROM knowledge WHERE deleted = 0 AND category IS NOT NULL")
    List<String> selectAllCategories();
}
