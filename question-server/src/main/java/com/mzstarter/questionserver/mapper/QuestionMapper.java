package com.mzstarter.questionserver.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mzstarter.questionserver.entity.Question;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 题目Mapper
 */
@Mapper
public interface QuestionMapper extends BaseMapper<Question> {
    
    /**
     * 获取所有分类
     */
    @Select("SELECT DISTINCT category FROM question WHERE deleted = 0 AND category IS NOT NULL")
    List<String> selectAllCategories();
    
    /**
     * 随机获取题目
     */
    @Select("SELECT * FROM question WHERE deleted = 0 AND category = #{category} ORDER BY RAND() LIMIT #{limit}")
    List<Question> selectRandomByCategory(String category, int limit);
}
