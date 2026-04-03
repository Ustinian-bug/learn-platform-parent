package com.mzstarter.noteserver.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mzstarter.noteserver.entity.Knowledge;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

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

    /**
     * 原子增加浏览量（解决并发问题）
     */
    @Update("UPDATE knowledge SET views = views + 1 WHERE id = #{id} AND deleted = 0")
    int incrementViews(@Param("id") Long id);

    /**
     * 原子增加点赞数（解决并发问题）
     */
    @Update("UPDATE knowledge SET likes = likes + 1 WHERE id = #{id} AND deleted = 0")
    int incrementLikes(@Param("id") Long id);

    /**
     * 原子减少点赞数（取消点赞）
     */
    @Update("UPDATE knowledge SET likes = GREATEST(likes - 1, 0) WHERE id = #{id} AND deleted = 0")
    int decrementLikes(@Param("id") Long id);
}
